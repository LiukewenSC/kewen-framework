# login-boot-sample

## 演示什么

`login-security-spring-boot-starter` 的完整登录页示例：账密 JSON 登录、OAuth2 / OIDC / SAML 单点登录入口发现、登录结果回跳与会话保持。使用独立 MySQL 8 示例库保存 Spring Session，端口 8080。

示例用户是内存实现，不入库：

- `admin / admin123`（`ROLE_ADMIN`、`ROLE_USER`）
- `demo / demo123`（`ROLE_USER`）

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample login                 # 幂等初始化 kf_sample_login 并启动
bash scripts/sample-run.sh --sample login --reset --yes   # 清空重建后启动
bash scripts/sample-stop.sh --sample login                # 停止
# Windows: scripts\sample-run.cmd --sample login
```

打开 <http://localhost:8080/login.html>。

数据库默认 `127.0.0.1:3306/root/root`、库名 `kf_sample_login`（配置在 `sample/config.properties`）。初始化只执行 [relation/login-security/spring-session-mysql.sql](../../relation/login-security/spring-session-mysql.sql) 创建会话表；应用配置固定 `spring.session.jdbc.initialize-schema: never`，启动期不执行任何 SQL。

> 需要外部 IDP（9010）或 identity-hub（9001）的 OIDC 客户端与 `identity-hub-saml` 默认已注释关闭，因此没有外部身份源也能启动；需要联调时在 `application.yml` 中取消对应整段注释并先启动相应服务。

## 打开什么

| 地址 | 用途 |
| --- | --- |
| `/login.html` | 登录页：账密表单 + 按配置渲染的单点登录按钮 |
| `/login/options` | 未认证可访问的登录方式清单 |
| `/api/me` | 当前会话用户与权限；未登录时返回未认证语义 |
| `/` 或 `/index.html` | 登录后的首页 |
| `/logout` | POST 登出 |

## Identity Hub OAuth2 / OIDC 联调

`identity-hub-oauth2` 与 `identity-hub-oidc` 是专门用于测试 identity-hub 应用插件的独立客户端，放在 `application.yml` 的 OAuth2 客户端列表末尾。原来的 `demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third` 与 `demo-oidc` 保持原 9010 配置不变，仍可用于原有联调。

```text
# OAuth2 测试入口（手动端点）
authorization-uri: http://localhost:9001/oauth/authorize
token-uri:         http://localhost:9001/oauth/token
user-info-uri:     http://localhost:9001/oidc/userinfo
client-id:         identity-hub-oauth2-demo
client-secret:     identity-hub-oauth2-secret
redirect-uri:      http://localhost:8080/login/oauth2/code/identity-hub-oauth2
scopes:            read

# OIDC 测试入口（启动期拉 discovery）
issuer-uri:        http://localhost:9001
client-id:         identity-hub-oidc-demo
client-secret:     identity-hub-oidc-secret
redirect-uri:      http://localhost:8080/login/oauth2/code/identity-hub-oidc
scopes:            openid profile email
```

identity-hub 的 `application` 表需要分别登记 OAuth2 与 OIDC 应用。启动 identity-hub 后，登录页会多出 **Identity Hub（OAuth2 测试）** 与 **Identity Hub（OIDC 测试）** 两个入口。

## Identity Hub SAML 联调

`identity-hub-saml` 是专门用于测试 identity-hub SAML 应用插件的 registration，放在 `application.yml` 的 SAML 列表末尾。它**不修改示例 Java 代码**，只通过标准 SAML 配置接入。

```text
registration-id:   identity-hub-saml
sp-entity-id:      identity-hub-saml-sp
metadata-resource: http://localhost:9001/application/saml/metadata
SP 发起入口:       http://localhost:8080/saml2/authenticate/identity-hub-saml
ACS 回调:          http://localhost:8080/login/saml2/sso/identity-hub-saml
IdP 发起入口:      http://localhost:9001/application/saml/authorize?sp=identity-hub-saml-sp
```

启动顺序：

1. 先启动 identity-hub（`http://localhost:9001`）。示例应用启动时会从 identity-hub 拉取 IdP metadata，identity-hub 不在线会导致示例启动失败。
2. 再启动本示例（`http://localhost:8080`）。
3. identity-hub 侧的应用实例 `identity-hub-saml-demo` 已由 `db/data.sql` 种入，`application_plugin_instance_key=identity-hub-saml-sp`，ACS 指向上面的回调地址。

验证：

- **SP 发起**：浏览器打开 `http://localhost:8080/saml2/authenticate/identity-hub-saml`，在 identity-hub 登录页使用 `admin / admin123` 完成登录；浏览器应自动 POST 回示例 ACS，随后访问 `http://localhost:8080/api/me` 应返回 `admin`。
- **IdP 发起**：在 identity-hub 已有登录会话的浏览器中打开
  `http://localhost:9001/application/saml/authorize?sp=identity-hub-saml-sp`；
  示例应接受未请求响应并建立会话，`http://localhost:8080/api/me` 应返回 `admin`。
- 原有 `demo-saml`（指向 9010）保持不变，仍可用于原 IdP 联调。

## 验证清单

```bash
# 1. 登录方式清单
curl http://localhost:8080/login/options

# 2. 账密登录
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' --cookie-jar cookie.txt

# 3. 当前用户
curl http://localhost:8080/api/me --cookie cookie.txt

# 4. 登出
curl -X POST http://localhost:8080/logout --cookie cookie.txt
```

- `Content-Type` 必须是精确的 `application/json`；带 charset 参数会被当成表单，登录失败。
- 登录成功后 `/api/me` 返回用户名、展示名与权限列表。
- `result-url: /login.html` 时，单点登录成功/失败都 302 回登录页并带 `loginState=success|failure`。
- 单点登录按钮来自配置，不在页面里写死；默认只保留不触发启动期网络请求的入口（OAuth2 手动端点和本地 classpath 元数据的 `demo-saml`）。

## 不覆盖什么

- 不引入 RBAC：用户与权限是内存桩，`/currentUser` 没有消费方；当前用户用示例自己的 `/api/me`。
- `remember-me` 配置存在但当前未接入过滤器链，示例不演示“记住我”。
- OAuth2 / OIDC / SAML 的完整联调需要本地 IDP（端口 9010）；示例不包含 IDP 本身。
- 不演示分布式会话部署；MySQL 会话表脚本见 [relation/login-security/spring-session-mysql.sql](../../relation/login-security/spring-session-mysql.sql)。

## 相关文档

- [login-security-spring-boot-starter](../../boot/login-security-spring-boot-starter/README.md)
- [单点登录总览](../../boot/login-security-spring-boot-starter/docs/sso-overview.md)
- [OAuth2](../../boot/login-security-spring-boot-starter/docs/oauth2.md)
- [OIDC](../../boot/login-security-spring-boot-starter/docs/oidc.md)
- [SAML2](../../boot/login-security-spring-boot-starter/docs/saml2.md)
- [项目根 README](../../README.md)
