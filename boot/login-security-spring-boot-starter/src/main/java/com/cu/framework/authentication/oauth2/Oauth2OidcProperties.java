package com.cu.framework.authentication.oauth2;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter;
import org.springframework.security.oauth2.core.AuthenticationMethod;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import java.util.List;
import java.util.Set;

/**
 * OAuth2 / OIDC 统一配置属性
 * <p>
 * 支持 OAuth2 和 OIDC 两种协议的客户端注册配置。
 * <ul>
 *   <li><b>OAuth2 模式</b>：手动指定 authorizationUri / tokenUri / userInfoUri 等端点</li>
 *   <li><b>OIDC 模式</b>：通过 oidcDiscoveryUri 自动发现所有端点（推荐）</li>
 * </ul>
 *
 * @author kewen
 * @since 1.0
 */
@ConfigurationProperties("cu.security.login.oauth2")
public class Oauth2OidcProperties {
    /**
     * 本地 OAuth2/OIDC 登录授权端点的基础 URI
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>用于发起认证请求的端点路径，用户访问此路径后会重定向到 IDP 进行登录。</p>
     * <p>默认值：{@code /oauth2/authorization}，与 Spring Security 官方
     * {@code OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI} 保持一致。</p>
     * <p>访问示例：{@code /oauth2/authorization/{registrationId}}</p>
     * <p>注意：本项只写基址，<b>不要包含 {@code {registrationId}}</b>；默认解析器会自动拼上
     * {@code /{registrationId}}，重复填写会变成两级 registrationId 而匹配不到入口。</p>
     */
    private String ssoAuthorizationUri = "/oauth2/authorization";
    /**
     * OAuth2/OIDC 登录回调处理端点
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>IDP 认证完成后重定向回本应用的端点，由 {@code OAuth2LoginAuthenticationFilter} 处理。</p>
     * <p>默认值：{@code /login/oauth2/code/{registrationId}}</p>
     */
    private String loginProcessingUrl = OAuth2LoginAuthenticationFilter.DEFAULT_FILTER_PROCESSES_URI;
    /**
     * OAuth2/OIDC 客户端注册配置列表
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>支持配置多个 IDP 提供商，每个客户端需指定 registrationId 作为唯一标识。</p>
     */
    private List<Oauth2OidcRegistrationClientProperties> clients;


