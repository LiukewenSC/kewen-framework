package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * NAME 脱敏规则：保留首字符，其余按原字符数补 *；单字符时全掩码
 *
 * @author kewen
 * @since 2026-12-30
 */
public class NameMaskStrategy implements DictMaskStrategy {

    public static final String TYPE = "NAME";

    @Override
    public String type() {
        return TYPE;
    }

    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config.prefix() != null || config.suffix() != null) {
            throw new BizException("NAME规则不支持prefix或suffix");
        }
        return new DictMaskConfig(TYPE, null, null);
    }

    @Override
    public String mask(DictMaskConfig config, String value) {
        if (value == null) {
            return null;
        }
        if (value.length() == 1) {
            return "*";
        }
        return value.substring(0, 1) + MaskText.stars(value.length() - 1);
    }
}
