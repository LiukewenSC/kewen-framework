# sample/login-sso-profiles Specification

## Purpose

让 login 示例默认不依赖外部身份源即可启动，并在需要联调单点登录时通过 Spring profile 显式激活某个身份源的完整配置，同时让示例快速启动脚本能够透传 Spring profile。

## Requirements

### Requirement: 默认启动不依赖外部身份源

login 示例默认配置 MUST NOT 声明任何单点登录注册项（OAuth2/OIDC 客户端与 SAML 注册项）。未激活任何单点登录 profile 时，应用 MUST 在本地 IDP（:9010）与 identity-hub（:9001）均不在线的情况下完成启动并通过健康检查，登录方式发现接口 MUST 只返回账号密码入口。SSO 公共非列表配置（发起端点前缀、回调地址模板、结果页地址等）MAY 保留在默认配置中。

#### Scenario: 无外部身份源启动

- **WHEN** 本地 IDP（:9010）与 identity-hub（:9001）均不可达，且以不带 profile 的方式启动 login 示例
- **THEN** 应用启动成功并通过健康检查，`/login/options` 返回账号密码信息且单点登录入口列表为空

### Requirement: 按身份源拆分完整 SSO profile

login 示例 SHALL 提供两个可选的 Spring profile：`local-idp` 对应本地 IDP（:9010），`identity-hub` 对应 identity-hub（:9001）。每个 profile MUST 在该 profile 内完整声明其期望生效的 SSO 列表，不依赖与默认配置的列表合并：`local-idp` 包含 `demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`、`demo-oidc` 与 `demo-saml`；`identity-hub` 包含 `identity-hub-oauth2`、`identity-hub-oidc` 与 `identity-hub-saml`。原先以注释维护的 `demo-oidc`、`identity-hub-oidc` 与 `identity-hub-saml` MUST 在对应 profile 中以生效配置存在。

#### Scenario: 激活 local-idp profile

- **WHEN** 本地 IDP（:9010）在线，且以 `local-idp` profile 启动 login 示例
- **THEN** 应用启动成功，`/login/options` 返回账号密码入口与恰好 5 条单点登录入口：`demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`（oauth2）、`demo-oidc`（oidc）与 `demo-saml`（saml）

#### Scenario: 激活 identity-hub profile

- **WHEN** identity-hub（:9001）在线，且以 `identity-hub` profile 启动 login 示例
- **THEN** 应用启动成功，`/login/options` 返回账号密码入口与恰好 3 条单点登录入口：`identity-hub-oauth2`（oauth2）、`identity-hub-oidc`（oidc）与 `identity-hub-saml`（saml）

#### Scenario: 激活 profile 后仍要求对应身份源在线

- **WHEN** 对应身份源不在线时以 `local-idp` 或 `identity-hub` profile 启动 login 示例
- **THEN** 应用启动失败，不以降级或跳过注册项的方式启动

### Requirement: 启动脚本支持透传 Spring profile

`scripts/sample-run.sh` 与转发全部参数的 `scripts/sample-run.cmd` SHALL 支持 `--profile <name>` 选项：可将单个或多个 Spring profile（逗号分隔，或重复指定该选项）作为 `--spring.profiles.active` 传给所启动的示例进程。`--profile` MUST 可与 `--sample`、`--reset --yes`、`--detach`、`--init-only` 及数据库连接覆盖选项组合；未指定时 MUST NOT 额外设置 active profile。`--init-only` 下 MUST 不启动进程、不要求 jar 或身份源可用。脚本帮助与 `scripts/README.md` SHALL 说明该选项。

#### Scenario: 单个 profile 透传

- **WHEN** 执行 `sample-run.sh --sample login --profile local-idp`
- **THEN** 启动的应用处于 `local-idp` active profile，其登录方式清单与 `local-idp` profile 约定一致

#### Scenario: 多个 profile 透传

- **WHEN** 执行 `sample-run.sh --sample login --profile local-idp --profile extra` 或 `--profile local-idp,extra`
- **THEN** 启动的应用接收到的 `spring.profiles.active` 同时包含 `local-idp` 与 `extra`

#### Scenario: 未指定 profile 保持原行为

- **WHEN** 执行 `sample-run.sh --sample login` 且未传 `--profile`
- **THEN** 脚本不向应用追加 `spring.profiles.active` 参数，应用按默认配置启动

#### Scenario: init-only 不依赖 profile 与身份源

- **WHEN** identity-hub 不在线且 jar 未构建，执行 `sample-run.sh --sample login --profile identity-hub --init-only`
- **THEN** 脚本完成数据库初始化后正常退出，不尝试启动应用

#### Scenario: 帮助输出说明 profile 选项

- **WHEN** 执行 `sample-run.sh --help`
- **THEN** 帮助文本列出 `--profile <name>` 及其用途说明

### Requirement: 联调文档以 profile 命令为准

login 示例 README SHALL 记录默认启动与按身份源联调的 profile 命令：默认启动命令 MUST 不要求外部身份源在线；`local-idp` 与 `identity-hub` 联调命令 MUST 使用 `--profile` 并说明需先启动对应身份源及其登录页应出现的入口集合；文档 MUST NOT 指导通过取消 `application.yml` 中的整段注释来开启联调。

#### Scenario: 按文档命令可复现入口集合

- **WHEN** 阅读 login 示例 README 的快速启动与 OIDC/SAML 联调章节
- **THEN** 默认命令不包含 SSO 注册项要求，`local-idp` 与 `identity-hub` 命令分别对应 5 条与 3 条入口的预期，且不存在“取消注释后启动 identity-hub 即自动出现 OIDC 入口”之类的过期描述
