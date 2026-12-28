package com.cu.framework.authentication.loginpage;

import java.util.List;

/**
 * 登录方式清单，供前端登录页按条渲染登录入口。
 * <p>
 * 只包含发起登录所需的最小信息：协议类别、注册标识、展示名、发起地址。
 * 本对象会被未经认证的请求读到，因此绝不承载客户端密钥、密钥库口令、证书或资源路径等机密。
 *
 * @param password 账号密码登录所需的提交信息
 * @param sso      单点登录入口列表，没有身份源时为空列表
 * @author kewen
 * @since 2026-10-16
 */
public record LoginOptions(Password password, List<Sso> sso) {

    /**
     * 账号密码登录的提交地址与字段名
     *
     * @param loginUrl          提交地址，取自 cu.security.login.password.login-url
     * @param usernameParameter 用户名的参数名
     * @param passwordParameter 密码的参数名
     * @author kewen
     * @since 2026-10-16
     */
    public record Password(String loginUrl, String usernameParameter, String passwordParameter) {
    }

    /**
     * 一条单点登录入口
     *
     * @param protocol       协议类别，取值 oauth2 | oidc | saml
     * @param registrationId 身份源注册标识
     * @param displayName    前端展示名，恒不为 null 与空串
     * @param loginUrl       发起登录的地址
     * @author kewen
     * @since 2026-10-16
     */
    public record Sso(String protocol, String registrationId, String displayName, String loginUrl) {
    }
}
