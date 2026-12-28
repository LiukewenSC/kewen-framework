package com.cu.framework.authentication.password.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 默认配置
 * @author kewen
 * @since 2024-07-02
 */
@ConfigurationProperties("cu.security.login.password")
public class SecurityLoginProperties {
    /**
     * 登录的url
     */
    private String loginUrl = "/login";
    /**
     * 用户名参数名
     */
    private String usernameParameter = "username";
    /**
     * 密码参数名
     */
    private String passwordParameter = "password";
    public SecurityLoginProperties() {
    }

    /**
     * 登录的url
     */
    public String getLoginUrl() {
        return this.loginUrl;
    }

    /**
     * 用户名参数名
     */
    public String getUsernameParameter() {
        return this.usernameParameter;
    }

    /**
     * 密码参数名
     */
    public String getPasswordParameter() {
        return this.passwordParameter;
    }

    /**
     * 登录的url
     */
    public void setLoginUrl(final String loginUrl) {
        this.loginUrl = loginUrl;
    }

    /**
     * 用户名参数名
     */
    public void setUsernameParameter(final String usernameParameter) {
        this.usernameParameter = usernameParameter;
    }

    /**
     * 密码参数名
     */
    public void setPasswordParameter(final String passwordParameter) {
        this.passwordParameter = passwordParameter;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecurityLoginProperties)) return false;
        final SecurityLoginProperties other = (SecurityLoginProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$loginUrl = this.getLoginUrl();
        final Object other$loginUrl = other.getLoginUrl();
        if (this$loginUrl == null ? other$loginUrl != null : !this$loginUrl.equals(other$loginUrl)) return false;
        final Object this$usernameParameter = this.getUsernameParameter();
        final Object other$usernameParameter = other.getUsernameParameter();
        if (this$usernameParameter == null ? other$usernameParameter != null : !this$usernameParameter.equals(other$usernameParameter)) return false;
        final Object this$passwordParameter = this.getPasswordParameter();
        final Object other$passwordParameter = other.getPasswordParameter();
        if (this$passwordParameter == null ? other$passwordParameter != null : !this$passwordParameter.equals(other$passwordParameter)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SecurityLoginProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $loginUrl = this.getLoginUrl();
        result = result * PRIME + ($loginUrl == null ? 43 : $loginUrl.hashCode());
        final Object $usernameParameter = this.getUsernameParameter();
        result = result * PRIME + ($usernameParameter == null ? 43 : $usernameParameter.hashCode());
        final Object $passwordParameter = this.getPasswordParameter();
        result = result * PRIME + ($passwordParameter == null ? 43 : $passwordParameter.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecurityLoginProperties(loginUrl=" + this.getLoginUrl() + ", usernameParameter=" + this.getUsernameParameter() + ", passwordParameter=" + this.getPasswordParameter() + ")";
    }
}
