package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员重置用户密码请求：password 为空或空白时由服务端生成密码
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserResetPasswordReq {

    /** 用户 ID，必填 */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 可选的新密码；为空或空白时由后台生成 */
    private String password;
}
