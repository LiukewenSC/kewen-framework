package com.cu.framework.authentication.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 方糖的参数
 * @author kewen
 * @since 2024-011-26
 */
@ConfigurationProperties("cu.security.session")
public class SessionProperties {
    /**
     * 最大session数量
     */
    private int maximumSessions = 10;
    /**
     * 到了最大session是阻止还是过期最久的(最早的踢下线)
     */
    private boolean maxSessionsPreventsLogin = false;
    public SessionProperties() {
    }

    /**
     * 最大session数量
     */
    public int getMaximumSessions() {
        return this.maximumSessions;
    }

    /**
     * 到了最大session是阻止还是过期最久的(最早的踢下线)
     */
    public boolean isMaxSessionsPreventsLogin() {
        return this.maxSessionsPreventsLogin;
    }

    /**
     * 最大session数量
     */
    public void setMaximumSessions(final int maximumSessions) {
        this.maximumSessions = maximumSessions;
    }

    /**
     * 到了最大session是阻止还是过期最久的(最早的踢下线)
     */
    public void setMaxSessionsPreventsLogin(final boolean maxSessionsPreventsLogin) {
        this.maxSessionsPreventsLogin = maxSessionsPreventsLogin;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SessionProperties)) return false;
        final SessionProperties other = (SessionProperties) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getMaximumSessions() != other.getMaximumSessions()) return false;
        if (this.isMaxSessionsPreventsLogin() != other.isMaxSessionsPreventsLogin()) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SessionProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getMaximumSessions();
        result = result * PRIME + (this.isMaxSessionsPreventsLogin() ? 79 : 97);
        return result;
    }

    @Override
    public String toString() {
        return "SessionProperties(maximumSessions=" + this.getMaximumSessions() + ", maxSessionsPreventsLogin=" + this.isMaxSessionsPreventsLogin() + ")";
    }
}
