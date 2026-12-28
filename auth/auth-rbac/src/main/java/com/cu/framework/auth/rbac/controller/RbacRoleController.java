package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.rbac.extension.RbacOrganizationService;
import com.cu.framework.auth.rbac.model.req.RoleAddReq;
import com.cu.framework.auth.rbac.model.req.RoleUpdateReq;
import com.cu.framework.auth.rbac.model.req.RoleUserSaveReq;
import com.cu.framework.auth.rbac.model.resp.RoleBasicResp;
import com.cu.framework.auth.rbac.model.resp.RoleResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.auth.rbac.mp.service.SysRoleMpService;
import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.model.Result;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.support.utils.MybatisPageExecutor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * 角色管理接口（/rbac/role），提供角色的列表、分页、新增、修改与删除，以及角色关联用户维护，方法上的 @AuthMenu 用于生成菜单权限标识
 * @author kewen
 * @since 2026-02-12
 */
@RestController
@RequestMapping("/rbac/role")
public class RbacRoleController {
    private final SysRoleMpService sysRoleMpService;
    private final RbacOrganizationService rbacOrganizationService;

    /**
     * 查询全部角色列表（GET /rbac/role/list，菜单权限"角色列表"），保持原始轻量响应，不查询关联用户数
     * @return 角色列表
     */
    @GetMapping("/list")
    @AuthMenu
    @AuthMenuDoc(name = "角色列表")
    public Result<List<RoleBasicResp>> listRole() {
        List<RoleBasicResp> list = rbacOrganizationService.toRoleBasicResps(sysRoleMpService.list());
        return Result.success(list);
    }

    /**
     * 分页查询角色（GET /rbac/role/page，菜单权限"角色分页"），保持原始轻量响应，不查询关联用户数
     * @param req 分页请求参数
     * @return 角色分页结果
     */
    @GetMapping("/page")
    @AuthMenu
    @AuthMenuDoc(name = "角色分页")
    public Result<PageResult<RoleBasicResp>> pageRole(@Validated PageReq req) {
        PageResult<RoleBasicResp> pageResult = MybatisPageExecutor.pageAndConvert(req, sysRoleMpService, null, rbacOrganizationService::toRoleBasicResps);
        return Result.success(pageResult);
    }

    /**
     * 查询全部角色详情列表（GET /rbac/role/detail/list，菜单权限继承角色相关），附带关联用户数
     * @return 角色详情列表
     */
    @GetMapping("/detail/list")
    @AuthMenu
    @AuthMenuDoc(name = "角色详情列表")
    public Result<List<RoleResp>> listRoleDetail() {
        List<SysRole> list = sysRoleMpService.list();
        return Result.success(rbacOrganizationService.toRoleResps(list));
    }

    /**
     * 分页查询角色详情（GET /rbac/role/detail/page，菜单权限继承角色相关），附带关联用户数
     * @param req 分页请求参数
     * @return 角色详情分页结果
     */
    @GetMapping("/detail/page")
    @AuthMenu
    @AuthMenuDoc(name = "角色详情分页")
    public Result<PageResult<RoleResp>> pageRoleDetail(@Validated PageReq req) {
        PageResult<RoleResp> pageResult = MybatisPageExecutor.pageAndConvert(req, sysRoleMpService, null, rbacOrganizationService::toRoleResps);
        return Result.success(pageResult);
    }

    /**
     * 新增角色（POST /rbac/role/add，菜单权限"添加角色"）
     * @param sysRole 待新增的角色
     * @return 是否新增成功
     */
    @PostMapping("/add")
    @AuthMenu
    @AuthMenuDoc(name = "添加角色")
    public Result<Boolean> add(@RequestBody @Validated RoleAddReq req) {
        boolean b = rbacOrganizationService.addRole(req);
        return Result.success(b);
    }

    /**
     * 按 ID 修改角色（POST /rbac/role/update，菜单权限"修改角色"），请求体未携带 ID 时抛出异常
     * @param sysRole 待更新的角色，ID 必填
     * @return 是否修改成功
     */
    @PostMapping("/update")
    @AuthMenu
    @AuthMenuDoc(name = "修改角色")
    public Result<Boolean> update(@RequestBody @Validated RoleUpdateReq req) {
        boolean b = rbacOrganizationService.updateRole(req);
        return Result.success(b);
    }

    /**
     * 按 ID 删除角色（POST /rbac/role/delete，菜单权限"删除角色"），同时清理其用户关联
     * @param idReq 携带角色 ID 的请求体
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthMenu
    @AuthMenuDoc(name = "删除角色")
    public Result<Boolean> delete(@RequestBody @Validated IdReq idReq) {
        boolean b = rbacOrganizationService.deleteRole(idReq.getId());
        return Result.success(b);
    }

    /**
     * 查询角色关联用户（GET /rbac/role/user/list，菜单权限继承角色相关）
     * @param roleId 角色 ID
     * @return 关联用户列表（含部门摘要）
     */
    @GetMapping("/user/list")
    @AuthMenu
    @AuthMenuDoc(name = "角色用户列表")
    public Result<List<UserResp>> listRoleUsers(@RequestParam("roleId") Long roleId) {
        return Result.success(rbacOrganizationService.listRoleUsers(roleId));
    }

    /**
     * 全量保存角色关联用户（POST /rbac/role/user/save，菜单权限继承角色相关）
     * @param req 角色与用户 ID 集合
     * @return 是否保存成功
     */
    @PostMapping("/user/save")
    @AuthMenu
    @AuthMenuDoc(name = "保存角色用户")
    public Result<Boolean> saveRoleUsers(@RequestBody @Validated RoleUserSaveReq req) {
        if (req == null) {
            throw new BizException("请求不能为空");
        }
        rbacOrganizationService.saveRoleUsers(req.roleId(), req.userIds());
        return Result.success(true);
    }
    public RbacRoleController(final SysRoleMpService sysRoleMpService, final RbacOrganizationService rbacOrganizationService) {
        this.sysRoleMpService = sysRoleMpService;
        this.rbacOrganizationService = rbacOrganizationService;
    }
}
