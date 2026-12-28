package com.cu.framework.auth.rbac.composite.impl;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.cu.framework.auth.core.entity.FlatteningAuthority;
import com.cu.framework.auth.rbac.composite.AuthMenuStore;
import com.cu.framework.auth.rbac.composite.SysAuthMenuComposite;
import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import com.cu.framework.auth.rbac.model.MenuTypeConstant;
import com.cu.framework.auth.rbac.model.req.MenuApiSaveReq;
import com.cu.framework.auth.rbac.model.resp.MenuApiAndAuthResp;
import com.cu.framework.auth.rbac.model.resp.MenuApiResp;
import com.cu.framework.auth.rbac.model.resp.MenuRouteResp;
import com.cu.framework.auth.rbac.mp.entity.SysAuthMenu;
import com.cu.framework.auth.rbac.mp.entity.SysMenuApi;
import com.cu.framework.auth.rbac.mp.entity.SysMenuRoute;
import com.cu.framework.auth.rbac.mp.service.SysAuthMenuMpService;
import com.cu.framework.auth.rbac.mp.service.SysMenuApiMpService;
import com.cu.framework.auth.rbac.mp.service.SysMenuRouteMpService;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import com.cu.framework.basic.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @descrpition 菜单实现
 * @author kewen
 * @since 2022-12-01 10:21
 */
@Service
public class DefaultSysAuthMenuComposite implements SysAuthMenuComposite {
    private static final Logger log = LoggerFactory.getLogger(DefaultSysAuthMenuComposite.class);
    /**
     * 菜单API（sys_menu_api 表）数据服务
     */
    private final SysMenuApiMpService sysMenuApiMpService;
    /**
     * 菜单路由（sys_menu_route 表）数据服务
     */
    private final SysMenuRouteMpService sysMenuRouteMpService;
    /**
     * 菜单权限（sys_auth_menu 表）数据服务
     */
    private final SysAuthMenuMpService menuAuthService;
    /**
     * 是否缓存菜单与权限数据，读取配置 cu.auth.cache-auth，默认 false（每次直接查库）
     */
    @Value("${cu.auth.cache-auth:false}")
    private boolean cacheEnabled = false;
    /**
     * 允许经菜单更新接口修改的字段。请求路径是鉴权身份，只由代码声明与建库脚本决定，
     * 因此不进 SET：请求里带了也不会生效
     */
    static final List<SFunction<SysMenuApi, ?>> UPDATABLE_COLUMNS = Collections.unmodifiableList(Arrays.asList(SysMenuApi::getName, SysMenuApi::getRemark, SysMenuApi::getAuthType, SysMenuApi::getParentId));
    /**
     * 菜单缓存存储，isCache 为 true 时经由它读写菜单与权限数据
     */
    private final AuthMenuStore authMenuStore;

    @Override
    public boolean hasMenuAuth(Collection<FlatteningAuthority> authorities, String requestPath) {
        Optional<SysMenuApi> sysMenuOptional = getApiMenus().stream().filter(m -> Objects.equals(m.getPath(), requestPath)).findFirst();
        if (!sysMenuOptional.isPresent()) {
            return false;
        }
        SysMenuApi sysMenuRequest = sysMenuOptional.get();
        return hasMenuAuth(authorities, sysMenuRequest);
    }

    @Override
    public List<MenuApiAndAuthResp> getApiAuthMenuTree(boolean showDeleted) {
        List<SysMenuApi> sysMenus = getApiMenus();
        Map<Long, List<SysAuthMenu>> authByMenuMap = getSysMenuAuths().stream().collect(Collectors.groupingBy(SysAuthMenu::getApiId));
        List<MenuApiAndAuthResp> collect = 
        //是否过滤已删除的API菜单
        sysMenus.stream().map(MenuApiAndAuthResp::of).filter(m -> showDeleted || !m.getDeleted()).peek(m -> {
            List<SysAuthMenu> SysAuthMenus = authByMenuMap.get(m.getId());
            if (SysAuthMenus != null) {
                List<FlatteningAuthority> authList = SysAuthMenus.stream().map(a -> new FlatteningAuthority(a.getAuthority(), a.getDescription())).collect(Collectors.toList());
                SimpleAuthObject authObject = new SimpleAuthObject();
                authObject.setProperties(authList);
                m.setAuthObject(authObject);
            }
        }).collect(Collectors.toList());
        return TreeUtil.transfer(collect, 0L);
    }

