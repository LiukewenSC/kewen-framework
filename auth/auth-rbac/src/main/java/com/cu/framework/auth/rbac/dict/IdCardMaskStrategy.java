package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * ID_CARD 脱敏规则：保留前 6 后 4 字符，中间按原字符数补 *；总长不超过 10 时全掩码
 *
 * @author kewen
 * @since 2026-12-30
 */
public class IdCardMaskStrategy implements DictMaskStrategy {

    public static final String TYPE = "ID_CARD";

    @Override
    public String type() {
        return TYPE;
    }

    /**
     * ID_CARD 规则不接受自定义保留位数；多余前缀/后缀配置视为非法
     */
    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config.prefix() != null || config.suffix() != null) {
            throw new BizException("ID_CARD规则不支持prefix或suffix");
        }
        return new DictMaskConfig(TYPE, null, null);
    }

    /**
     * 保留前 6 与后 4 位，中间按原字符数补 *；总长不超过 10 位时整体隐藏
     */
    @Override
    public String mask(DictMaskConfig config, String value) {
        if (value == null) {
            return null;
        }
        if (value.length() <= 10) {
            return MaskText.stars(value.length());
        }
        return value.substring(0, 6) + MaskText.stars(value.length() - 10)
                + value.substring(value.length() - 4);
    }
}
