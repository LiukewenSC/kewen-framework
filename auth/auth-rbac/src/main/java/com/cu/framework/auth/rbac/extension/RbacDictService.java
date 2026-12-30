package com.cu.framework.auth.rbac.extension;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.auth.rbac.model.req.DictDefineAddReq;
import com.cu.framework.auth.rbac.model.req.DictDefineUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DictDefineResp;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.support.utils.MybatisPageExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据字典定义管理服务：定义列表/分页、新增校验、按类型校验配置更新、删除时级联清理值。
 * 默认值在落库前经独立加密服务加密，查询时解密；定义更新不回查已有字典值。
 *
 * @author kewen
 * @since 2026-12-29
 */
public class RbacDictService {

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DictValueService dictValueService;
    private final TextCipher textCipher;
    private final DictMaskService dictMaskService;

    public RbacDictService(SysDictDefineMpService sysDictDefineMpService,
                           DictValueService dictValueService,
                           TextCipher textCipher,
                           DictMaskService dictMaskService) {
        this.sysDictDefineMpService = sysDictDefineMpService;
        this.dictValueService = dictValueService;
        this.textCipher = textCipher;
        this.dictMaskService = dictMaskService;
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
            result.add(toResp(define));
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
                        resps.add(toResp(define));
                    }
                    return resps;
                });
    }

    /**
     * 新增字典定义：校验类型受策略支持、类型专属配置合法、同类型下编码唯一；
     * 加密定义的非空默认值加密后持久化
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
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(
                req.valueType(), req.maxLength(), req.maxValue(), req.options());
        long exists = sysDictDefineMpService.count(
                new LambdaQueryWrapper<SysDictDefine>()
                        .eq(SysDictDefine::getType, type)
                        .eq(SysDictDefine::getCode, code));
        if (exists > 0) {
            throw new BizException("字典编码已存在: " + code);
        }
        String defaultValue = DictValueRules.normalizeValue(spec, req.defaultValue());
        boolean storageEncrypted = Boolean.TRUE.equals(req.storageEncrypted());
        boolean displayEncrypted = Boolean.TRUE.equals(req.displayEncrypted());
        DictMaskConfig maskConfig = normalizeDisplayConfig(type, spec.valueType(), displayEncrypted, req.maskConfig());
        SysDictDefine define = new SysDictDefine()
                .setType(type)
                .setCode(code)
                .setName(name)
                .setValueType(spec.valueType())
                .setMaxLength(spec.maxLength())
                .setMaxValue(spec.maxValue())
                .setListOptions(DictValueRules.serializeOptions(spec.options()))
                .setStorageEncrypted(storageEncrypted)
                .setDisplayEncrypted(displayEncrypted)
                .setMaskConfig(DictValueRules.serializeMaskConfig(maskConfig))
                .setDefaultValue(encryptValue(defaultValue, storageEncrypted))
                .setRemark(req.remark());
        return sysDictDefineMpService.save(define);
    }

    /**
     * 修改字典定义：只允许改 name、remark、大小限制、options、displayEncrypted、maskConfig 与 defaultValue；
     * type、code 与 storageEncrypted 保持不变；更新后默认值必须仍符合约束，不查询或改写已有值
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
        String remark = req.remark() != null ? req.remark() : existing.getRemark();
        String valueType = DictValueRules.normalizeValueType(existing.getValueType());
        Integer maxLength = req.maxLength() != null ? req.maxLength() : existing.getMaxLength();
        String maxValue = req.maxValue() != null ? req.maxValue() : existing.getMaxValue();
        List<DictOption> rawOptions = req.options() != null
                ? req.options()
                : DictValueRules.deserializeOptions(existing.getListOptions());
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(valueType, maxLength, maxValue, rawOptions);
        String existingDefault = decryptValue(existing.getDefaultValue(), Boolean.TRUE.equals(existing.getStorageEncrypted()));
        String defaultValue = req.defaultValue() != null
                ? DictValueRules.normalizeValue(spec, req.defaultValue())
                : DictValueRules.normalizeValue(spec, existingDefault);
        boolean encrypted = Boolean.TRUE.equals(existing.getStorageEncrypted());
        boolean displayEncrypted = req.displayEncrypted() != null
                ? Boolean.TRUE.equals(req.displayEncrypted())
                : Boolean.TRUE.equals(existing.getDisplayEncrypted());
        DictMaskConfig maskConfig;
        if (!displayEncrypted) {
            maskConfig = null;
        } else {
            DictMaskConfig candidate = req.maskConfig() != null
                    ? req.maskConfig()
                    : DictValueRules.deserializeMaskConfig(existing.getMaskConfig());
            maskConfig = normalizeDisplayConfig(existing.getType(), valueType, true, candidate);
        }
        LambdaUpdateWrapper<SysDictDefine> wrapper = new LambdaUpdateWrapper<SysDictDefine>()
                .eq(SysDictDefine::getId, existing.getId())
                .set(SysDictDefine::getName, name)
                .set(SysDictDefine::getRemark, remark)
                .set(SysDictDefine::getMaxLength, spec.maxLength())
                .set(SysDictDefine::getMaxValue, spec.maxValue())
                .set(SysDictDefine::getListOptions, DictValueRules.serializeOptions(spec.options()))
                .set(SysDictDefine::getDisplayEncrypted, displayEncrypted)
                .set(SysDictDefine::getMaskConfig, DictValueRules.serializeMaskConfig(maskConfig))
                .set(SysDictDefine::getDefaultValue, encryptValue(defaultValue, encrypted));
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

    private DictDefineResp toResp(SysDictDefine define) {
        String valueType = define.getValueType() == null
                ? DictTypeConstant.VALUE_TYPE_TEXT
                : define.getValueType();
        List<DictOption> options = DictTypeConstant.VALUE_TYPE_LIST.equals(valueType)
                ? DictValueRules.deserializeOptions(define.getListOptions())
                : null;
        DictMaskConfig maskConfig = Boolean.TRUE.equals(define.getDisplayEncrypted())
                ? DictValueRules.deserializeMaskConfig(define.getMaskConfig())
                : null;
        String defaultValue = decryptValue(define.getDefaultValue(), Boolean.TRUE.equals(define.getStorageEncrypted()));
        if (DictValueRules.isBlank(defaultValue)) {
            defaultValue = null;
        }
        return DictDefineResp.from(define, options, maskConfig, defaultValue);
    }

    private DictMaskConfig normalizeDisplayConfig(String type, String valueType, boolean displayEncrypted,
                                                  DictMaskConfig maskConfig) {
        if (!displayEncrypted) {
            return null;
        }
        if (!DictTypeConstant.USER.equals(type)) {
            throw new BizException("仅USER类型支持展示加密");
        }
        if (!DictTypeConstant.VALUE_TYPE_TEXT.equals(valueType)
                && !DictTypeConstant.VALUE_TYPE_NUMBER.equals(valueType)) {
            throw new BizException("仅TEXT与NUMBER类型支持展示加密");
        }
        if (maskConfig == null) {
            throw new BizException("展示加密必须配置脱敏规则");
        }
        return dictMaskService.normalize(maskConfig);
    }

    private String encryptValue(String plain, boolean encrypted) {
        if (plain == null) {
            return null;
        }
        return encrypted ? textCipher.encrypt(plain) : plain;
    }

    private String decryptValue(String stored, boolean encrypted) {
        if (DictValueRules.isBlank(stored)) {
            return null;
        }
        return encrypted ? textCipher.decrypt(stored) : stored;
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
