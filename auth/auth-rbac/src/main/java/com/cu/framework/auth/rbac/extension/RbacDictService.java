package com.cu.framework.auth.rbac.extension;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.auth.rbac.model.req.DictDefineAddReq;
import com.cu.framework.auth.rbac.model.req.DictDefineUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DictDefineResp;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.support.utils.MybatisPageExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据字典定义管理服务：定义列表/分页、新增校验、仅改名与备注、删除时级联清理值
 *
 * @author kewen
 * @since 2026-12-29
 */
public class RbacDictService {

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DictValueService dictValueService;

    public RbacDictService(SysDictDefineMpService sysDictDefineMpService,
                           DictValueService dictValueService) {
        this.sysDictDefineMpService = sysDictDefineMpService;
        this.dictValueService = dictValueService;
    }

    /**
     * 查询字典定义列表，可选按类型过滤
     *
     * @param type 字典类型，为空时查询全部
     * @return 字典定义列表
     */
    public List<DictDefineResp> list(String type) {
        List<SysDictDefine> defines = sysDictDefineMpService.list(listWrapper(type));
        if (defines == null || defines.isEmpty()) {
            return Collections.emptyList();
        }
        List<DictDefineResp> result = new ArrayList<>(defines.size());
        for (SysDictDefine define : defines) {
            result.add(DictDefineResp.from(define));
        }
        return result;
    }

    /**
     * 分页查询字典定义，可选按类型过滤
     *
     * @param pageReq 分页请求
     * @param type    字典类型，为空时查询全部
     * @return 字典定义分页结果
     */
    public PageResult<DictDefineResp> page(PageReq pageReq, String type) {
        MybatisPageExecutor.Query<SysDictDefine> query =
                new MybatisPageExecutor.Query<SysDictDefine>().setWrapper(listWrapper(type));
        return MybatisPageExecutor.pageAndConvert(pageReq, sysDictDefineMpService, query,
                list -> {
                    List<DictDefineResp> resps = new ArrayList<>(list.size());
                    for (SysDictDefine define : list) {
                        resps.add(DictDefineResp.from(define));
                    }
                    return resps;
                });
    }

    /**
     * 新增字典定义：校验类型受策略支持、值类型仅 TEXT、同类型下编码唯一
     *
     * @param req 新增请求
     * @return 是否新增成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean add(DictDefineAddReq req) {
        if (req == null) {
            throw new BizException("字典定义信息不能为空");
        }
        String type = requireNotBlank(req.type(), "字典类型不能为空");
        String code = requireNotBlank(req.code(), "字典编码不能为空");
        String name = requireNotBlank(req.name(), "字典名称不能为空");
        if (!dictValueService.supportsType(type)) {
            throw new BizException("不支持的字典类型: " + type);
        }
        String valueType = req.valueType() == null || req.valueType().trim().isEmpty()
                ? DictTypeConstant.VALUE_TYPE_TEXT
                : req.valueType().trim();
        if (!DictTypeConstant.VALUE_TYPE_TEXT.equals(valueType)) {
            throw new BizException("值类型仅支持TEXT");
        }
        long exists = sysDictDefineMpService.count(
                new LambdaQueryWrapper<SysDictDefine>()
                        .eq(SysDictDefine::getType, type)
                        .eq(SysDictDefine::getCode, code));
        if (exists > 0) {
            throw new BizException("字典编码已存在: " + code);
        }
        SysDictDefine define = new SysDictDefine()
                .setType(type)
                .setCode(code)
                .setName(name)
                .setValueType(valueType)
                .setRemark(req.remark());
        return sysDictDefineMpService.save(define);
    }

    /**
     * 修改字典定义：只允许改 name 与 remark，type 与 code 保持不变
     *
     * @param req 修改请求
     * @return 是否修改成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean update(DictDefineUpdateReq req) {
        if (req == null || req.id() == null) {
            throw new BizException("字典定义ID为空");
        }
        SysDictDefine existing = requireDefine(req.id());
        String name = existing.getName();
        if (req.name() != null) {
            name = requireNotBlank(req.name(), "字典名称不能为空");
        }
        LambdaUpdateWrapper<SysDictDefine> wrapper = new LambdaUpdateWrapper<SysDictDefine>()
                .eq(SysDictDefine::getId, existing.getId())
                .set(SysDictDefine::getName, name);
        if (req.remark() != null) {
            wrapper.set(SysDictDefine::getRemark, req.remark());
        }
        return sysDictDefineMpService.update(wrapper);
    }

    /**
     * 删除字典定义：同一事务内先按定义类型清理值，再删除定义
     *
     * @param dictId 字典定义 ID
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long dictId) {
        if (dictId == null) {
            throw new BizException("字典定义ID不能为空");
        }
        requireDefine(dictId);
        dictValueService.deleteByDict(dictId);
        return sysDictDefineMpService.removeById(dictId);
    }

    private SysDictDefine requireDefine(Long dictId) {
        SysDictDefine define = sysDictDefineMpService.getById(dictId);
        if (define == null) {
            throw new BizException("字典定义不存在");
        }
        return define;
    }

    private static LambdaQueryWrapper<SysDictDefine> listWrapper(String type) {
        LambdaQueryWrapper<SysDictDefine> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq(SysDictDefine::getType, type.trim());
        }
        wrapper.orderByAsc(SysDictDefine::getId);
        return wrapper;
    }

    private static String requireNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BizException(message);
        }
        return value.trim();
    }
}
