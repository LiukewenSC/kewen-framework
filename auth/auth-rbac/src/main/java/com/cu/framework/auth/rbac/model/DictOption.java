package com.cu.framework.auth.rbac.model;

/**
 * 单选列表选项：value 用于保存与校验，label 用于展示
 *
 * @param value 选项值
 * @param label 选项标签
 * @author kewen
 * @since 2026-12-29
 */
public record DictOption(String value, String label) {
}
