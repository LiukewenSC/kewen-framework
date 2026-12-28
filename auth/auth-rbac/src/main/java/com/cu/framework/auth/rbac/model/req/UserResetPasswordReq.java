package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

/**
 * 管理员重置用户密码请求：password 为空或空白时由服务端生成密码
 *
 * @param userId   用户 ID，必填
 * @param password 可选的新密码；为空或空白时由后台生成
 * @author kewen
 * @since 2026-12-26
 */
public record UserResetPasswordReq(
        @NotNull(message = "用户ID不能为空") Long userId,
        String password) {
}
