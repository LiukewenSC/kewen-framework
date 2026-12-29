# Proposal

## Why

`login-boot-sample` 的 OIDC（`demo-oidc`、`identity-hub-oidc`）与 `identity-hub-saml` 条目在应用启动期会同步拉取 discovery / IdP metadata，外部身份源不在线时整个示例无法启动。上一个提交只能将这些条目整段注释掉以保证默认启动，导致每次联调需要手工取消注释、容易误提交，文档中也留下了与现状不符的描述。

## What Changes

- `login-boot-sample` 默认 `application.yml` 不再配置任何单点登录注册项，仅保留账号密码登录与 SSO 公共非列表配置；无外部身份源即可直接启动。
- 新增按 IDP 拆分的可选 Spring profile 配置文件，原被注释的条目在各自 profile 中恢复生效：
  - `application-local-idp.yml`：本地 IDP（:9010）完整 SSO 列表 —— `demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`、`demo-oidc`、`demo-saml`。
  - `application-identity-hub.yml`：identity-hub（:9001）完整 SSO 列表 —— `identity-hub-oauth2`、`identity-hub-oidc`、`identity-hub-saml`。
  - 每个 profile 写全量列表，避免 Spring Boot 列表属性整表覆盖导致漏项。
- **BREAKING** login 示例默认配置不再包含任何单点登录注册项（包括原先启动期不联网的 `demo-oauth2*`、`identity-hub-oauth2`、`demo-saml`），需要联调 SSO 时通过 profile 显式激活对应 IDP 集合。
- `scripts/sample-run.sh` 新增 `--profile <name>` 选项，将 Spring profile 透传为 `--spring.profiles.active=...`（`sample-run.cmd` 已转发全部参数）；同步更新脚本帮助与 `scripts/README.md`。
- 更新 `sample/login-boot-sample/README.md` 的快速启动与 OIDC/SAML 联调说明，改为 `--profile local-idp` / `--profile identity-hub` 的启动方式，并修正已过时的入口描述。
- 顺带将 `sample/auth-rbac-security-boot-sample/README.md` 的 SSO 启动示例改为使用通用的 `--profile sso`。
- 不改变 starter 的启动期装配语义（keep fail-fast 与 discovery / metadata 加载时机）、不新增 per-entry 开关、不改动身份源凭据、回调登记与示例 Java 代码。

## Capabilities

### New Capabilities

- `sample/login-sso-profiles`: login 示例的 SSO 配置分档与默认零外部身份源启动约定，以及示例快速启动脚本对 Spring profile 的透传行为。

### Modified Capabilities

（无）

## Impact

- 配置与文档：`sample/login-boot-sample/src/main/resources/application.yml`、新增的 `application-local-idp.yml` / `application-identity-hub.yml`、`sample/login-boot-sample/README.md`、`sample/auth-rbac-security-boot-sample/README.md`。
- 启动脚本：`scripts/sample-run.sh`、`scripts/README.md`。
- 不涉及任何 Java 代码、starter API、依赖、数据库或规范中已有单点登录能力的变更；影响仅限 login 示例的启动配置与示例运维脚本。