    /**
     * 单个 OAuth2/OIDC 客户端的注册配置，对应 cu.security.login.oauth2.clients 列表元素
     * @author kewen
     * @since 2026-05-10
     */
    public static class Oauth2OidcRegistrationClientProperties {
        /**
         * 协议类型，表明是Oauth2还是Oidc，默认为Oauth2
         */
        private OauthProtocolType protocolType = OauthProtocolType.OAUTH2;
        /**
         * 客户端注册 ID（唯一标识）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>每个 IDP 提供商的唯一标识，用于区分不同的身份源。
         * 在认证 URL 中会使用此 ID，例如：{@code /oauth2/authorization/{registrationId}}。</p>
         * <p><b>必填</b></p>
         */
        private String registrationId;
        /**
         * 客户端 ID
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端标识。
         * <b>必填</b></p>
         */
        private String clientId;
        /**
         * 客户端密钥
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端密钥，用于在令牌端点进行身份验证。
         * <b>必填</b></p>
         */
        private String clientSecret;
        /**
         * 客户端认证方式
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>客户端向令牌端点发起请求时的认证方式，可选值：</p>
         * <ul>
         *   <li>{@code client_secret_basic}（默认）- HTTP Basic 认证（推荐）</li>
         *   <li>{@code post} - 表单提交 client_id + client_secret</li>
         *   <li>{@code none} - 无需认证（仅适用于 public client）</li>
         * </ul>
         */
        private ClientAuthenticationMethod clientAuthenticationMethod = ClientAuthenticationMethod.CLIENT_SECRET_BASIC;
        /**
         * 授权类型
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>实现固定使用授权码模式（{@code authorization_code}）。
         * <p><b>当前未读取：</b>本字段不会改变授权类型，配置后不生效。</p>
         */
        private AuthorizationGrantType authorizationGrantType;
        /**
         * 回调地址模板
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>IDP 认证成功后重定向的地址模板。
         * 默认值：{@code {baseUrl}/login/oauth2/code/{registrationId}}</p>
         * <p>变量说明：</p>
         * <ul>
         *   <li>{@code {baseUrl}} - 当前应用的根 URL（自动适配）</li>
         *   <li>{@code {registrationId}} - 当前客户端的 registrationId</li>
         * </ul>
         * <p>两个占位符由 Spring Security 在发起授权时展开；IDP 侧登记的回调地址必须是展开后的完整 URL。</p>
         */
        private String redirectUriTemplate = "{baseUrl}/login/oauth2/code/{registrationId}";
        /**
         * 请求的权限范围（Scopes）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>向 IDP 申请的权限范围列表。</p>
         * <ul>
         *   <li><b>OAuth2 场景</b>：如 {@code read}、{@code write}、{@code profile}、{@code email} 等</li>
         *   <li><b>OIDC 场景</b>：<b>必须包含 {@code openid}</b>，系统会自动添加该 scope（即使未配置）</li>
         * </ul>
         */
        private Set<String> scopes;
        /**
         * OIDC/OAuth2 自动发现端点（Issuer URI）
         * <p>配置后，系统会自动从
         * {@code {discoveryUri}/.well-known/openid-configuration} 或
         * {@code {discoveryUri}/.well-known/oauth-authorization-server} 发现所有端点元数据。</p>
         * <p><b>使用规则：</b></p>
         * <ul>
         *   <li>配置此项后，可省略 {@code authorizationUri}、{@code tokenUri}、{@code userInfoUri} 等手动配置</li>
         *   <li>未配置时，使用手动指定的端点（传统 OAuth2 模式）</li>
         *   <li>手动配置会覆盖自动发现的配置</li>
         * </ul>
         * <p>示例：{@code https://your-idp.example.com}</p>
         */
        private String issuerUri;
        /**
         * 授权端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于用户认证的授权端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/authorize}</p>
         */
        private String authorizationUri;
        /**
         * 令牌端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于交换 access_token 的令牌端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/token}</p>
         */
        private String tokenUri;
        /**
         * 用户信息端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于获取已认证用户详细信息的端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/userinfo}</p>
         */
        private String userInfoUri;
        /**
         * 用户信息端点认证方式
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>访问用户信息端点时的认证方式：</p>
         * <ul>
         *   <li>{@code header}（默认）- 在请求头中携带 access_token（Bearer Token）</li>
         *   <li>{@code form} - 通过表单参数提交 access_token</li>
         *   <li>{@code query} - 通过查询参数提交 access_token</li>
         * </ul>
         * <p><b>当前未读取：</b>userinfo 请求的认证方式不由本字段控制，配置后不生效。</p>
         */
        private AuthenticationMethod userInfoAuthenticationMethod = AuthenticationMethod.HEADER;
        /**
         * 用户名属性名称
         * <p><b>协议归属：</b> OAuth2 与 OIDC 通用
         * <p>用户信息响应中指向本系统用户名的属性名。身份源只负责证明"这个人是谁"，
         * 登录成功后系统用该属性的值作为用户名向 {@code SecurityUserDetailsService} 取本地账号与权限；
         * <b>值对不上本地账号时本次登录直接失败</b>（错误码 {@code sso_local_user_not_found}）。
         * <ul>
         *   <li><b>OAuth2 场景</b>：按 IDP 返回的用户信息字段指定，如 {@code login}（GitHub）、{@code username}、{@code email}</li>
         *   <li><b>OIDC 场景</b>：常用 {@code preferred_username}；不配置时回退 OIDC 标准主体标识 {@code sub}，
         *       而 {@code sub} 通常是身份源侧的数字 ID 或配对码，等于本系统用户名的情况很少</li>
         * </ul>
         * <p>想按身份源的其他字段（如邮箱）匹配本地账号，应由业务实现的
         * {@code SecurityUserDetailsService} 承担，本项只决定传给它的那个值。
         */
        private String userNameAttributeName;
        /**
         * JWK Set 端点 URL
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用（OIDC 模式下自动发现）</p>
         * <p>用于获取 JSON Web Key Set 的端点，主要用于验证 ID Token（JWT）的签名。</p>
         * <ul>
         *   <li><b>OIDC 模式</b>：由 {@code oidcDiscoveryUri} 自动发现，无需手动配置</li>
         *   <li><b>OAuth2 手动模式</b>：可选配置，用于支持 JWT 格式的 access_token 验证</li>
         * </ul>
         * <p>示例：{@code https://idp.example.com/.well-known/jwks.json}</p>
         */
        private String jwkSetUri;
        /**
         * 客户端显示名称
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>用于日志输出和调试的可读名称，非必填。</p>
         */
        private String clientName;
        /**
         * 是否忽略 SSL 证书校验
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>设置为 {@code true} 时会跳过对 IDP 的 SSL 证书与主机名校验（<b>仅用于测试/开发环境</b>）。</p>
         * <p><b>⚠️ 生产环境务必保持默认值 {@code false}</b>，即执行证书校验。</p>
         * <p><b>作用范围：</b>只影响 userinfo 端点。OIDC Discovery 与 JWK Set 拉取走 Spring 自带的
         * HTTP 客户端，始终执行标准证书校验，配 {@code true} 也不会放宽——若失败发生在 Discovery 阶段，
         * 应把 IDP 证书导入 JVM 信任库。</p>
         */
        private boolean ignoreSsl = false;
        public Oauth2OidcRegistrationClientProperties() {
        }

