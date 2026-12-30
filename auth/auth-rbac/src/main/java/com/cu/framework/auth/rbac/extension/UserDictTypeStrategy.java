package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;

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
        return DictTypeConstant.VALUE_TYPE_TEXT.equals(valueType)
                || DictTypeConstant.VALUE_TYPE_NUMBER.equals(valueType);
    }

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
