package com.cu.framework.authentication.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 单点登录（OAuth2 / OIDC / SAML2）三类协议共用的登录属性
 *
 * @author kewen
 * @since 2026-10-16
 */
@ConfigurationProperties("cu.security.login.sso")
public class SsoLoginProperties {
    /**
     * 单点登录结果页地址：流程结束（无论成功还是失败）后浏览器要回到的前端页面，无默认值。
     * 留空时三类协议的成功与失败响应都保持 JSON 输出，行为与该属性引入之前一致；
     * 配置后成败都回到同一个地址，靠查询参数里的结果标记区分。
     * 写相对地址时由容器按当前请求的 scheme/host/port 解析，写绝对地址则原样使用，
     * 因此同一项同时适用于同源页面与独立部署的前端。
     */
    private String resultUrl;
    public SsoLoginProperties() {
    }

    /**
     * 单点登录结果页地址：流程结束（无论成功还是失败）后浏览器要回到的前端页面，无默认值。
     * 留空时三类协议的成功与失败响应都保持 JSON 输出，行为与该属性引入之前一致；
     * 配置后成败都回到同一个地址，靠查询参数里的结果标记区分。
     * 写相对地址时由容器按当前请求的 scheme/host/port 解析，写绝对地址则原样使用，
     * 因此同一项同时适用于同源页面与独立部署的前端。
     */
    public String getResultUrl() {
        return this.resultUrl;
    }

    /**
     * 单点登录结果页地址：流程结束（无论成功还是失败）后浏览器要回到的前端页面，无默认值。
     * 留空时三类协议的成功与失败响应都保持 JSON 输出，行为与该属性引入之前一致；
     * 配置后成败都回到同一个地址，靠查询参数里的结果标记区分。
     * 写相对地址时由容器按当前请求的 scheme/host/port 解析，写绝对地址则原样使用，
     * 因此同一项同时适用于同源页面与独立部署的前端。
     */
    public void setResultUrl(final String resultUrl) {
        this.resultUrl = resultUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SsoLoginProperties)) return false;
        final SsoLoginProperties other = (SsoLoginProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resultUrl = this.getResultUrl();
        final Object other$resultUrl = other.getResultUrl();
        if (this$resultUrl == null ? other$resultUrl != null : !this$resultUrl.equals(other$resultUrl)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SsoLoginProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resultUrl = this.getResultUrl();
        result = result * PRIME + ($resultUrl == null ? 43 : $resultUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SsoLoginProperties(resultUrl=" + this.getResultUrl() + ")";
    }
}
