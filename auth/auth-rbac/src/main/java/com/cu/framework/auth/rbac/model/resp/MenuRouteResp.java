package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysMenuRoute;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 菜单路由响应对象
 *
 * @author kewen
 * @since 2022-12-01
 */
@Data
public class MenuRouteResp implements TreeUtil.TreeBase<MenuRouteResp, Long> {

    /** 主键 id */
    private Long id;

    /** 路由名称 */
    private String name;

    /** 父路由 ID */
    private Long parentId;

    /** 链接或路径 */
    private String path;

    /** 重定向路径 */
    private String redirect;

    /** 组件名 */
    private String component;

    /** 元信息 */
    private Map<String, Object> meta;

    /** 图片地址 */
    private String icon;

    /** 是否隐藏菜单 */
    private Boolean hidden;

    /** 请求地址 ID */
    private Long apiId;

    /** 类型：1-菜单 2-按钮 3-外部链接 */
    private Integer type;

    /** 描述 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;

    /** 是否删除 */
    private Boolean deleted;

    /** 子路由节点 */
    protected List<MenuRouteResp> children;

    /**
     * 从 SysMenuRoute 实体转换为路由响应对象
     *
     * @param sysMenuRoute 菜单路由实体
     * @return 路由响应对象
     */
    public static MenuRouteResp from(SysMenuRoute sysMenuRoute) {
        return BeanUtil.toBean(sysMenuRoute, MenuRouteResp.class);
    }
}
