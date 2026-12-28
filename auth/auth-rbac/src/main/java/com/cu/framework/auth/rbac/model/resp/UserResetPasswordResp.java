package com.cu.framework.auth.rbac.model.resp;

/**
 * 管理员重置用户密码响应：仅后台生成密码时回传一次性明文
 *
 * @param generated 是否由后台生成密码
 * @param password  后台生成的明文密码；调用方指定密码时为 null
 * @author kewen
 * @since 2026-12-26
 */
public record UserResetPasswordResp(Boolean generated, String password) {
}