        /**
         * 协议类型，表明是Oauth2还是Oidc，默认为Oauth2
         */
        public OauthProtocolType getProtocolType() {
            return this.protocolType;
        }

        /**
         * 客户端注册 ID（唯一标识）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>每个 IDP 提供商的唯一标识，用于区分不同的身份源。
         * 在认证 URL 中会使用此 ID，例如：{@code /oauth2/authorization/{registrationId}}。</p>
         * <p><b>必填</b></p>
         */
        public String getRegistrationId() {
            return this.registrationId;
        }

        /**
         * 客户端 ID
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端标识。
         * <b>必填</b></p>
         */
        public String getClientId() {
            return this.clientId;
        }

        /**
         * 客户端密钥
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端密钥，用于在令牌端点进行身份验证。
         * <b>必填</b></p>
         */
        public String getClientSecret() {
            return this.clientSecret;
        }

        /**
         * 客户端认证方式
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>客户端向令牌端点发起请求时的认证方式，可选值：</p>
         * <ul>
         *   <li>{@code client_secret_basic}（默认）- HTTP Basic 认证（推荐）</li>
         *   <li>{@code post} - 表单提交 client_id + client_secret</li>
         *   <li>{@code none} - 无需认证（仅适用于 public client）</li>
         * </ul>
         */
        public ClientAuthenticationMethod getClientAuthenticationMethod() {
            return this.clientAuthenticationMethod;
        }

        /**
         * 授权类型
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>实现固定使用授权码模式（{@code authorization_code}）。
         * <p><b>当前未读取：</b>本字段不会改变授权类型，配置后不生效。</p>
         */
        public AuthorizationGrantType getAuthorizationGrantType() {
            return this.authorizationGrantType;
        }

        /**
         * 回调地址模板
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>IDP 认证成功后重定向的地址模板。
         * 默认值：{@code {baseUrl}/login/oauth2/code/{registrationId}}</p>
         * <p>变量说明：</p>
         * <ul>
         *   <li>{@code {baseUrl}} - 当前应用的根 URL（自动适配）</li>
         *   <li>{@code {registrationId}} - 当前客户端的 registrationId</li>
         * </ul>
         * <p>两个占位符由 Spring Security 在发起授权时展开；IDP 侧登记的回调地址必须是展开后的完整 URL。</p>
         */
        public String getRedirectUriTemplate() {
            return this.redirectUriTemplate;
        }

        /**
         * 请求的权限范围（Scopes）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>向 IDP 申请的权限范围列表。</p>
         * <ul>
         *   <li><b>OAuth2 场景</b>：如 {@code read}、{@code write}、{@code profile}、{@code email} 等</li>
         *   <li><b>OIDC 场景</b>：<b>必须包含 {@code openid}</b>，系统会自动添加该 scope（即使未配置）</li>
         * </ul>
         */
        public Set<String> getScopes() {
            return this.scopes;
        }

        /**
         * OIDC/OAuth2 自动发现端点（Issuer URI）
         * <p>配置后，系统会自动从
         * {@code {discoveryUri}/.well-known/openid-configuration} 或
         * {@code {discoveryUri}/.well-known/oauth-authorization-server} 发现所有端点元数据。</p>
         * <p><b>使用规则：</b></p>
         * <ul>
         *   <li>配置此项后，可省略 {@code authorizationUri}、{@code tokenUri}、{@code userInfoUri} 等手动配置</li>
         *   <li>未配置时，使用手动指定的端点（传统 OAuth2 模式）</li>
         *   <li>手动配置会覆盖自动发现的配置</li>
         * </ul>
         * <p>示例：{@code https://your-idp.example.com}</p>
         */
        public String getIssuerUri() {
            return this.issuerUri;
        }

        /**
         * 授权端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于用户认证的授权端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/authorize}</p>
         */
        public String getAuthorizationUri() {
            return this.authorizationUri;
        }

        /**
         * 令牌端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于交换 access_token 的令牌端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/token}</p>
         */
        public String getTokenUri() {
            return this.tokenUri;
        }

        /**
         * 用户信息端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于获取已认证用户详细信息的端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/userinfo}</p>
         */
        public String getUserInfoUri() {
            return this.userInfoUri;
        }

        /**
         * 用户信息端点认证方式
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>访问用户信息端点时的认证方式：</p>
         * <ul>
         *   <li>{@code header}（默认）- 在请求头中携带 access_token（Bearer Token）</li>
         *   <li>{@code form} - 通过表单参数提交 access_token</li>
         *   <li>{@code query} - 通过查询参数提交 access_token</li>
         * </ul>
         * <p><b>当前未读取：</b>userinfo 请求的认证方式不由本字段控制，配置后不生效。</p>
         */
        public AuthenticationMethod getUserInfoAuthenticationMethod() {
            return this.userInfoAuthenticationMethod;
        }

