package com.cu.framework.auth.rbac.model.resp;

import lombok.Data;

/**
 * 管理员重置用户密码响应：仅后台生成密码时回传一次性明文
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserResetPasswordResp {

    /** 是否由后台生成密码 */
    private Boolean generated;

    /** 后台生成的明文密码；调用方指定密码时为 null */
    private String password;
}