    /**
     * 获取权限集的请求菜单树
     * 已删除的API菜单不包含
     */
    @Override
    public List<MenuApiAndAuthResp> getApiAuthMenuTree(Collection<FlatteningAuthority> authorities) {
        //得到全部树
        List<MenuApiAndAuthResp> trees = getApiAuthMenuTree(false);
        //移除掉不是自己的
        TreeUtil.removeIfUnmatch(trees, t -> {
            boolean hasMenuAuth = hasMenuAuth(authorities, t);
            return !hasMenuAuth;
        });
        return trees;
    }

    @Override
    public List<MenuRouteResp> getRouteAuthMenuTree(boolean showDeleted) {
        List<SysMenuRoute> menuRoutes = getMenuRoutes();
        List<MenuRouteResp> routeResps = menuRoutes.stream().filter(m -> showDeleted || !m.getDeleted()).map(MenuRouteResp::from).collect(Collectors.toList());
        return TreeUtil.transfer(routeResps, 0L);
    }

    /**
     * 获取权限集对应的有权限的路由
     * @return
     */
    @Override
    public List<MenuRouteResp> getRouteAuthMenuTree(Collection<FlatteningAuthority> authorities) {
        List<MenuApiAndAuthResp> trees = getApiAuthMenuTree(authorities);
        //克隆副本并转换成 MenuRequestResp
        List<MenuApiResp> requestRespTrees = TreeUtil.convertList(trees, MenuApiResp.class);
        //获取路由树
        List<MenuRouteResp> routeRespTree = getRouteAuthMenuTree(false);
        //移除无用的节点
        //1. 判断MenuRoute对应的请求id是否在拥有的请求树中
        Set<Long> requestIds = requestRespTrees.stream().map(TreeUtil::fetchSubIds).flatMap(Collection::stream).collect(Collectors.toSet());
        //2. 移除掉无权限的节点  请求地址id为空或者有用的请求id集合包含了当前请求id则都判断为匹配上了，可以展示到前端
        TreeUtil.removeIfUnmatch(routeRespTree, t -> !(t.getApiId() == null || requestIds.contains(t.getApiId())));
        return routeRespTree;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void editMenuAuthorities(Long apiId, Collection<FlatteningAuthority> flatteningAuthorities) {
        List<SysAuthMenu> authMenus = menuAuthService.list(new LambdaQueryWrapper<SysAuthMenu>().eq(SysAuthMenu::getApiId, apiId));
        //需要移除的
        List<SysAuthMenu> removes = authMenus.stream().filter(db -> flatteningAuthorities.stream().noneMatch(b -> b.getAuth().equals(db.getAuthority()))).collect(Collectors.toList());
        //需要添加的
        List<SysAuthMenu> adds = flatteningAuthorities.stream().filter(b -> authMenus.stream().noneMatch(db -> db.getAuthority().equals(b.getAuth()))).map(b -> new SysAuthMenu().setApiId(apiId).setAuthority(b.getAuth()).setDescription(b.getDescription())).collect(Collectors.toList());
        //移除原有的
        if (CollectionUtil.isNotEmpty(removes)) {
            menuAuthService.removeBatchByIds(removes);
        }
        //批量插入新的
        if (CollectionUtil.isNotEmpty(adds)) {
            menuAuthService.saveBatch(adds);
        }
    }

    /**
     * 组装只含可修改字段的更新条件：字段清单见 {@link #UPDATABLE_COLUMNS}，
     * 值为 null 的字段不写入，与原先 updateById 的默认字段策略一致
     * @param req 菜单保存请求，需携带菜单 ID
     * @return 更新条件包装器
     */
    static LambdaUpdateWrapper<SysMenuApi> buildUpdatableWrapper(MenuApiSaveReq req) {
        SysMenuApi values = BeanUtil.toBean(req, SysMenuApi.class);
        LambdaUpdateWrapper<SysMenuApi> wrapper = new LambdaUpdateWrapper<>();
        for (SFunction<SysMenuApi, ?> column : UPDATABLE_COLUMNS) {
            Object value = column.apply(values);
            wrapper.set(value != null, column, value);
        }
        return wrapper.eq(SysMenuApi::getId, req.id());
    }

    /**
     * 更新菜单：按 {@link #UPDATABLE_COLUMNS} 白名单更新 sys_menu_api 记录（请求路径不在其中），
     * 再以请求中的权限集合体为准同步编辑该菜单的权限
     * @param req 菜单保存请求，需携带菜单 ID 与权限集合体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(MenuApiSaveReq req) {
        sysMenuApiMpService.update(buildUpdatableWrapper(req));
        Long apiId = req.id();
        editMenuAuthorities(apiId, req.authObject().listBaseAuth());
    }

    /**
     * 校验菜单权限 ，可递归校验，直到追踪到树根
     * @param authorities
     * @param sysMenuApi
     * @return
     */
    private boolean hasMenuAuth(Collection<FlatteningAuthority> authorities, MenuApiAndAuthResp menuResp) {
        return hasMenuAuth(authorities, BeanUtil.toBean(menuResp, SysMenuApi.class));
    }

    private boolean hasMenuAuth(Collection<FlatteningAuthority> authorities, SysMenuApi sysMenuApi) {
        //基于自己的权限
        if (MenuTypeConstant.AuthType.OWNER.getCode().equals(sysMenuApi.getAuthType())) {
            Long apiId = sysMenuApi.getId();
            return getSysMenuAuths().stream().filter(a -> a.getApiId().equals(apiId)).map(a -> new FlatteningAuthority(a.getAuthority(), a.getDescription())).anyMatch(authorities::contains);
        } else if (MenuTypeConstant.AuthType.PARENT.getCode().equals(sysMenuApi.getAuthType())) {
            //基于父菜单的权限
            Long parentId = sysMenuApi.getParentId();
            Optional<SysMenuApi> first = getApiMenus().stream().filter(m -> m.getId().equals(parentId)).findFirst();
            if (!first.isPresent()) {
                //已经到顶了，找不到 top对应的parent的菜单
                log.info("上层追溯到根菜单，仍未找到对应的权限");
                return false;
            }
            return hasMenuAuth(authorities, first.get());
        } else {
            throw new BizException("菜单权限类型错误: " + sysMenuApi.getAuthType());
        }
    }

    /**
     * 获取菜单列表
     * @return
     */
    private List<SysMenuRoute> getMenuRoutes() {
        if (!cacheEnabled) {
            return sysMenuRouteMpService.list();
        }
        return authMenuStore.getRouteMenus(() -> sysMenuRouteMpService.list());
    }

    /**
     * 获取菜单列表
     * @return
     */
    private List<SysMenuApi> getApiMenus() {
        if (!cacheEnabled) {
            return sysMenuApiMpService.list();
        }
        return authMenuStore.getApiMenus(() -> sysMenuApiMpService.list());
    }

    /**
     * 获取菜单权限
     * @return
     */
    private List<SysAuthMenu> getSysMenuAuths() {
        if (!cacheEnabled) {
            return menuAuthService.list();
        }
        return authMenuStore.getAuthMenus(() -> menuAuthService.list());
    }

    /**
     * Creates a new {@code DefaultSysAuthMenuComposite} instance.
     *
     * @param sysMenuApiMpService 菜单API（sys_menu_api 表）数据服务
     * @param sysMenuRouteMpService 菜单路由（sys_menu_route 表）数据服务
     * @param menuAuthService 菜单权限（sys_auth_menu 表）数据服务
     * @param authMenuStore 菜单缓存存储，isCache 为 true 时经由它读写菜单与权限数据
     */
    public DefaultSysAuthMenuComposite(final SysMenuApiMpService sysMenuApiMpService, final SysMenuRouteMpService sysMenuRouteMpService, final SysAuthMenuMpService menuAuthService, final AuthMenuStore authMenuStore) {
        this.sysMenuApiMpService = sysMenuApiMpService;
        this.sysMenuRouteMpService = sysMenuRouteMpService;
        this.menuAuthService = menuAuthService;
        this.authMenuStore = authMenuStore;
    }
}