        /**
         * 用户名属性名称
         * <p><b>协议归属：</b> OAuth2 与 OIDC 通用
         * <p>用户信息响应中指向本系统用户名的属性名。身份源只负责证明"这个人是谁"，
         * 登录成功后系统用该属性的值作为用户名向 {@code SecurityUserDetailsService} 取本地账号与权限；
         * <b>值对不上本地账号时本次登录直接失败</b>（错误码 {@code sso_local_user_not_found}）。
         * <ul>
         *   <li><b>OAuth2 场景</b>：按 IDP 返回的用户信息字段指定，如 {@code login}（GitHub）、{@code username}、{@code email}</li>
         *   <li><b>OIDC 场景</b>：常用 {@code preferred_username}；不配置时回退 OIDC 标准主体标识 {@code sub}，
         *       而 {@code sub} 通常是身份源侧的数字 ID 或配对码，等于本系统用户名的情况很少</li>
         * </ul>
         * <p>想按身份源的其他字段（如邮箱）匹配本地账号，应由业务实现的
         * {@code SecurityUserDetailsService} 承担，本项只决定传给它的那个值。
         */
        public String getUserNameAttributeName() {
            return this.userNameAttributeName;
        }

        /**
         * JWK Set 端点 URL
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用（OIDC 模式下自动发现）</p>
         * <p>用于获取 JSON Web Key Set 的端点，主要用于验证 ID Token（JWT）的签名。</p>
         * <ul>
         *   <li><b>OIDC 模式</b>：由 {@code oidcDiscoveryUri} 自动发现，无需手动配置</li>
         *   <li><b>OAuth2 手动模式</b>：可选配置，用于支持 JWT 格式的 access_token 验证</li>
         * </ul>
         * <p>示例：{@code https://idp.example.com/.well-known/jwks.json}</p>
         */
        public String getJwkSetUri() {
            return this.jwkSetUri;
        }

        /**
         * 客户端显示名称
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>用于日志输出和调试的可读名称，非必填。</p>
         */
        public String getClientName() {
            return this.clientName;
        }

        /**
         * 是否忽略 SSL 证书校验
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>设置为 {@code true} 时会跳过对 IDP 的 SSL 证书与主机名校验（<b>仅用于测试/开发环境</b>）。</p>
         * <p><b>⚠️ 生产环境务必保持默认值 {@code false}</b>，即执行证书校验。</p>
         * <p><b>作用范围：</b>只影响 userinfo 端点。OIDC Discovery 与 JWK Set 拉取走 Spring 自带的
         * HTTP 客户端，始终执行标准证书校验，配 {@code true} 也不会放宽——若失败发生在 Discovery 阶段，
         * 应把 IDP 证书导入 JVM 信任库。</p>
         */
        public boolean isIgnoreSsl() {
            return this.ignoreSsl;
        }

        /**
         * 协议类型，表明是Oauth2还是Oidc，默认为Oauth2
         */
        public void setProtocolType(final OauthProtocolType protocolType) {
            this.protocolType = protocolType;
        }

        /**
         * 客户端注册 ID（唯一标识）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>每个 IDP 提供商的唯一标识，用于区分不同的身份源。
         * 在认证 URL 中会使用此 ID，例如：{@code /oauth2/authorization/{registrationId}}。</p>
         * <p><b>必填</b></p>
         */
        public void setRegistrationId(final String registrationId) {
            this.registrationId = registrationId;
        }

        /**
         * 客户端 ID
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端标识。
         * <b>必填</b></p>
         */
        public void setClientId(final String clientId) {
            this.clientId = clientId;
        }

        /**
         * 客户端密钥
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>由 IDP 分配的客户端密钥，用于在令牌端点进行身份验证。
         * <b>必填</b></p>
         */
        public void setClientSecret(final String clientSecret) {
            this.clientSecret = clientSecret;
        }

        /**
         * 客户端认证方式
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>客户端向令牌端点发起请求时的认证方式，可选值：</p>
         * <ul>
         *   <li>{@code client_secret_basic}（默认）- HTTP Basic 认证（推荐）</li>
         *   <li>{@code post} - 表单提交 client_id + client_secret</li>
         *   <li>{@code none} - 无需认证（仅适用于 public client）</li>
         * </ul>
         */
        public void setClientAuthenticationMethod(final ClientAuthenticationMethod clientAuthenticationMethod) {
            this.clientAuthenticationMethod = clientAuthenticationMethod;
        }

        /**
         * 授权类型
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>实现固定使用授权码模式（{@code authorization_code}）。
         * <p><b>当前未读取：</b>本字段不会改变授权类型，配置后不生效。</p>
         */
        public void setAuthorizationGrantType(final AuthorizationGrantType authorizationGrantType) {
            this.authorizationGrantType = authorizationGrantType;
        }

