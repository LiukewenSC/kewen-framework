package com.cu.framework.auth.rbac.model;

/**
 * 数据字典相关常量：字典类型与值类型。type 使用字符串码，便于宿主通过策略扩展新类型
 *
 * @author kewen
 * @since 2026-12-29
 */
public final class DictTypeConstant {

    private DictTypeConstant() {
    }

    /** 用户类型 */
    public static final String USER = "USER";

    /** 部门类型 */
    public static final String DEPT = "DEPT";

    /** 角色类型 */
    public static final String ROLE = "ROLE";

    /** 文本值类型 */
    public static final String VALUE_TYPE_TEXT = "TEXT";

    /** 数字值类型 */
    public static final String VALUE_TYPE_NUMBER = "NUMBER";

    /** 单选列表值类型 */
    public static final String VALUE_TYPE_LIST = "LIST";

    /** 布尔值类型 */
    public static final String VALUE_TYPE_BOOLEAN = "BOOLEAN";
}
