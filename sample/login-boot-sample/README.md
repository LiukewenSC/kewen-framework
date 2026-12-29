# login-boot-sample

## 演示什么

`login-security-spring-boot-starter` 的完整登录页示例：账密 JSON 登录、按 profile 启用的 OAuth2 / OIDC / SAML 单点登录入口发现、登录结果回跳与会话保持。使用独立 MySQL 8 示例库保存 Spring Session，端口 8080。

示例用户是内存实现，不入库：

- `admin / admin123`（`ROLE_ADMIN`、`ROLE_USER`）
- `demo / demo123`（`ROLE_USER`）

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample login                         # 默认：无外部身份源，仅账密登录
bash scripts/sample-run.sh --sample login --profile local-idp    # 本地 IDP（:9010）单点登录联调
bash scripts/sample-run.sh --sample login --profile identity-hub # identity-hub（:9001）单点登录联调
bash scripts/sample-run.sh --sample login --reset --yes          # 清空重建后启动
bash scripts/sample-stop.sh --sample login                       # 停止
# Windows: scripts\sample-run.cmd --sample login
```

打开 <http://localhost:8080/login.html>。

数据库默认 `127.0.0.1:3306/root/root`、库名 `kf_sample_login`（配置在 `sample/config.properties`）。初始化只执行 [relation/login-security/spring-session-mysql.sql](../../relation/login-security/spring-session-mysql.sql) 创建会话表；应用配置固定 `spring.session.jdbc.initialize-schema: never`，启动期不执行任何 SQL。

> 默认配置不包含任何单点登录注册项，因此没有本地 IDP（:9010）或 identity-hub（:9001）也能启动，登录页只有账号密码入口。需要联调时通过 `--profile` 显式激活对应身份源：`local-idp` 使用 [application-local-idp.yml](src/main/resources/application-local-idp.yml)，`identity-hub` 使用 [application-identity-hub.yml](src/main/resources/application-identity-hub.yml)。每个 profile 独立声明该身份源的完整 SSO 列表，一次联调选择一个身份源；对应身份源不在线时应用会在启动期失败。

## 打开什么

| 地址 | 用途 |
| --- | --- |
| `/login.html` | 登录页：账密表单 + 按配置渲染的单点登录按钮（默认无按钮；激活 SSO profile 后显示对应身份源入口） |
| `/login/options` | 未认证可访问的登录方式清单 |
| `/api/me` | 当前会话用户与权限；未登录时返回未认证语义 |
| `/` 或 `/index.html` | 登录后的首页 |
| `/logout` | POST 登出 |

## 单点登录联调（profile）

默认 `application.yml` 只保留账号密码登录与 SSO 公共非列表配置（发起端点前缀、回调路径、结果页地址等）。单点登录条目放在按身份源拆分的 profile 文件中，`/login/options` 的入口条数随所激活 profile 的配置变化。

### local-idp（本地 IDP :9010）

先启动本地 IDP（`http://localhost:9010`），再执行：

```bash
bash scripts/sample-run.sh --sample login --profile local-idp
```

- 配置位置：[application-local-idp.yml](src/main/resources/application-local-idp.yml)
- 预期 `/login/options` 返回 5 条单点登录入口：`demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`（OAuth2 手动端点）、`demo-oidc`（OIDC 自动发现）、`demo-saml`（SAML，classpath 元数据）。
- 本地 IDP 不在线时，`demo-oidc` 会在启动期拉取 `{issuer-uri}/.well-known/openid-configuration` 失败，应用无法启动。
- `demo-oauth2-secondary` 与 `demo-oauth2-third` 只为演示入口数量随配置变化；IDP 侧只登记了 `demo-oauth2` 的回调地址，点击这两条会被 IDP 以 `invalid_redirect_uri` 拒绝。`demo-oidc` 的回调地址 `http://localhost:8080/login/oauth2/code/demo-oidc` 也需在 IDP 后台补登记，要真跑通就在 IDP 后台补齐对应的 `redirect_uris` 与 `saml_acs_url`。
- SAML 入口：`http://localhost:8080/saml2/authenticate/demo-saml`，ACS 回调：`http://localhost:8080/login/saml2/sso/demo-saml`。

### identity-hub（:9001）

先启动 identity-hub（`http://localhost:9001`），再执行：

```bash
bash scripts/sample-run.sh --sample login --profile identity-hub
```

- 配置位置：[application-identity-hub.yml](src/main/resources/application-identity-hub.yml)
- 预期 `/login/options` 返回 3 条单点登录入口：`identity-hub-oauth2`（OAuth2 手动端点）、`identity-hub-oidc`（OIDC 自动发现）、`identity-hub-saml`（SAML）。
- identity-hub 不在线时，OIDC 启动期 discovery 与 SAML metadata 拉取失败，应用无法启动。
- identity-hub 侧需分别登记 OAuth2 与 OIDC 应用：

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

SAML 侧（`identity-hub-saml`，只通过标准 SAML 配置接入，不修改示例 Java 代码）：

```text
registration-id:   identity-hub-saml
sp-entity-id:      identity-hub-saml-sp
metadata-resource: http://localhost:9001/application/saml/metadata
SP 发起入口:       http://localhost:8080/saml2/authenticate/identity-hub-saml
ACS 回调:          http://localhost:8080/login/saml2/sso/identity-hub-saml
IdP 发起入口:      http://localhost:9001/application/saml/authorize?sp=identity-hub-saml-sp
```

identity-hub 侧应用实例 `identity-hub-saml-demo` 已由 `db/data.sql` 种入，`application_plugin_instance_key=identity-hub-saml-sp`，ACS 指向上面的回调地址。

验证：

- **SP 发起**：浏览器打开 `http://localhost:8080/saml2/authenticate/identity-hub-saml`，在 identity-hub 登录页使用 `admin / admin123` 完成登录；浏览器应自动 POST 回示例 ACS，随后访问 `http://localhost:8080/api/me` 应返回 `admin`。
- **IdP 发起**：在 identity-hub 已有登录会话的浏览器中打开
  `http://localhost:9001/application/saml/authorize?sp=identity-hub-saml-sp`；
  示例应接受未请求响应并建立会话，`http://localhost:8080/api/me` 应返回 `admin`。

## 验证清单

```bash
# 1. 登录方式清单（默认应只有账号密码；激活 profile 后多出对应入口）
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
- 单点登录按钮来自所激活 profile 的配置，不在页面里写死；默认配置不含任何单点登录入口，激活 `local-idp` / `identity-hub` 后分别出现对应身份源的 5 条 / 3 条入口。

## 不覆盖什么

- 不引入 RBAC：用户与权限是内存桩，`/currentUser` 没有消费方；当前用户用示例自己的 `/api/me`。
- `remember-me` 配置存在但当前未接入过滤器链，示例不演示“记住我”。
- OAuth2 / OIDC / SAML 的完整联调需要本地 IDP（端口 9010）或 identity-hub（端口 9001）；示例不包含 IDP 本身。
- 不演示分布式会话部署；MySQL 会话表脚本见 [relation/login-security/spring-session-mysql.sql](../../relation/login-security/spring-session-mysql.sql)。

## 相关文档

- [login-security-spring-boot-starter](../../boot/login-security-spring-boot-starter/README.md)
- [单点登录总览](../../boot/login-security-spring-boot-starter/docs/sso-overview.md)
- [OAuth2](../../boot/login-security-spring-boot-starter/docs/oauth2.md)
- [OIDC](../../boot/login-security-spring-boot-starter/docs/oidc.md)
- [SAML2](../../boot/login-security-spring-boot-starter/docs/saml2.md)
- [项目根 README](../../README.md)
