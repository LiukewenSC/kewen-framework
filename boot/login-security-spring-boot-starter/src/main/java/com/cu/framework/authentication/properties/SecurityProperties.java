package com.cu.framework.authentication.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 2026/02/12
 *
 * @author kewen
 * @since 1.0
 */
@ConfigurationProperties("cu.security")
public class SecurityProperties {
    /**
     * 当前用户接口地址；由 auth-rbac-security-spring-boot-starter 的 /currentUser 端点读取。
     * 仅引入 login-security-spring-boot-starter 时不会提供该端点，本项不生效
     */
    private String currentUserUrl = "/currentUser";
    public SecurityProperties() {
    }

    /**
     * 当前用户接口地址；由 auth-rbac-security-spring-boot-starter 的 /currentUser 端点读取。
     * 仅引入 login-security-spring-boot-starter 时不会提供该端点，本项不生效
     */
    public String getCurrentUserUrl() {
        return this.currentUserUrl;
    }

    /**
     * 当前用户接口地址；由 auth-rbac-security-spring-boot-starter 的 /currentUser 端点读取。
     * 仅引入 login-security-spring-boot-starter 时不会提供该端点，本项不生效
     */
    public void setCurrentUserUrl(final String currentUserUrl) {
        this.currentUserUrl = currentUserUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecurityProperties)) return false;
        final SecurityProperties other = (SecurityProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$currentUserUrl = this.getCurrentUserUrl();
        final Object other$currentUserUrl = other.getCurrentUserUrl();
        if (this$currentUserUrl == null ? other$currentUserUrl != null : !this$currentUserUrl.equals(other$currentUserUrl)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SecurityProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $currentUserUrl = this.getCurrentUserUrl();
        result = result * PRIME + ($currentUserUrl == null ? 43 : $currentUserUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecurityProperties(currentUserUrl=" + this.getCurrentUserUrl() + ")";
    }
}
