package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * CUSTOM 脱敏规则：prefix/suffix 为非负整数且两者之和大于 0；
 * 长度大于两者之和时保留首 prefix 与尾 suffix，中间按原字符数补 *，否则全掩码
 *
 * @author kewen
 * @since 2026-12-30
 */
public class CustomMaskStrategy implements DictMaskStrategy {

    public static final String TYPE = "CUSTOM";

    @Override
    public String type() {
        return TYPE;
    }

    /**
     * CUSTOM 配置校验：prefix/suffix 必填且均为非负整数，两者之和必须大于 0，
     * 使用 long 求和避免极大整数溢出绕过校验
     */
    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        Integer prefix = config.prefix();
        Integer suffix = config.suffix();
        if (prefix == null || suffix == null || prefix < 0 || suffix < 0
                || ((long) prefix + suffix) <= 0) {
            throw new BizException("CUSTOM脱敏规则需提供非负prefix与suffix且两者之和大于0");
        }
        return new DictMaskConfig(TYPE, prefix, suffix);
    }

    /**
     * 长度大于 prefix+suffix 时保留首 prefix 与尾 suffix，中间按隐藏字符数补 *；
     * 否则整体隐藏，避免中间没有可隐藏字符时仍暴露完整原值
     */
    @Override
    public String mask(DictMaskConfig config, String value) {
        if (value == null) {
            return null;
        }
        int prefix = config.prefix();
        int suffix = config.suffix();
        if (value.length() <= prefix + suffix) {
            return MaskText.stars(value.length());
        }
        int end = value.length() - suffix;
        return value.substring(0, prefix) + MaskText.stars(end - prefix) + value.substring(end);
    }
}
