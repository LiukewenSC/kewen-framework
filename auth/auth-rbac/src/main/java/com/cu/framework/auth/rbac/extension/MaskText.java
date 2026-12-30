package com.cu.framework.auth.rbac.extension;

/**
 * 脱敏文本辅助工具
 *
 * @author kewen
 * @since 2026-12-30
 */
final class MaskText {

    private MaskText() {
    }

    static String stars(int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append('*');
        }
        return builder.toString();
    }
}
