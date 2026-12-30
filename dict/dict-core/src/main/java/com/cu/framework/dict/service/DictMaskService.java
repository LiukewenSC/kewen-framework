package com.cu.framework.dict.service;

import com.cu.framework.dict.model.DictMaskConfig;

/**
 * 展示脱敏规则解析服务接口：负责规则类型解析、配置校验归一化与脱敏调用。
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictMaskService {

    /**
     * 校验并规范化脱敏规则配置；未注册规则类型直接报错。
     *
     * @param config 原始规则配置
     * @return 规范化配置
     */
    DictMaskConfig normalize(DictMaskConfig config);

    /**
     * 解析字典定义持久化的脱敏规则 JSON。
     *
     * @param json 存储 JSON
     * @return 规则配置，空白时返回 null
     */
    DictMaskConfig parseStored(String json);

    /**
     * 对已规范化的规则配置应用脱敏。
     *
     * @param config 规则配置
     * @param value  原始明文
     * @return 脱敏结果
     */
    String mask(DictMaskConfig config, String value);
}
