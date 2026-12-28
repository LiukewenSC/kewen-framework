package com.cu.framework.authentication.saml.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import java.util.List;

/**
 * SAML2 认证属性配置
 * <p>
 * 支持两种配置方式：
 * <ul>
 *   <li>方式一（推荐）：配置 IdP 的 metadata.xml 文件路径，自动解析 entityId、webSsoUrl 和证书</li>
 *   <li>方式二：手动配置 entityId、webSsoUrl 和证书路径</li>
 * </ul>
 *
 * @author kewen
 * @since 1.0
 */
@ConfigurationProperties("cu.security.login.saml")
public class SamlProperties {
    /**
     * SP 接收 SAMLResponse 的 ACS（登录回调）路径模板。字段值只写应用内路径，不要包含 {baseUrl}：
     * 构建 RelyingPartyRegistration 时框架会前置 {baseUrl}，再由 Spring Security 展开 {registrationId}。
     * 默认 /login/saml2/sso/{registrationId}。
     * <p>本项必须包含 {registrationId}：Saml2WebSsoAuthenticationFilter 的构造器会断言该占位符，
     * 缺少时启动失败。</p>
     * @see RelyingPartyRegistration.Builder#assertionConsumerServiceLocation(String)
     */
    private String loginProcessingUrl = "/login/saml2/sso/{registrationId}";
    /**
     * SAML 客户端注册配置列表，支持配置多个 registration
     */
    private List<RegistrationSamlProperties> registrations;
    /**
     * SP 签名密钥库配置，用于对 SAML AuthnRequest 和 LogoutRequest 签名
     */
    private SpSigningKeystore spSigningKeystore;
    /**
     * SP 单点登出请求（LogoutRequest）处理地址，注册时作为 singleLogoutServiceLocation，默认 /logout/saml2/slo
     */
    private String logoutRequestUrl = "/logout/saml2/slo";
    /**
     * SP 单点登出响应（LogoutResponse）处理地址，注册时作为 singleLogoutServiceResponseLocation，默认 /logout/saml2/slo
     */
    private String logoutResponseUrl = "/logout/saml2/slo";


    /**
     * SP 签名密钥库（JKS）配置项
     * @author kewen
     * @since 2026-02-14
     */
    public static class SpSigningKeystore {
        /**
         * keystore 文件路径，如 classpath:saml/sp-keystore.jks
         */
        private Resource keystoreResource;
        /**
         * keystore 密码
         */
        private String keystorePassword = "changeit";
        /**
         * 密钥别名
         */
        private String keyAlias = "sp-signing";
        /**
         * 密钥密码
         */
        private String keyPassword = "changeit";
        public SpSigningKeystore() {
        }

        /**
         * keystore 文件路径，如 classpath:saml/sp-keystore.jks
         */
        public Resource getKeystoreResource() {
            return this.keystoreResource;
        }

        /**
         * keystore 密码
         */
        public String getKeystorePassword() {
            return this.keystorePassword;
        }

        /**
         * 密钥别名
         */
        public String getKeyAlias() {
            return this.keyAlias;
        }

        /**
         * 密钥密码
         */
        public String getKeyPassword() {
            return this.keyPassword;
        }

        /**
         * keystore 文件路径，如 classpath:saml/sp-keystore.jks
         */
        public void setKeystoreResource(final Resource keystoreResource) {
            this.keystoreResource = keystoreResource;
        }

        /**
         * keystore 密码
         */
        public void setKeystorePassword(final String keystorePassword) {
            this.keystorePassword = keystorePassword;
        }

        /**
         * 密钥别名
         */
        public void setKeyAlias(final String keyAlias) {
            this.keyAlias = keyAlias;
        }

