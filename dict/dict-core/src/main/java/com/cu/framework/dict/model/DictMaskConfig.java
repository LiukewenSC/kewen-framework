package com.cu.framework.dict.model;

/**
 * 展示脱敏规则配置：type 为规则类型，CUSTOM 规则使用 prefix/suffix 指定保留首尾字符数。
 * 约束：type 归一化为大写；CUSTOM 的 prefix/suffix 必填、非负且两者之和大于 0；
 * 其它内置规则（PHONE/EMAIL/NAME/ID_CARD）不允许携带 prefix/suffix。
 *
 * @param type   规则类型 PHONE/EMAIL/NAME/ID_CARD/CUSTOM/PASSWORD 或宿主扩展类型
 * @param prefix 保留首字符数，仅 CUSTOM 使用
 * @param suffix 保留尾字符数，仅 CUSTOM 使用
 * @author kewen
 * @since 2026-12-30
 */
public record DictMaskConfig(String type, Integer prefix, Integer suffix) {
}
