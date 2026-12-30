package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * 不支持展示加密的字典类型策略基类：开启展示加密直接拒绝
 *
 * @author kewen
 * @since 2026-12-30
 */
abstract class NoDisplayDictTypeStrategy extends AbstractDictTypeStrategy {

    protected NoDisplayDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    @Override
    public boolean supportsDisplayEncryption(String valueType) {
        return false;
    }

    @Override
    public DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted,
                                                 DictMaskConfig maskConfig) {
        if (!displayEncrypted) {
            return null;
        }
        throw new BizException("仅USER类型支持展示加密");
    }
}
