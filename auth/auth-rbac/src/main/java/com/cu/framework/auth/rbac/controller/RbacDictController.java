package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.req.DictDefineUpdateReq;
import com.cu.framework.dict.model.resp.DictDefineResp;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.model.Result;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据字典定义管理接口（/rbac/dict）：只管理字典定义；字典值不直接暴露 Controller，
 * 由用户/部门/角色各自的业务接口读写
 *
 * @author kewen
 * @since 2026-12-29
 */
@RestController
@RequestMapping("/rbac/dict")
@AuthMenu
@AuthMenuDoc(name = "数据字典")
public class RbacDictController {

    private final DictDefineService dictDefineService;

    public RbacDictController(final DictDefineService dictDefineService) {
        this.dictDefineService = dictDefineService;
    }

    /**
     * 查询字典定义列表（GET /rbac/dict/list），可按类型过滤
     *
     * @param type 字典类型，可选
     * @return 字典定义列表
     */
    @GetMapping("/list")
    @AuthMenu
    @AuthMenuDoc(name = "字典定义列表")
    public Result<List<DictDefineResp>> list(@RequestParam(value = "type", required = false) String type) {
        return Result.success(dictDefineService.list(type));
    }

    /**
     * 分页查询字典定义（GET /rbac/dict/page），可按类型过滤
     *
     * @param pageReq 分页参数
     * @param type    字典类型，可选
     * @return 字典定义分页结果
     */
    @GetMapping("/page")
    @AuthMenu
    @AuthMenuDoc(name = "字典定义分页")
    public Result<PageResult<DictDefineResp>> page(@Validated PageReq pageReq,
                                                  @RequestParam(value = "type", required = false) String type) {
        return Result.success(dictDefineService.page(pageReq, type));
    }

    /**
     * 新增字典定义（POST /rbac/dict/add）
     *
     * @param req 新增请求
     * @return 是否新增成功
     */
    @PostMapping("/add")
    @AuthMenu
    @AuthMenuDoc(name = "新增字典定义")
    public Result<Boolean> add(@RequestBody @Validated DictDefineAddReq req) {
        return Result.success(dictDefineService.add(req));
    }

    /**
     * 修改字典定义（POST /rbac/dict/update），type、code 与 storageEncrypted 建档后不可修改
     *
     * @param req 修改请求
     * @return 是否修改成功
     */
    @PostMapping("/update")
    @AuthMenu
    @AuthMenuDoc(name = "修改字典定义")
    public Result<Boolean> update(@RequestBody @Validated DictDefineUpdateReq req) {
        return Result.success(dictDefineService.update(req));
    }

    /**
     * 删除字典定义（POST /rbac/dict/delete），同时清理其字典值
     *
     * @param idReq 字典定义 ID
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthMenu
    @AuthMenuDoc(name = "删除字典定义")
    public Result<Boolean> delete(@RequestBody @Validated IdReq idReq) {
        if (idReq == null) {
            throw new BizException("请求不能为空");
        }
        return Result.success(dictDefineService.delete(idReq.getId()));
    }
}
