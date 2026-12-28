package com.cu.framework.auth.rbac.model;

/**
 * 菜单相关类型常量。以枚举定义语义、以 code 与数据库中的 Integer 列交互
 *
 * @author kewen
 * @since 2023-04-07
 */
public final class MenuTypeConstant {

    private MenuTypeConstant() {
    }

    /**
     * 路由/菜单类型（对应 sys_menu_route.type）
     */
    public enum MenuType {
        /** 菜单 */
        MENU_TYPE_MENU(1),
        /** 按钮 */
        MENU_TYPE_BUTTON(2);

        private final Integer code;

        MenuType(Integer code) {
            this.code = code;
        }

        public Integer getCode() {
            return code;
        }

        public static MenuType of(Integer code) {
            for (MenuType t : values()) {
                if (t.code.equals(code)) {
                    return t;
                }
            }
            return null;
        }
    }

    /**
     * 菜单权限类型（对应 sys_menu_api.auth_type）
     */
    public enum AuthType {
        /** 基于自身权限 */
        OWNER(1),
        /** 基于父菜单权限 */
        PARENT(2);

        private final Integer code;

        AuthType(Integer code) {
            this.code = code;
        }

        public Integer getCode() {
            return code;
        }

        public static AuthType of(Integer code) {
            for (AuthType t : values()) {
                if (t.code.equals(code)) {
                    return t;
                }
            }
            return null;
        }
    }
}
