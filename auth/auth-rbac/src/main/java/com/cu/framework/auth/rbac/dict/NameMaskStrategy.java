package com.cu.framework.auth.rbac.dict;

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

    /**
     * NAME 规则不接受自定义保留位数；多余前缀/后缀配置视为非法
     */
    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config.prefix() != null || config.suffix() != null) {
            throw new BizException("NAME规则不支持prefix或suffix");
        }
        return new DictMaskConfig(TYPE, null, null);
    }

    /**
     * 保留首字符，其余字符按个数补 *；单字符姓名整体隐藏
     */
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