        /**
         * 回调地址模板
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>IDP 认证成功后重定向的地址模板。
         * 默认值：{@code {baseUrl}/login/oauth2/code/{registrationId}}</p>
         * <p>变量说明：</p>
         * <ul>
         *   <li>{@code {baseUrl}} - 当前应用的根 URL（自动适配）</li>
         *   <li>{@code {registrationId}} - 当前客户端的 registrationId</li>
         * </ul>
         * <p>两个占位符由 Spring Security 在发起授权时展开；IDP 侧登记的回调地址必须是展开后的完整 URL。</p>
         */
        public void setRedirectUriTemplate(final String redirectUriTemplate) {
            this.redirectUriTemplate = redirectUriTemplate;
        }

        /**
         * 请求的权限范围（Scopes）
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>向 IDP 申请的权限范围列表。</p>
         * <ul>
         *   <li><b>OAuth2 场景</b>：如 {@code read}、{@code write}、{@code profile}、{@code email} 等</li>
         *   <li><b>OIDC 场景</b>：<b>必须包含 {@code openid}</b>，系统会自动添加该 scope（即使未配置）</li>
         * </ul>
         */
        public void setScopes(final Set<String> scopes) {
            this.scopes = scopes;
        }

        /**
         * OIDC/OAuth2 自动发现端点（Issuer URI）
         * <p>配置后，系统会自动从
         * {@code {discoveryUri}/.well-known/openid-configuration} 或
         * {@code {discoveryUri}/.well-known/oauth-authorization-server} 发现所有端点元数据。</p>
         * <p><b>使用规则：</b></p>
         * <ul>
         *   <li>配置此项后，可省略 {@code authorizationUri}、{@code tokenUri}、{@code userInfoUri} 等手动配置</li>
         *   <li>未配置时，使用手动指定的端点（传统 OAuth2 模式）</li>
         *   <li>手动配置会覆盖自动发现的配置</li>
         * </ul>
         * <p>示例：{@code https://your-idp.example.com}</p>
         */
        public void setIssuerUri(final String issuerUri) {
            this.issuerUri = issuerUri;
        }

        /**
         * 授权端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于用户认证的授权端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/authorize}</p>
         */
        public void setAuthorizationUri(final String authorizationUri) {
            this.authorizationUri = authorizationUri;
        }

        /**
         * 令牌端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于交换 access_token 的令牌端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/oauth2/token}</p>
         */
        public void setTokenUri(final String tokenUri) {
            this.tokenUri = tokenUri;
        }

        /**
         * 用户信息端点 URL
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>IDP 用于获取已认证用户详细信息的端点。
         * 当 <b>未配置</b> {@code oidcDiscoveryUri} 时，此项为 <b>必填</b>。</p>
         * <p>示例：{@code https://idp.example.com/userinfo}</p>
         */
        public void setUserInfoUri(final String userInfoUri) {
            this.userInfoUri = userInfoUri;
        }

        /**
         * 用户信息端点认证方式
         * <p><b>协议归属：</b> <b>OAuth2 手动配置专用</b>（OIDC 模式下由自动发现获取）</p>
         * <p>访问用户信息端点时的认证方式：</p>
         * <ul>
         *   <li>{@code header}（默认）- 在请求头中携带 access_token（Bearer Token）</li>
         *   <li>{@code form} - 通过表单参数提交 access_token</li>
         *   <li>{@code query} - 通过查询参数提交 access_token</li>
         * </ul>
         * <p><b>当前未读取：</b>userinfo 请求的认证方式不由本字段控制，配置后不生效。</p>
         */
        public void setUserInfoAuthenticationMethod(final AuthenticationMethod userInfoAuthenticationMethod) {
            this.userInfoAuthenticationMethod = userInfoAuthenticationMethod;
        }

        /**
         * 用户名属性名称
         * <p><b>协议归属：</b> OAuth2 与 OIDC 通用
         * <p>用户信息响应中指向本系统用户名的属性名。身份源只负责证明"这个人是谁"，
         * 登录成功后系统用该属性的值作为用户名向 {@code SecurityUserDetailsService} 取本地账号与权限；
         * <b>值对不上本地账号时本次登录直接失败</b>（错误码 {@code sso_local_user_not_found}）。
         * <ul>
         *   <li><b>OAuth2 场景</b>：按 IDP 返回的用户信息字段指定，如 {@code login}（GitHub）、{@code username}、{@code email}</li>
         *   <li><b>OIDC 场景</b>：常用 {@code preferred_username}；不配置时回退 OIDC 标准主体标识 {@code sub}，
         *       而 {@code sub} 通常是身份源侧的数字 ID 或配对码，等于本系统用户名的情况很少</li>
         * </ul>
         * <p>想按身份源的其他字段（如邮箱）匹配本地账号，应由业务实现的
         * {@code SecurityUserDetailsService} 承担，本项只决定传给它的那个值。
         */
        public void setUserNameAttributeName(final String userNameAttributeName) {
            this.userNameAttributeName = userNameAttributeName;
        }

