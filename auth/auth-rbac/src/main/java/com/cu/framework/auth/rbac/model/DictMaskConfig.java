package com.cu.framework.auth.rbac.model;

/**
 * 展示脱敏规则配置：type 为规则类型，CUSTOM 规则使用 prefix/suffix 指定保留首尾字符数
 *
 * @param type   规则类型 PHONE/EMAIL/NAME/ID_CARD/CUSTOM 或宿主扩展类型
 * @param prefix 保留首字符数，仅 CUSTOM 使用
 * @param suffix 保留尾字符数，仅 CUSTOM 使用
 * @author kewen
 * @since 2026-12-30
 */
public record DictMaskConfig(String type, Integer prefix, Integer suffix) {
}