        /**
         * 密钥密码
         */
        public void setKeyPassword(final String keyPassword) {
            this.keyPassword = keyPassword;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SamlProperties.SpSigningKeystore)) return false;
            final SamlProperties.SpSigningKeystore other = (SamlProperties.SpSigningKeystore) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$keystoreResource = this.getKeystoreResource();
            final Object other$keystoreResource = other.getKeystoreResource();
            if (this$keystoreResource == null ? other$keystoreResource != null : !this$keystoreResource.equals(other$keystoreResource)) return false;
            final Object this$keystorePassword = this.getKeystorePassword();
            final Object other$keystorePassword = other.getKeystorePassword();
            if (this$keystorePassword == null ? other$keystorePassword != null : !this$keystorePassword.equals(other$keystorePassword)) return false;
            final Object this$keyAlias = this.getKeyAlias();
            final Object other$keyAlias = other.getKeyAlias();
            if (this$keyAlias == null ? other$keyAlias != null : !this$keyAlias.equals(other$keyAlias)) return false;
            final Object this$keyPassword = this.getKeyPassword();
            final Object other$keyPassword = other.getKeyPassword();
            if (this$keyPassword == null ? other$keyPassword != null : !this$keyPassword.equals(other$keyPassword)) return false;
            return true;
        }
        protected boolean canEqual(final Object other) {
            return other instanceof SamlProperties.SpSigningKeystore;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $keystoreResource = this.getKeystoreResource();
            result = result * PRIME + ($keystoreResource == null ? 43 : $keystoreResource.hashCode());
            final Object $keystorePassword = this.getKeystorePassword();
            result = result * PRIME + ($keystorePassword == null ? 43 : $keystorePassword.hashCode());
            final Object $keyAlias = this.getKeyAlias();
            result = result * PRIME + ($keyAlias == null ? 43 : $keyAlias.hashCode());
            final Object $keyPassword = this.getKeyPassword();
            result = result * PRIME + ($keyPassword == null ? 43 : $keyPassword.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SamlProperties.SpSigningKeystore(keystoreResource=" + this.getKeystoreResource() + ", keystorePassword=" + this.getKeystorePassword() + ", keyAlias=" + this.getKeyAlias() + ", keyPassword=" + this.getKeyPassword() + ")";
        }
    }

    /**
     * 自定义的登录入口地址，用户访问此地址将触发 SAML 认证流程
     * 暂时还没有实现，目前SpringSecurity5.3没有地方可以修改，如果确实需要的话只能重定向至对应的地址
     * 默认为 null，表示使用 Spring Security 默认的 /saml2/authenticate/{registrationId}
     * 配置后，需要创建对应的控制器来重定向到 SAML 认证地址
     * 例如配置为 /sso/login，用户访问 /sso/login 时会自动跳转到 IdP 进行认证
     */
    @Deprecated
    private String loginPageUrl;


    /**
     * 单个 SAML 客户端（registration）的配置项
     * @author kewen
     * @since 2026-02-14
     */
    public static class RegistrationSamlProperties {
        /**
         * IdP metadata.xml 文件路径，配置后将自动解析 entityId、webSsoUrl 和证书，
         * 优先级高于手动配置的 entityId、webSsoUrl、idpCertificateResource
         */
        private Resource metadataResource = new ClassPathResource("saml/idp-metadata.xml");
        /**
         * SP 注册 ID，用于标识当前 SAML 配置
         * SpringSecurity 专属配置，跟SAML协议无关
         * = "cu-saml-registration"
         */
        private String registrationId;
        /**
         * SP Entity ID，即本应用作为 Service Provider 的标识。
         * 需要与 IdP 侧配置的 SP entityId（Audience）保持一致，
         * 否则 SAML Response 中的 AudienceRestriction 校验会失败。
         * 默认使用 registrationId 的值
         */
        private String spEntityId = "cu-saml";
        /**
         * 前端展示名，用于登录页渲染单点登录按钮的文案；未配置时由 resolveDisplayName 回退为注册 ID。
         * 只用于展示，不参与任何协议字段，对应 OAuth2 侧的 client-name
         */
        private String displayName;

        /**
         * 获取注册 ID；registrationId 未配置时回退返回 spEntityId
         * @return 注册 ID
         */
        public String getRegistrationId() {
            if (registrationId == null) {
                return spEntityId;
            }
            return registrationId;
        }

        /**
         * 获取前端展示名；displayName 为空或空白时回退为 getRegistrationId()，
         * 而后者自身还会回退到 spEntityId，因此返回值恒不为 null
         * @return 展示名
         */
        public String resolveDisplayName() {
            if (displayName == null || displayName.trim().isEmpty()) {
                return getRegistrationId();
            }
            return displayName;
        }
        public RegistrationSamlProperties() {
        }

        /**
         * IdP metadata.xml 文件路径，配置后将自动解析 entityId、webSsoUrl 和证书，
         * 优先级高于手动配置的 entityId、webSsoUrl、idpCertificateResource
         */
        public Resource getMetadataResource() {
            return this.metadataResource;
        }

        /**
         * SP Entity ID，即本应用作为 Service Provider 的标识。
         * 需要与 IdP 侧配置的 SP entityId（Audience）保持一致，
         * 否则 SAML Response 中的 AudienceRestriction 校验会失败。
         * 默认使用 registrationId 的值
         */
        public String getSpEntityId() {
            return this.spEntityId;
        }

        /**
         * 前端展示名，用于登录页渲染单点登录按钮的文案；未配置时由 resolveDisplayName 回退为注册 ID。
         * 只用于展示，不参与任何协议字段，对应 OAuth2 侧的 client-name
         */
        public String getDisplayName() {
            return this.displayName;
        }

        /**
         * IdP metadata.xml 文件路径，配置后将自动解析 entityId、webSsoUrl 和证书，
         * 优先级高于手动配置的 entityId、webSsoUrl、idpCertificateResource
         */
        public void setMetadataResource(final Resource metadataResource) {
            this.metadataResource = metadataResource;
        }

        /**
         * SP 注册 ID，用于标识当前 SAML 配置
         * SpringSecurity 专属配置，跟SAML协议无关
         * = "cu-saml-registration"
         */
        public void setRegistrationId(final String registrationId) {
            this.registrationId = registrationId;
        }

        /**
         * SP Entity ID，即本应用作为 Service Provider 的标识。
         * 需要与 IdP 侧配置的 SP entityId（Audience）保持一致，
         * 否则 SAML Response 中的 AudienceRestriction 校验会失败。
         * 默认使用 registrationId 的值
         */
        public void setSpEntityId(final String spEntityId) {
            this.spEntityId = spEntityId;
        }

        /**
         * 前端展示名，用于登录页渲染单点登录按钮的文案；未配置时由 resolveDisplayName 回退为注册 ID。
         * 只用于展示，不参与任何协议字段，对应 OAuth2 侧的 client-name
         */
        public void setDisplayName(final String displayName) {
            this.displayName = displayName;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SamlProperties.RegistrationSamlProperties)) return false;
            final SamlProperties.RegistrationSamlProperties other = (SamlProperties.RegistrationSamlProperties) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$metadataResource = this.getMetadataResource();
            final Object other$metadataResource = other.getMetadataResource();
            if (this$metadataResource == null ? other$metadataResource != null : !this$metadataResource.equals(other$metadataResource)) return false;
            final Object this$registrationId = this.getRegistrationId();
            final Object other$registrationId = other.getRegistrationId();
            if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
            final Object this$spEntityId = this.getSpEntityId();
            final Object other$spEntityId = other.getSpEntityId();
            if (this$spEntityId == null ? other$spEntityId != null : !this$spEntityId.equals(other$spEntityId)) return false;
            final Object this$displayName = this.getDisplayName();
            final Object other$displayName = other.getDisplayName();
            if (this$displayName == null ? other$displayName != null : !this$displayName.equals(other$displayName)) return false;
            return true;
        }
        protected boolean canEqual(final Object other) {
            return other instanceof SamlProperties.RegistrationSamlProperties;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $metadataResource = this.getMetadataResource();
            result = result * PRIME + ($metadataResource == null ? 43 : $metadataResource.hashCode());
            final Object $registrationId = this.getRegistrationId();
            result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
            final Object $spEntityId = this.getSpEntityId();
            result = result * PRIME + ($spEntityId == null ? 43 : $spEntityId.hashCode());
            final Object $displayName = this.getDisplayName();
            result = result * PRIME + ($displayName == null ? 43 : $displayName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SamlProperties.RegistrationSamlProperties(metadataResource=" + this.getMetadataResource() + ", registrationId=" + this.getRegistrationId() + ", spEntityId=" + this.getSpEntityId() + ", displayName=" + this.getDisplayName() + ")";
        }
    }
    public SamlProperties() {
    }

    /**
     * SP 接收 SAMLResponse 的 ACS（登录回调）路径模板。字段值只写应用内路径，不要包含 {baseUrl}：
     * 构建 RelyingPartyRegistration 时框架会前置 {baseUrl}，再由 Spring Security 展开 {registrationId}。
     * 默认 /login/saml2/sso/{registrationId}。
     * <p>本项必须包含 {registrationId}：Saml2WebSsoAuthenticationFilter 的构造器会断言该占位符，
     * 缺少时启动失败。</p>
     * @see RelyingPartyRegistration.Builder#assertionConsumerServiceLocation(String)
     */
    public String getLoginProcessingUrl() {
        return this.loginProcessingUrl;
    }

    /**
     * SAML 客户端注册配置列表，支持配置多个 registration
     */
    public List<RegistrationSamlProperties> getRegistrations() {
        return this.registrations;
    }

    /**
     * SP 签名密钥库配置，用于对 SAML AuthnRequest 和 LogoutRequest 签名
     */
    public SpSigningKeystore getSpSigningKeystore() {
        return this.spSigningKeystore;
    }

    /**
     * SP 单点登出请求（LogoutRequest）处理地址，注册时作为 singleLogoutServiceLocation，默认 /logout/saml2/slo
     */
    public String getLogoutRequestUrl() {
        return this.logoutRequestUrl;
    }

    /**
     * SP 单点登出响应（LogoutResponse）处理地址，注册时作为 singleLogoutServiceResponseLocation，默认 /logout/saml2/slo
     */
    public String getLogoutResponseUrl() {
        return this.logoutResponseUrl;
    }

    /**
     * 自定义的登录入口地址，用户访问此地址将触发 SAML 认证流程
     * 暂时还没有实现，目前SpringSecurity5.3没有地方可以修改，如果确实需要的话只能重定向至对应的地址
     * 默认为 null，表示使用 Spring Security 默认的 /saml2/authenticate/{registrationId}
     * 配置后，需要创建对应的控制器来重定向到 SAML 认证地址
     * 例如配置为 /sso/login，用户访问 /sso/login 时会自动跳转到 IdP 进行认证
     */
    @java.lang.Deprecated
    public String getLoginPageUrl() {
        return this.loginPageUrl;
    }

    /**
     * SP 接收 SAMLResponse 的 ACS（登录回调）路径模板。字段值只写应用内路径，不要包含 {baseUrl}：
     * 构建 RelyingPartyRegistration 时框架会前置 {baseUrl}，再由 Spring Security 展开 {registrationId}。
     * 默认 /login/saml2/sso/{registrationId}。
     * <p>本项必须包含 {registrationId}：Saml2WebSsoAuthenticationFilter 的构造器会断言该占位符，
     * 缺少时启动失败。</p>
     * @see RelyingPartyRegistration.Builder#assertionConsumerServiceLocation(String)
     */
    public void setLoginProcessingUrl(final String loginProcessingUrl) {
        this.loginProcessingUrl = loginProcessingUrl;
    }

    /**
     * SAML 客户端注册配置列表，支持配置多个 registration
     */
    public void setRegistrations(final List<RegistrationSamlProperties> registrations) {
        this.registrations = registrations;
    }

    /**
     * SP 签名密钥库配置，用于对 SAML AuthnRequest 和 LogoutRequest 签名
     */
    public void setSpSigningKeystore(final SpSigningKeystore spSigningKeystore) {
        this.spSigningKeystore = spSigningKeystore;
    }

    /**
     * SP 单点登出请求（LogoutRequest）处理地址，注册时作为 singleLogoutServiceLocation，默认 /logout/saml2/slo
     */
    public void setLogoutRequestUrl(final String logoutRequestUrl) {
        this.logoutRequestUrl = logoutRequestUrl;
    }

    /**
     * SP 单点登出响应（LogoutResponse）处理地址，注册时作为 singleLogoutServiceResponseLocation，默认 /logout/saml2/slo
     */
    public void setLogoutResponseUrl(final String logoutResponseUrl) {
        this.logoutResponseUrl = logoutResponseUrl;
    }

    /**
     * 自定义的登录入口地址，用户访问此地址将触发 SAML 认证流程
     * 暂时还没有实现，目前SpringSecurity5.3没有地方可以修改，如果确实需要的话只能重定向至对应的地址
     * 默认为 null，表示使用 Spring Security 默认的 /saml2/authenticate/{registrationId}
     * 配置后，需要创建对应的控制器来重定向到 SAML 认证地址
     * 例如配置为 /sso/login，用户访问 /sso/login 时会自动跳转到 IdP 进行认证
     */
    @java.lang.Deprecated
    public void setLoginPageUrl(final String loginPageUrl) {
        this.loginPageUrl = loginPageUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SamlProperties)) return false;
        final SamlProperties other = (SamlProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$loginProcessingUrl = this.getLoginProcessingUrl();
        final Object other$loginProcessingUrl = other.getLoginProcessingUrl();
        if (this$loginProcessingUrl == null ? other$loginProcessingUrl != null : !this$loginProcessingUrl.equals(other$loginProcessingUrl)) return false;
        final Object this$registrations = this.getRegistrations();
        final Object other$registrations = other.getRegistrations();
        if (this$registrations == null ? other$registrations != null : !this$registrations.equals(other$registrations)) return false;
        final Object this$spSigningKeystore = this.getSpSigningKeystore();
        final Object other$spSigningKeystore = other.getSpSigningKeystore();
        if (this$spSigningKeystore == null ? other$spSigningKeystore != null : !this$spSigningKeystore.equals(other$spSigningKeystore)) return false;
        final Object this$logoutRequestUrl = this.getLogoutRequestUrl();
        final Object other$logoutRequestUrl = other.getLogoutRequestUrl();
        if (this$logoutRequestUrl == null ? other$logoutRequestUrl != null : !this$logoutRequestUrl.equals(other$logoutRequestUrl)) return false;
        final Object this$logoutResponseUrl = this.getLogoutResponseUrl();
        final Object other$logoutResponseUrl = other.getLogoutResponseUrl();
        if (this$logoutResponseUrl == null ? other$logoutResponseUrl != null : !this$logoutResponseUrl.equals(other$logoutResponseUrl)) return false;
        final Object this$loginPageUrl = this.getLoginPageUrl();
        final Object other$loginPageUrl = other.getLoginPageUrl();
        if (this$loginPageUrl == null ? other$loginPageUrl != null : !this$loginPageUrl.equals(other$loginPageUrl)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SamlProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $loginProcessingUrl = this.getLoginProcessingUrl();
        result = result * PRIME + ($loginProcessingUrl == null ? 43 : $loginProcessingUrl.hashCode());
        final Object $registrations = this.getRegistrations();
        result = result * PRIME + ($registrations == null ? 43 : $registrations.hashCode());
        final Object $spSigningKeystore = this.getSpSigningKeystore();
        result = result * PRIME + ($spSigningKeystore == null ? 43 : $spSigningKeystore.hashCode());
        final Object $logoutRequestUrl = this.getLogoutRequestUrl();
        result = result * PRIME + ($logoutRequestUrl == null ? 43 : $logoutRequestUrl.hashCode());
        final Object $logoutResponseUrl = this.getLogoutResponseUrl();
        result = result * PRIME + ($logoutResponseUrl == null ? 43 : $logoutResponseUrl.hashCode());
        final Object $loginPageUrl = this.getLoginPageUrl();
        result = result * PRIME + ($loginPageUrl == null ? 43 : $loginPageUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SamlProperties(loginProcessingUrl=" + this.getLoginProcessingUrl() + ", registrations=" + this.getRegistrations() + ", spSigningKeystore=" + this.getSpSigningKeystore() + ", logoutRequestUrl=" + this.getLogoutRequestUrl() + ", logoutResponseUrl=" + this.getLogoutResponseUrl() + ", loginPageUrl=" + this.getLoginPageUrl() + ")";
    }
}
