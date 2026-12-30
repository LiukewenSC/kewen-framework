package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.dict.strategy.type.AbstractDictTypeStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.DictValueType;

/**
 * USER 字典类型策略：展示加密仅允许 TEXT/NUMBER 值类型，开启时需合法脱敏规则
 *
 * @author kewen
 * @since 2026-12-30
 */
public class UserDictTypeStrategy extends AbstractDictTypeStrategy {

    public UserDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    @Override
    public String type() {
        return DictTypeConstant.USER;
    }

    @Override
    public boolean supportsDisplayEncryption(String valueType) {
        return DictValueType.TEXT.equals(valueType)
                || DictValueType.NUMBER.equals(valueType);
    }

    /**
     * USER 展示加密配置校验流程：
     * 未开启返回 null → 仅 TEXT/NUMBER 允许 → 规则配置必填 → 交由 DictMaskService 校验并规范化规则。
     * 校验失败直接抛业务异常，由定义服务中止新增/修改。
     */
    @Override
    public DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted,
                                                 DictMaskConfig maskConfig) {
        if (!displayEncrypted) {
            return null;
        }
        if (!supportsDisplayEncryption(valueType)) {
            throw new BizException("仅TEXT与NUMBER类型支持展示加密");
        }
        if (maskConfig == null) {
            throw new BizException("展示加密必须配置脱敏规则");
        }
        if (dictMaskService() == null) {
            throw new BizException("脱敏服务未配置");
        }
        return dictMaskService().normalize(maskConfig);
    }
}
