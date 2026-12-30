package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;

/**
 * EMAIL 脱敏规则：保留本地部分首字符与 @ 后域名，本地部分其余字符按个数补 *；
 * 本地部分长度为 1 时本地字符也掩码；缺少 @ 或本地/域名为空时全掩码
 *
 * @author kewen
 * @since 2026-12-30
 */
public class EmailMaskStrategy implements DictMaskStrategy {

    public static final String TYPE = "EMAIL";

    @Override
    public String type() {
        return TYPE;
    }

    /**
     * EMAIL 规则不接受自定义保留位数；多余前缀/后缀配置视为非法
     */
    @Override
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config.prefix() != null || config.suffix() != null) {
            throw new BizException("EMAIL规则不支持prefix或suffix");
        }
        return new DictMaskConfig(TYPE, null, null);
    }

    /**
     * 按 @ 拆分：保留本地部分首字符与域名，本地部分其余字符按个数补 *；
     * 本地部分仅 1 位时该字符也掩码为 *；缺少 @ 或本地/域名为空时整体隐藏
     */
    @Override
    public String mask(DictMaskConfig config, String value) {
        if (value == null) {
            return null;
        }
        int at = value.indexOf('@');
        if (at <= 0 || at == value.length() - 1) {
            return MaskText.stars(value.length());
        }
        String local = value.substring(0, at);
        String domain = value.substring(at + 1);
        if (local.length() == 1) {
            return "*@" + domain;
        }
        return local.substring(0, 1) + MaskText.stars(local.length() - 1) + "@" + domain;
    }
}
