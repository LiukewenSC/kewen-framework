package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.rbac.extension.RbacOrganizationService;
import com.cu.framework.auth.rbac.model.req.DeptAddReq;
import com.cu.framework.auth.rbac.model.req.DeptUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DeptBasicResp;
import com.cu.framework.auth.rbac.model.resp.DeptResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.auth.rbac.mp.service.SysDeptMpService;
import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.model.Result;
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
 * 部门管理接口（/rbac/dept），提供部门的列表、分页、新增、修改与删除，以及部门层级校验、删除守卫与直属成员查询，方法上的 @AuthMenu 用于生成菜单权限标识
 * @author kewen
 * @since 2026-02-12
 */
@RestController
@RequestMapping("/rbac/dept")
public class RbacDeptController {
    private final SysDeptMpService sysDeptMpService;
    private final RbacOrganizationService rbacOrganizationService;

    /**
     * 查询全部部门列表（GET /rbac/dept/list，菜单权限"部门列表"），保持原始轻量响应，不查询直属成员数
     * @return 部门列表
     */
    @GetMapping("/list")
    @AuthMenu
    @AuthMenuDoc(name = "部门列表")
    public Result<List<DeptBasicResp>> listDept() {
        List<DeptBasicResp> list = rbacOrganizationService.toDeptBasicResps(sysDeptMpService.list());
        return Result.success(list);
    }

    /**
     * 分页查询部门（GET /rbac/dept/page，菜单权限"部门分页"），保持原始轻量响应，不查询直属成员数
     * @param req 分页请求参数
     * @return 部门分页结果
     */
    @GetMapping("/page")
    @AuthMenu
    @AuthMenuDoc(name = "部门分页")
    public Result<PageResult<DeptBasicResp>> pageDept(@Validated PageReq req) {
        PageResult<DeptBasicResp> pageResult = MybatisPageExecutor.pageAndConvert(req, sysDeptMpService, null, rbacOrganizationService::toDeptBasicResps);
        return Result.success(pageResult);
    }

    /**
     * 查询全部部门详情列表（GET /rbac/dept/detail/list，菜单权限继承部门相关），附带直属成员数
     * @return 部门详情列表
     */
    @GetMapping("/detail/list")
    @AuthMenu
    @AuthMenuDoc(name = "部门详情列表")
    public Result<List<DeptResp>> listDeptDetail() {
        List<SysDept> list = sysDeptMpService.list();
        return Result.success(rbacOrganizationService.toDeptResps(list));
    }

    /**
     * 分页查询部门详情（GET /rbac/dept/detail/page，菜单权限继承部门相关），附带直属成员数
     * @param req 分页请求参数
     * @return 部门详情分页结果
     */
    @GetMapping("/detail/page")
    @AuthMenu
    @AuthMenuDoc(name = "部门详情分页")
    public Result<PageResult<DeptResp>> pageDeptDetail(@Validated PageReq req) {
        PageResult<DeptResp> pageResult = MybatisPageExecutor.pageAndConvert(req, sysDeptMpService, null, rbacOrganizationService::toDeptResps);
        return Result.success(pageResult);
    }

    /**
     * 新增部门（POST /rbac/dept/add，菜单权限"添加部门"），校验上级存在
     * @param sysDept 待新增的部门
     * @return 是否新增成功
     */
    @PostMapping("/add")
    @AuthMenu
    @AuthMenuDoc(name = "添加部门")
    public Result<Boolean> add(@RequestBody @Validated DeptAddReq req) {
        boolean b = rbacOrganizationService.addDept(req);
        return Result.success(b);
    }

    /**
     * 按 ID 修改部门（POST /rbac/dept/update），请求体未携带 ID 时抛出异常，校验上级存在且不成环
     * @param sysDept 待更新的部门，ID 必填
     * @return 是否修改成功
     */
    @PostMapping("/update")
    @AuthMenu
    @AuthMenuDoc(name = "修改部门")
    public Result<Boolean> update(@RequestBody @Validated DeptUpdateReq req) {
        boolean b = rbacOrganizationService.updateDept(req);
        return Result.success(b);
    }

    /**
     * 按 ID 删除部门（POST /rbac/dept/delete，菜单权限"删除部门"），有子部门或直属成员时拒绝
     * @param idReq 携带部门 ID 的请求体
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthMenu
    @AuthMenuDoc(name = "删除部门")
    public Result<Boolean> delete(@RequestBody @Validated IdReq idReq) {
        boolean b = rbacOrganizationService.deleteDept(idReq.getId());
        return Result.success(b);
    }

    /**
     * 查询部门直属成员（GET /rbac/dept/user/list，菜单权限继承部门相关）
     * @param deptId 部门 ID
     * @return 直属成员列表（含部门摘要）
     */
    @GetMapping("/user/list")
    @AuthMenu
    @AuthMenuDoc(name = "部门成员列表")
    public Result<List<UserResp>> listDeptUsers(@RequestParam("deptId") Long deptId) {
        return Result.success(rbacOrganizationService.listDeptUsers(deptId));
    }
    public RbacDeptController(final SysDeptMpService sysDeptMpService, final RbacOrganizationService rbacOrganizationService) {
        this.sysDeptMpService = sysDeptMpService;
        this.rbacOrganizationService = rbacOrganizationService;
    }
}
