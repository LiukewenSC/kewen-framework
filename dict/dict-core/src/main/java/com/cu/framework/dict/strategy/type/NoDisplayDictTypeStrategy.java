package com.cu.framework.dict.strategy.type;

import com.cu.framework.dict.service.DictMaskService;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * 不支持展示加密的字典类型策略基类：开启展示加密直接拒绝
 *
 * @author kewen
 * @since 2026-12-30
 */
public abstract class NoDisplayDictTypeStrategy extends AbstractDictTypeStrategy {

    protected NoDisplayDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    /**
     * 该类型下任何值类型都不支持展示加密
     */
    @Override
    public boolean supportsDisplayEncryption(String valueType) {
        return false;
    }

    /**
     * 未开启展示加密时归一化为 null；一旦尝试开启直接拒绝（未授权展示加密的类型与兜底类型）
     */
    @Override
    public DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted,
                                                 DictMaskConfig maskConfig) {
        if (!displayEncrypted) {
            return null;
        }
        throw new BizException("不支持的展示加密类型");
    }
}
