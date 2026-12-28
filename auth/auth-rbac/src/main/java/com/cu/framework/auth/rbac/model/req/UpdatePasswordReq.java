package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;

/**
 * 修改密码
 *
 * @param oldPassword 旧密码，未加密，必填
 * @param newPassword 新密码，未加密，必填
 * @author kewen
 * @since 2024-08-22
 */
public record UpdatePasswordReq(
        @NotBlank String oldPassword,
        @NotBlank String newPassword) {
}
