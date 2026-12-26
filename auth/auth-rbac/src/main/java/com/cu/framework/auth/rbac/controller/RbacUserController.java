package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.rbac.extension.RbacOrganizationService;
import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.req.UserDeptSaveReq;
import com.cu.framework.auth.rbac.model.resp.UserDeptResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.model.Result;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.support.utils.MybatisPageExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/**
 * 用户
 *
 * @author kewen
 * @since 2024-07-29
 */
@RestController
@RequestMapping("/rbac/user")
@AuthMenu
@AuthMenuDoc(name = "用户相关")
public class RbacUserController {

    @Autowired
    SysUserMpService sysUserMpService;

    @Autowired
    RbacOrganizationService rbacOrganizationService;

    /**
     * 查询全部用户列表（GET /rbac/user/list，菜单权限"用户列表"），保持原始轻量响应，不查询关联摘要
     * @return 用户列表
     */
    @GetMapping("/list")
    @AuthMenu
    @AuthMenuDoc(name = "用户列表")
    public Result<List<SysUser>> listUser(){
        List<SysUser> list = sysUserMpService.list();
        return Result.success(list);
    }
    /**
     * 分页查询用户（GET /rbac/user/page，菜单权限"分页"），保持原始轻量响应，不查询关联摘要
     * @param pageReq 分页请求参数
     * @return 用户分页结果
     */
    @GetMapping("/page")
    @AuthMenu
    @AuthMenuDoc(name = "分页")
    public Result<PageResult<SysUser>> pageUser(@Validated PageReq pageReq){
        PageResult<SysUser> result = MybatisPageExecutor.pageAndConvert(pageReq, sysUserMpService);
        return Result.success(result);
    }
    /**
     * 查询全部用户详情列表（GET /rbac/user/detail/list，菜单权限继承用户相关），附带所属部门与角色摘要
     * @return 用户详情列表
     */
    @GetMapping("/detail/list")
    @AuthMenu
    @AuthMenuDoc(name = "用户详情列表")
    public Result<List<UserResp>> listUserDetail(){
        List<SysUser> list = sysUserMpService.list();
        return Result.success(rbacOrganizationService.toUserResps(list));
    }
    /**
     * 分页查询用户详情（GET /rbac/user/detail/page，菜单权限继承用户相关），附带所属部门与角色摘要
     * @param pageReq 分页请求参数
     * @return 用户详情分页结果
     */
    @GetMapping("/detail/page")
    @AuthMenu
    @AuthMenuDoc(name = "用户详情分页")
    public Result<PageResult<UserResp>> pageUserDetail(@Validated PageReq pageReq){
        PageResult<UserResp> result = MybatisPageExecutor.pageAndConvert(
                pageReq, sysUserMpService, null, rbacOrganizationService::toUserResps);
        return Result.success(result);
    }
    /**
     * 新增用户（POST /rbac/user/add，菜单权限"新增"），必须携带主要部门，可携带兼任部门，事务写入用户与部门关联
     * @param req 待新增的用户与部门归属
     * @return 是否新增成功
     */
    @PostMapping("/add")
    @AuthMenu
    @AuthMenuDoc(name = "新增")
    public Result<Boolean> add(@RequestBody UserAddReq req){
        boolean b = rbacOrganizationService.addUserWithDepts(req);
        return Result.success(b);
    }
    /**
     * 按 ID 修改用户（POST /rbac/user/update，菜单权限"修改用户"），请求体未携带 ID 时抛出异常，不改变部门与角色关联
     * @param sysUser 待更新的用户，ID 必填
     * @return 是否修改成功
     */
    @PostMapping("/update")
    @AuthMenu
    @AuthMenuDoc(name = "修改用户")
    public Result<Boolean> update(@RequestBody SysUser sysUser){
        if (sysUser.getId()==null){
            throw new BizException("用户ID为空");
        }
        boolean b = sysUserMpService.updateById(sysUser);
        return Result.success(b);
    }
    /**
     * 按 ID 删除用户（POST /rbac/user/delete，菜单权限"删除用户"），同时清理其部门、角色与凭证关联
     * @param idReq 携带用户 ID 的请求体
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthMenu
    @AuthMenuDoc(name = "删除用户")
    public Result<Boolean> delete(@RequestBody @Validated IdReq idReq){
        boolean b = rbacOrganizationService.deleteUser(idReq.getId());
        return Result.success(b);
    }

    /**
     * 查询用户所属部门（GET /rbac/user/dept/list，菜单权限继承用户相关）
     * @param userId 用户 ID
     * @return 所属部门列表，主要部门排在首位
     */
    @GetMapping("/dept/list")
    @AuthMenu
    @AuthMenuDoc(name = "用户部门列表")
    public Result<List<UserDeptResp>> listUserDepts(@RequestParam("userId") Long userId){
        return Result.success(rbacOrganizationService.listUserDepts(userId));
    }

    /**
     * 全量保存用户部门归属（POST /rbac/user/dept/save，菜单权限继承用户相关）
     * @param req 用户、主要部门与兼任部门
     * @return 是否保存成功
     */
    @PostMapping("/dept/save")
    @AuthMenu
    @AuthMenuDoc(name = "保存用户部门")
    public Result<Boolean> saveUserDepts(@RequestBody UserDeptSaveReq req){
        if (req == null) {
            throw new BizException("请求不能为空");
        }
        rbacOrganizationService.saveUserDepts(req.getUserId(), req.getPrimaryDeptId(), req.getExtraDeptIds());
        return Result.success(true);
    }
}