        /**
         * JWK Set 端点 URL
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用（OIDC 模式下自动发现）</p>
         * <p>用于获取 JSON Web Key Set 的端点，主要用于验证 ID Token（JWT）的签名。</p>
         * <ul>
         *   <li><b>OIDC 模式</b>：由 {@code oidcDiscoveryUri} 自动发现，无需手动配置</li>
         *   <li><b>OAuth2 手动模式</b>：可选配置，用于支持 JWT 格式的 access_token 验证</li>
         * </ul>
         * <p>示例：{@code https://idp.example.com/.well-known/jwks.json}</p>
         */
        public void setJwkSetUri(final String jwkSetUri) {
            this.jwkSetUri = jwkSetUri;
        }

        /**
         * 客户端显示名称
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>用于日志输出和调试的可读名称，非必填。</p>
         */
        public void setClientName(final String clientName) {
            this.clientName = clientName;
        }

        /**
         * 是否忽略 SSL 证书校验
         * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
         * <p>设置为 {@code true} 时会跳过对 IDP 的 SSL 证书与主机名校验（<b>仅用于测试/开发环境</b>）。</p>
         * <p><b>⚠️ 生产环境务必保持默认值 {@code false}</b>，即执行证书校验。</p>
         * <p><b>作用范围：</b>只影响 userinfo 端点。OIDC Discovery 与 JWK Set 拉取走 Spring 自带的
         * HTTP 客户端，始终执行标准证书校验，配 {@code true} 也不会放宽——若失败发生在 Discovery 阶段，
         * 应把 IDP 证书导入 JVM 信任库。</p>
         */
        public void setIgnoreSsl(final boolean ignoreSsl) {
            this.ignoreSsl = ignoreSsl;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof Oauth2OidcProperties.Oauth2OidcRegistrationClientProperties)) return false;
            final Oauth2OidcProperties.Oauth2OidcRegistrationClientProperties other = (Oauth2OidcProperties.Oauth2OidcRegistrationClientProperties) o;
            if (!other.canEqual((Object) this)) return false;
            if (this.isIgnoreSsl() != other.isIgnoreSsl()) return false;
            final Object this$protocolType = this.getProtocolType();
            final Object other$protocolType = other.getProtocolType();
            if (this$protocolType == null ? other$protocolType != null : !this$protocolType.equals(other$protocolType)) return false;
            final Object this$registrationId = this.getRegistrationId();
            final Object other$registrationId = other.getRegistrationId();
            if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
            final Object this$clientId = this.getClientId();
            final Object other$clientId = other.getClientId();
            if (this$clientId == null ? other$clientId != null : !this$clientId.equals(other$clientId)) return false;
            final Object this$clientSecret = this.getClientSecret();
            final Object other$clientSecret = other.getClientSecret();
            if (this$clientSecret == null ? other$clientSecret != null : !this$clientSecret.equals(other$clientSecret)) return false;
            final Object this$clientAuthenticationMethod = this.getClientAuthenticationMethod();
            final Object other$clientAuthenticationMethod = other.getClientAuthenticationMethod();
            if (this$clientAuthenticationMethod == null ? other$clientAuthenticationMethod != null : !this$clientAuthenticationMethod.equals(other$clientAuthenticationMethod)) return false;
            final Object this$authorizationGrantType = this.getAuthorizationGrantType();
            final Object other$authorizationGrantType = other.getAuthorizationGrantType();
            if (this$authorizationGrantType == null ? other$authorizationGrantType != null : !this$authorizationGrantType.equals(other$authorizationGrantType)) return false;
            final Object this$redirectUriTemplate = this.getRedirectUriTemplate();
            final Object other$redirectUriTemplate = other.getRedirectUriTemplate();
            if (this$redirectUriTemplate == null ? other$redirectUriTemplate != null : !this$redirectUriTemplate.equals(other$redirectUriTemplate)) return false;
            final Object this$scopes = this.getScopes();
            final Object other$scopes = other.getScopes();
            if (this$scopes == null ? other$scopes != null : !this$scopes.equals(other$scopes)) return false;
            final Object this$issuerUri = this.getIssuerUri();
            final Object other$issuerUri = other.getIssuerUri();
            if (this$issuerUri == null ? other$issuerUri != null : !this$issuerUri.equals(other$issuerUri)) return false;
            final Object this$authorizationUri = this.getAuthorizationUri();
            final Object other$authorizationUri = other.getAuthorizationUri();
            if (this$authorizationUri == null ? other$authorizationUri != null : !this$authorizationUri.equals(other$authorizationUri)) return false;
            final Object this$tokenUri = this.getTokenUri();
            final Object other$tokenUri = other.getTokenUri();
            if (this$tokenUri == null ? other$tokenUri != null : !this$tokenUri.equals(other$tokenUri)) return false;
            final Object this$userInfoUri = this.getUserInfoUri();
            final Object other$userInfoUri = other.getUserInfoUri();
            if (this$userInfoUri == null ? other$userInfoUri != null : !this$userInfoUri.equals(other$userInfoUri)) return false;
            final Object this$userInfoAuthenticationMethod = this.getUserInfoAuthenticationMethod();
            final Object other$userInfoAuthenticationMethod = other.getUserInfoAuthenticationMethod();
            if (this$userInfoAuthenticationMethod == null ? other$userInfoAuthenticationMethod != null : !this$userInfoAuthenticationMethod.equals(other$userInfoAuthenticationMethod)) return false;
            final Object this$userNameAttributeName = this.getUserNameAttributeName();
            final Object other$userNameAttributeName = other.getUserNameAttributeName();
            if (this$userNameAttributeName == null ? other$userNameAttributeName != null : !this$userNameAttributeName.equals(other$userNameAttributeName)) return false;
            final Object this$jwkSetUri = this.getJwkSetUri();
            final Object other$jwkSetUri = other.getJwkSetUri();
            if (this$jwkSetUri == null ? other$jwkSetUri != null : !this$jwkSetUri.equals(other$jwkSetUri)) return false;
            final Object this$clientName = this.getClientName();
            final Object other$clientName = other.getClientName();
            if (this$clientName == null ? other$clientName != null : !this$clientName.equals(other$clientName)) return false;
            return true;
        }
        protected boolean canEqual(final Object other) {
            return other instanceof Oauth2OidcProperties.Oauth2OidcRegistrationClientProperties;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            result = result * PRIME + (this.isIgnoreSsl() ? 79 : 97);
            final Object $protocolType = this.getProtocolType();
            result = result * PRIME + ($protocolType == null ? 43 : $protocolType.hashCode());
            final Object $registrationId = this.getRegistrationId();
            result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
            final Object $clientId = this.getClientId();
            result = result * PRIME + ($clientId == null ? 43 : $clientId.hashCode());
            final Object $clientSecret = this.getClientSecret();
            result = result * PRIME + ($clientSecret == null ? 43 : $clientSecret.hashCode());
            final Object $clientAuthenticationMethod = this.getClientAuthenticationMethod();
            result = result * PRIME + ($clientAuthenticationMethod == null ? 43 : $clientAuthenticationMethod.hashCode());
            final Object $authorizationGrantType = this.getAuthorizationGrantType();
            result = result * PRIME + ($authorizationGrantType == null ? 43 : $authorizationGrantType.hashCode());
            final Object $redirectUriTemplate = this.getRedirectUriTemplate();
            result = result * PRIME + ($redirectUriTemplate == null ? 43 : $redirectUriTemplate.hashCode());
            final Object $scopes = this.getScopes();
            result = result * PRIME + ($scopes == null ? 43 : $scopes.hashCode());
            final Object $issuerUri = this.getIssuerUri();
            result = result * PRIME + ($issuerUri == null ? 43 : $issuerUri.hashCode());
            final Object $authorizationUri = this.getAuthorizationUri();
            result = result * PRIME + ($authorizationUri == null ? 43 : $authorizationUri.hashCode());
            final Object $tokenUri = this.getTokenUri();
            result = result * PRIME + ($tokenUri == null ? 43 : $tokenUri.hashCode());
            final Object $userInfoUri = this.getUserInfoUri();
            result = result * PRIME + ($userInfoUri == null ? 43 : $userInfoUri.hashCode());
            final Object $userInfoAuthenticationMethod = this.getUserInfoAuthenticationMethod();
            result = result * PRIME + ($userInfoAuthenticationMethod == null ? 43 : $userInfoAuthenticationMethod.hashCode());
            final Object $userNameAttributeName = this.getUserNameAttributeName();
            result = result * PRIME + ($userNameAttributeName == null ? 43 : $userNameAttributeName.hashCode());
            final Object $jwkSetUri = this.getJwkSetUri();
            result = result * PRIME + ($jwkSetUri == null ? 43 : $jwkSetUri.hashCode());
            final Object $clientName = this.getClientName();
            result = result * PRIME + ($clientName == null ? 43 : $clientName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "Oauth2OidcProperties.Oauth2OidcRegistrationClientProperties(protocolType=" + this.getProtocolType() + ", registrationId=" + this.getRegistrationId() + ", clientId=" + this.getClientId() + ", clientSecret=" + this.getClientSecret() + ", clientAuthenticationMethod=" + this.getClientAuthenticationMethod() + ", authorizationGrantType=" + this.getAuthorizationGrantType() + ", redirectUriTemplate=" + this.getRedirectUriTemplate() + ", scopes=" + this.getScopes() + ", issuerUri=" + this.getIssuerUri() + ", authorizationUri=" + this.getAuthorizationUri() + ", tokenUri=" + this.getTokenUri() + ", userInfoUri=" + this.getUserInfoUri() + ", userInfoAuthenticationMethod=" + this.getUserInfoAuthenticationMethod() + ", userNameAttributeName=" + this.getUserNameAttributeName() + ", jwkSetUri=" + this.getJwkSetUri() + ", clientName=" + this.getClientName() + ", ignoreSsl=" + this.isIgnoreSsl() + ")";
        }
    }
    public Oauth2OidcProperties() {
    }

    /**
     * 本地 OAuth2/OIDC 登录授权端点的基础 URI
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>用于发起认证请求的端点路径，用户访问此路径后会重定向到 IDP 进行登录。</p>
     * <p>默认值：{@code /oauth2/authorization}，与 Spring Security 官方
     * {@code OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI} 保持一致。</p>
     * <p>访问示例：{@code /oauth2/authorization/{registrationId}}</p>
     * <p>注意：本项只写基址，<b>不要包含 {@code {registrationId}}</b>；默认解析器会自动拼上
     * {@code /{registrationId}}，重复填写会变成两级 registrationId 而匹配不到入口。</p>
     */
    public String getSsoAuthorizationUri() {
        return this.ssoAuthorizationUri;
    }

    /**
     * OAuth2/OIDC 登录回调处理端点
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>IDP 认证完成后重定向回本应用的端点，由 {@code OAuth2LoginAuthenticationFilter} 处理。</p>
     * <p>默认值：{@code /login/oauth2/code/{registrationId}}</p>
     */
    public String getLoginProcessingUrl() {
        return this.loginProcessingUrl;
    }

    /**
     * OAuth2/OIDC 客户端注册配置列表
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>支持配置多个 IDP 提供商，每个客户端需指定 registrationId 作为唯一标识。</p>
     */
    public List<Oauth2OidcRegistrationClientProperties> getClients() {
        return this.clients;
    }

    /**
     * 本地 OAuth2/OIDC 登录授权端点的基础 URI
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>用于发起认证请求的端点路径，用户访问此路径后会重定向到 IDP 进行登录。</p>
     * <p>默认值：{@code /oauth2/authorization}，与 Spring Security 官方
     * {@code OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI} 保持一致。</p>
     * <p>访问示例：{@code /oauth2/authorization/{registrationId}}</p>
     * <p>注意：本项只写基址，<b>不要包含 {@code {registrationId}}</b>；默认解析器会自动拼上
     * {@code /{registrationId}}，重复填写会变成两级 registrationId 而匹配不到入口。</p>
     */
    public void setSsoAuthorizationUri(final String ssoAuthorizationUri) {
        this.ssoAuthorizationUri = ssoAuthorizationUri;
    }

    /**
     * OAuth2/OIDC 登录回调处理端点
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>IDP 认证完成后重定向回本应用的端点，由 {@code OAuth2LoginAuthenticationFilter} 处理。</p>
     * <p>默认值：{@code /login/oauth2/code/{registrationId}}</p>
     */
    public void setLoginProcessingUrl(final String loginProcessingUrl) {
        this.loginProcessingUrl = loginProcessingUrl;
    }

    /**
     * OAuth2/OIDC 客户端注册配置列表
     * <p><b>协议归属：</b> OAuth2通用 + OIDC通用</p>
     * <p>支持配置多个 IDP 提供商，每个客户端需指定 registrationId 作为唯一标识。</p>
     */
    public void setClients(final List<Oauth2OidcRegistrationClientProperties> clients) {
        this.clients = clients;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Oauth2OidcProperties)) return false;
        final Oauth2OidcProperties other = (Oauth2OidcProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$ssoAuthorizationUri = this.getSsoAuthorizationUri();
        final Object other$ssoAuthorizationUri = other.getSsoAuthorizationUri();
        if (this$ssoAuthorizationUri == null ? other$ssoAuthorizationUri != null : !this$ssoAuthorizationUri.equals(other$ssoAuthorizationUri)) return false;
        final Object this$loginProcessingUrl = this.getLoginProcessingUrl();
        final Object other$loginProcessingUrl = other.getLoginProcessingUrl();
        if (this$loginProcessingUrl == null ? other$loginProcessingUrl != null : !this$loginProcessingUrl.equals(other$loginProcessingUrl)) return false;
        final Object this$clients = this.getClients();
        final Object other$clients = other.getClients();
        if (this$clients == null ? other$clients != null : !this$clients.equals(other$clients)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof Oauth2OidcProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $ssoAuthorizationUri = this.getSsoAuthorizationUri();
        result = result * PRIME + ($ssoAuthorizationUri == null ? 43 : $ssoAuthorizationUri.hashCode());
        final Object $loginProcessingUrl = this.getLoginProcessingUrl();
        result = result * PRIME + ($loginProcessingUrl == null ? 43 : $loginProcessingUrl.hashCode());
        final Object $clients = this.getClients();
        result = result * PRIME + ($clients == null ? 43 : $clients.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "Oauth2OidcProperties(ssoAuthorizationUri=" + this.getSsoAuthorizationUri() + ", loginProcessingUrl=" + this.getLoginProcessingUrl() + ", clients=" + this.getClients() + ")";
    }
}
