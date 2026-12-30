package com.cu.framework.dict.service.impl;

import com.cu.framework.dict.rule.DictValueRules;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.DictOption;
import com.cu.framework.dict.model.DictValueType;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.req.DictDefineUpdateReq;
import com.cu.framework.dict.model.resp.DictDefineResp;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.support.utils.MybatisPageExecutor;
import com.cu.framework.basic.utils.JsonUtil;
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
public class DictDefineServiceImpl implements DictDefineService {

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DictValueService dictValueService;
    private final TextCipher textCipher;
    private final DictMaskService dictMaskService;
    private final DictTypeService dictTypeService;

    public DictDefineServiceImpl(SysDictDefineMpService sysDictDefineMpService,
                           DictValueService dictValueService,
                           TextCipher textCipher,
                           DictMaskService dictMaskService,
                           DictTypeService dictTypeService) {
        this.sysDictDefineMpService = sysDictDefineMpService;
        this.dictValueService = dictValueService;
        this.textCipher = textCipher;
        this.dictMaskService = dictMaskService;
        this.dictTypeService = dictTypeService;
    }

    /**
     * 查询字典定义列表，可选按类型过滤；按 ID 升序返回，响应中不回填任何字典值。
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
            // 逐条转换：解析选项/脱敏规则并解密默认值，返回给管理端可读配置
            result.add(toResp(define));
        }
        return result;
    }

    /**
     * 分页查询字典定义，可选按类型过滤；过滤与排序规则同 {@link #list(String)}。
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
                        // 分页结果同样逐条解析为接口响应模型
                        resps.add(toResp(define));
                    }
                    return resps;
                });
    }

    /**
     * 新增字典定义。
     * 流程：基础字段校验 → 值类型与类型专属配置规范化 → (type, code) 唯一性校验
     * → 默认值与展示加密规则校验 → 存储加密默认值后落库。
     * 展示加密只影响读取时的脱敏，不改变默认值的存储加密开关。
     *
     * @param req 新增请求
     * @return 是否新增成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean add(DictDefineAddReq req) {
        if (req == null) {
            throw new BizException("字典定义信息不能为空");
        }
        // 1. 基础字段去空白后校验非空
        String type = requireNotBlank(req.type(), "字典类型不能为空");
        String code = requireNotBlank(req.code(), "字典编码不能为空");
        String name = requireNotBlank(req.name(), "字典名称不能为空");
        // 2. 类型必须能由值存储策略处理（任意非空类型由默认策略兜底，或由自定义策略支持）
        if (!dictValueService.supportsType(type)) {
            throw new BizException("不支持的字典类型: " + type);
        }
        // 3. 校验并规范化值类型专属配置（TEXT 长度、NUMBER 最大值、LIST 选项等）
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(
                req.valueType(), req.maxLength(), req.maxValue(), req.options());
        // 4. 同一 (type, code) 只允许存在一个定义
        long exists = sysDictDefineMpService.count(
                new LambdaQueryWrapper<SysDictDefine>()
                        .eq(SysDictDefine::getType, type)
                        .eq(SysDictDefine::getCode, code));
        if (exists > 0) {
            throw new BizException("字典编码已存在: " + code);
        }
        // 5. 默认值按当前约束校验并规范化；空白归一化为 null
        String defaultValue = DictValueRules.normalizeValue(spec, req.defaultValue());
        boolean storageEncrypted = Boolean.TRUE.equals(req.storageEncrypted());
        boolean displayEncrypted = Boolean.TRUE.equals(req.displayEncrypted());
        // 6. 展示加密配置交字典类型策略校验：按已注册策略决定是否允许并规范化脱敏规则
        DictMaskConfig maskConfig = dictTypeService.normalizeDisplayConfig(type, spec.valueType(),
                displayEncrypted, req.maskConfig());
        // 7. 组装实体：选项与脱敏规则以 JSON 持久化；默认值仅在存储加密开启时加密落库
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
                .setMaskConfig(JsonUtil.toJson(maskConfig))
                .setDefaultValue(encryptValue(defaultValue, storageEncrypted))
                .setRemark(req.remark());
        return sysDictDefineMpService.save(define);
    }

    /**
     * 修改字典定义：只允许改 name、remark、大小限制、options、displayEncrypted、maskConfig 与 defaultValue；
     * type、code 与 storageEncrypted 保持不变；更新后默认值必须仍符合约束，不查询或改写已有值。
     * 修改展示加密配置只影响后续读取的脱敏行为，不需要重写已有字典值。
     *
     * @param req 修改请求
     * @return 是否修改成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean update(DictDefineUpdateReq req) {
        if (req == null || req.id() == null) {
            throw new BizException("字典定义ID为空");
        }
        // 1. 加载原定义：未提交字段（null）沿用旧值，便于局部更新
        SysDictDefine existing = requireDefine(req.id());
        String name = existing.getName();
        if (req.name() != null) {
            name = requireNotBlank(req.name(), "字典名称不能为空");
        }
        String remark = req.remark() != null ? req.remark() : existing.getRemark();
        // 2. 值类型不可变；合并大小限制/选项后重新规范化，确保类型专属配置仍合法
        String valueType = DictValueRules.normalizeValueType(existing.getValueType());
        Integer maxLength = req.maxLength() != null ? req.maxLength() : existing.getMaxLength();
        String maxValue = req.maxValue() != null ? req.maxValue() : existing.getMaxValue();
        List<DictOption> rawOptions = req.options() != null
                ? req.options()
                : DictValueRules.deserializeOptions(existing.getListOptions());
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(valueType, maxLength, maxValue, rawOptions);
        // 3. 默认值：提交新值则校验；未提交则先解密旧默认值，再按更新后的约束重新校验
        String existingDefault = decryptValue(existing.getDefaultValue(), Boolean.TRUE.equals(existing.getStorageEncrypted()));
        String defaultValue = req.defaultValue() != null
                ? DictValueRules.normalizeValue(spec, req.defaultValue())
                : DictValueRules.normalizeValue(spec, existingDefault);
        // 4. 展示加密配置：未提交 displayEncrypted 保持原开关；开启时优先使用提交的规则，
        //    否则解析已存规则；关闭时统一归一化为 null
        boolean encrypted = Boolean.TRUE.equals(existing.getStorageEncrypted());
        boolean displayEncrypted = req.displayEncrypted() != null
                ? Boolean.TRUE.equals(req.displayEncrypted())
                : Boolean.TRUE.equals(existing.getDisplayEncrypted());
        DictMaskConfig rawMaskConfig = displayEncrypted
                ? (req.maskConfig() != null
                        ? req.maskConfig()
                        : dictMaskService.parseStored(existing.getMaskConfig()))
                : null;
        DictMaskConfig maskConfig = dictTypeService.normalizeDisplayConfig(existing.getType(), valueType,
                displayEncrypted, rawMaskConfig);
        // 5. 只更新可编辑列；type、code、storageEncrypted 不在 set 中，保持建档值不可变
        LambdaUpdateWrapper<SysDictDefine> wrapper = new LambdaUpdateWrapper<SysDictDefine>()
                .eq(SysDictDefine::getId, existing.getId())
                .set(SysDictDefine::getName, name)
                .set(SysDictDefine::getRemark, remark)
                .set(SysDictDefine::getMaxLength, spec.maxLength())
                .set(SysDictDefine::getMaxValue, spec.maxValue())
                .set(SysDictDefine::getListOptions, DictValueRules.serializeOptions(spec.options()))
                .set(SysDictDefine::getDisplayEncrypted, displayEncrypted)
                .set(SysDictDefine::getMaskConfig, JsonUtil.toJson(maskConfig))
                .set(SysDictDefine::getDefaultValue, encryptValue(defaultValue, encrypted));
        return sysDictDefineMpService.update(wrapper);
    }

    /**
     * 删除字典定义：同一事务内先按定义类型清理值，再删除定义；任一步失败整体回滚。
     *
     * @param dictId 字典定义 ID
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long dictId) {
        if (dictId == null) {
            throw new BizException("字典定义ID不能为空");
        }
        // 1. 定义不存在直接抛业务异常，避免静默成功
        requireDefine(dictId);
        // 2. 先通过该类型对应的值存储策略清理全部字典值
        dictValueService.deleteByDict(dictId);
        // 3. 再删除字典定义本身
        return sysDictDefineMpService.removeById(dictId);
    }

    private DictDefineResp toResp(SysDictDefine define) {
        // 历史定义缺少 value_type 时按 TEXT 兼容处理
        String valueType = define.getValueType() == null
                ? DictValueType.TEXT
                : define.getValueType();
        // 仅 LIST 类型返回选项；其它类型统一为 null
        List<DictOption> options = DictValueType.LIST.equals(valueType)
                ? DictValueRules.deserializeOptions(define.getListOptions())
                : null;
        // 仅开启展示加密的定义解析脱敏规则；关闭时对外保持 null
        DictMaskConfig maskConfig = Boolean.TRUE.equals(define.getDisplayEncrypted())
                ? dictMaskService.parseStored(define.getMaskConfig())
                : null;
        // 管理端定义查询返回可读默认值：存储加密定义先解密，空白统一为 null
        String defaultValue = decryptValue(define.getDefaultValue(), Boolean.TRUE.equals(define.getStorageEncrypted()));
        if (DictValueRules.isBlank(defaultValue)) {
            defaultValue = null;
        }
        return DictDefineResp.from(define, options, maskConfig, defaultValue);
    }

    /**
     * 默认值落库转换：仅在存储加密开启时调用 TextCipher 加密，展示加密不影响落库形态
     */
    private String encryptValue(String plain, boolean encrypted) {
        if (plain == null) {
            return null;
        }
        return encrypted ? requireTextCipher().encrypt(plain) : plain;
    }

    /**
     * 默认值读取转换：空白按未配置处理；存储加密定义解密后返回明文，解密失败直接抛出
     */
    private String decryptValue(String stored, boolean encrypted) {
        if (DictValueRules.isBlank(stored)) {
            return null;
        }
        return encrypted ? requireTextCipher().decrypt(stored) : stored;
    }

    /**
     * 解析加密服务：未配置时仅在执行加解密操作时失败关闭，不影响非加密定义
     */
    private TextCipher requireTextCipher() {
        if (textCipher == null) {
            throw new BizException("加密服务未配置");
        }
        return textCipher;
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
