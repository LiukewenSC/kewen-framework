package com.cu.framework.dict.strategy.mask;

/**
 * 脱敏文本辅助工具
 *
 * @author kewen
 * @since 2026-12-30
 */
final class MaskText {

    private MaskText() {
    }

    /**
     * 生成指定数量的掩码字符 *；数量小于等于 0 时返回空串
     */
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
