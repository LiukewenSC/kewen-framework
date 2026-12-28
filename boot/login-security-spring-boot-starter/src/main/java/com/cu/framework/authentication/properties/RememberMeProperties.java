package com.cu.framework.authentication.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 方糖的参数
 * @author kewen
 * @since 2024-011-26
 */
@ConfigurationProperties("cu.security.remember-me")
public class RememberMeProperties {
    /**
     * 是否开启记住我
     */
    private boolean enabled = true;
    /**
     * 记住我的key
     */
    private String rememberParameter = "remember-me";
    /**
     * 记住时间，单位秒，默认30天
     */
    private Integer validitySeconds = 2592000;
    public RememberMeProperties() {
    }

    /**
     * 是否开启记住我
     */
    public boolean isEnabled() {
        return this.enabled;
    }

    /**
     * 记住我的key
     */
    public String getRememberParameter() {
        return this.rememberParameter;
    }

    /**
     * 记住时间，单位秒，默认30天
     */
    public Integer getValiditySeconds() {
        return this.validitySeconds;
    }

    /**
     * 是否开启记住我
     */
    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 记住我的key
     */
    public void setRememberParameter(final String rememberParameter) {
        this.rememberParameter = rememberParameter;
    }

    /**
     * 记住时间，单位秒，默认30天
     */
    public void setValiditySeconds(final Integer validitySeconds) {
        this.validitySeconds = validitySeconds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RememberMeProperties)) return false;
        final RememberMeProperties other = (RememberMeProperties) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isEnabled() != other.isEnabled()) return false;
        final Object this$validitySeconds = this.getValiditySeconds();
        final Object other$validitySeconds = other.getValiditySeconds();
        if (this$validitySeconds == null ? other$validitySeconds != null : !this$validitySeconds.equals(other$validitySeconds)) return false;
        final Object this$rememberParameter = this.getRememberParameter();
        final Object other$rememberParameter = other.getRememberParameter();
        if (this$rememberParameter == null ? other$rememberParameter != null : !this$rememberParameter.equals(other$rememberParameter)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof RememberMeProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isEnabled() ? 79 : 97);
        final Object $validitySeconds = this.getValiditySeconds();
        result = result * PRIME + ($validitySeconds == null ? 43 : $validitySeconds.hashCode());
        final Object $rememberParameter = this.getRememberParameter();
        result = result * PRIME + ($rememberParameter == null ? 43 : $rememberParameter.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RememberMeProperties(enabled=" + this.isEnabled() + ", rememberParameter=" + this.getRememberParameter() + ", validitySeconds=" + this.getValiditySeconds() + ")";
    }
}
