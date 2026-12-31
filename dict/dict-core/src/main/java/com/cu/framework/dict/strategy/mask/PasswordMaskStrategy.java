package com.cu.framework.dict.strategy.mask;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * PASSWORD 脱敏规则：隐藏全部字符，按原字符数逐个替换为 *，不保留任何明文字符
 *
 * @author kewen
 * @since 2026-12-31
 */
public class PasswordMaskStrategy implements DictMaskStrategy {

    public static final String TYPE = "PASSWORD";

    @Override
    public String type() {
        return TYPE;
    }

    /**
     * PASSWORD 规则不接受自定义保留位数；多余前缀/后缀配置视为非法
     */
    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config.prefix() != null || config.suffix() != null) {
            throw new BizException("PASSWORD规则不支持prefix或suffix");
        }
        return new DictMaskConfig(TYPE, null, null);
    }

    /**
     * 全字符掩码：按输入长度生成等量 *；输入为 null 返回 null，空串返回空串
     */
    @Override
    public String mask(DictMaskConfig config, String value) {
        if (value == null) {
            return null;
        }
        return MaskText.stars(value.length());
    }
}
