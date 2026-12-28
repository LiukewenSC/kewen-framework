package com.cu.framework.auth.core.entity;

/**
 * 登录用户
 */
public class CurrentUser {
    private String username;
    public CurrentUser() {
    }
    public String getUsername() {
        return this.username;
    }

    /**
     * @return {@code this}.
     */
    public CurrentUser setUsername(final String username) {
        this.username = username;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CurrentUser)) return false;
        final CurrentUser other = (CurrentUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof CurrentUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CurrentUser(username=" + this.getUsername() + ")";
    }
}
