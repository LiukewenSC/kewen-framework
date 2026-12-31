package com.cu.framework.dict.strategy.mask;

import com.cu.framework.dict.model.DictMaskConfig;

/**
 * 展示脱敏策略：按规则类型校验配置并把原始字符串转换为脱敏字符串。
 * 内置 PHONE/EMAIL/NAME/ID_CARD/CUSTOM/PASSWORD 六种实现；宿主声明自定义 Bean 可扩展规则类型。
 * 策略只处理字符串与配置，不接触字典存储与加解密实现。
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictMaskStrategy {

    /**
     * 支持的脱敏规则类型（大写）
     *
     * @return 规则类型
     */
    String type();

    /**
     * 校验并规范化规则配置
     *
     * @param config 规则配置，type 已规范化为大写
     * @return 规范化后的配置
     */
    DictMaskConfig normalize(DictMaskConfig config);

    /**
     * 把原始字符串转换为脱敏字符串
     *
     * @param config 已规范化的规则配置
     * @param value  原始明文
     * @return 脱敏字符串，入参为 null 时返回 null
     */
    String mask(DictMaskConfig config, String value);
}
