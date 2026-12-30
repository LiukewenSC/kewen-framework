package com.cu.framework.dict.strategy.type;

import com.cu.framework.dict.service.DictMaskService;

/**
 * 兜底字典类型策略：未注册专属策略的宿主自定义字典类型使用本策略，不允许开启展示加密
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DefaultDictTypeStrategy extends NoDisplayDictTypeStrategy {

    public DefaultDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    @Override
    public String type() {
        return "";
    }
}
