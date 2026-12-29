# Design

## Context

- 现状与动机见 `proposal.md - Why`。上一提交在 `sample/login-boot-sample/src/main/resources/application.yml` 中注释了 `demo-oidc`、`identity-hub-oidc` 与 `identity-hub-saml` 三段配置，其余手动端点 OAuth2 与 classpath 元数据的 `demo-saml` 保持启用。
- starter 的启动期行为是本次设计的边界，不改动：`Oauth2Config.clientRegistrationRepository()` 在启动期对 `protocol-type=oidc` 条目调用 `ClientRegistrations.fromIssuerLocation(issuerUri)` 拉取 discovery；`SamlConfig.buildRegistrationFromMetadata()` 在启动期解析每条 `metadata-resource`（HTTP 资源会同步下载）。身份源不在这两种情况下都会使应用启动失败。
- `Oauth2ConfiguredCondition` / `SamlConfiguredCondition` 仅根据 `cu.security.login.oauth2.clients` / `cu.security.login.saml.registrations` 是否为空决定是否装配对应登录配置；`LoginOptionsFactory` 直接从属性类读取两份列表生成 `/login/options` 的单点登录入口。
- Spring Boot 的列表属性按整表覆盖、不逐项合并：profile 文件一旦声明 `clients:` 或 `registrations:`，会替换默认配置中的同名列表。
- 已有先例：`sample/auth-rbac-security-boot-sample` 默认配置不含 SSO，另用 `application-sso.yml` 显式激活 `sso` profile；`scripts/lib/common.sh` 的 `start_java` 已支持透传额外参数，`scripts/sample-run.cmd` 已转发 `%*`。

## Goals / Non-Goals

**Goals:**

- login 示例默认零外部身份源启动，联调时通过 profile 显式选择本地 IDP 或 identity-hub 的完整 SSO 集合。
- 每个 SSO 条目只有一个生效出处，不再用整段注释维护配置。
- `sample-run` 提供通用的 `--profile` 透传能力，可同时用于 `auth-rbac-security --profile sso`。

**Non-Goals:**

- 不修改 starter 的启动期元数据解析、失败姿态、登录流程或配置属性契约。
- 不实现两个身份源同时合并显示的 profile；需要时后续另立 profile。
- 不调整各身份源的端点、客户端凭据、回调地址与 IDP 侧登记；不负责启动外部 IDP 进程。

## Decisions

### D1: 按 IDP 拆分 profile，且默认配置清空 SSO 列表

- `application.yml` 移除 `clients` 与 `registrations` 两个列表（含被注释条目），仅保留账密配置、`sso.result-url`、两协议公共非列表配置（发起端点前缀、回调处理路径、SAML 登出地址与 keystore 占位）。
- 新增 `application-local-idp.yml`：声明 `local-idp` profile，包含完整 `oauth2.clients`（4 条：`demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`、`demo-oidc`）与完整 `saml.registrations`（1 条：`demo-saml`）。
- 新增 `application-identity-hub.yml`：声明 `identity-hub` profile，包含完整 `oauth2.clients`（2 条：`identity-hub-oauth2`、`identity-hub-oidc`）与完整 `saml.registrations`（1 条：`identity-hub-saml`）。
- 理由：每个 profile 的 SSO 条目同属一个身份源，可“选 profile 即选 IDP”，避免启动期引用离线身份源；条目只写一遍，无默认/profile 间重复与漂移；与 `auth-rbac-security` 的默认无 SSO 模式一致。若默认保留不联网条目再在 profile 重写全量列表，会复制维护同一批条目，容易漂移。
- 备选：单一 `sso` profile 放全部 3 条联网条目——否决，因为本地 IDP 与 identity-hub 通常不会同时在线，任一离线都会拖垮启动，且无法只联调其中一个；保留默认不联网条目 + 增量 profile——不可行，受列表整表覆盖语义限制；per-entry `enabled` 开关——已由方向 A 排除，会改动 starter 配置契约与既有规范。

### D2: 公共非列表配置留在默认文件

`cu.security.login.oauth2` 的 `sso-authorization-uri`、`login-processing-url` 与 `cu.security.login.saml` 的 `login-processing-url`、`logout-request-url`、`logout-response-url`、`sp-signing-keystore` 留在 `application.yml`。两份列表清空后对应自动配置不装配，这些公共属性不会触发身份源访问；profile 文件只负责提供列表，避免每个 profile 重复公共段。

### D3: `sample-run.sh` 用 `--profile` 选项透传 active profiles

- 新增 `--profile <name>` 解析：首次赋值，重复出现时以逗号拼接；选项值按 Spring profiles 语法原样透传（因此单值、逗号分隔与重复选项都成立）。
- 启动阶段若已收集到 profile，则在传给 `start_java` 的参数中追加 `--spring.profiles.active=<profiles>`；未指定时不追加该参数。
- `--init-only` 在调用 `start_java` 之前已返回，天然忽略 profile；`.cmd` 包装器已用 `%*` 转发参数，无需逻辑改动。
- 帮助文本与 `scripts/README.md` 说明选项、可重复/逗号分隔与示例（含 `auth-rbac-security --profile sso`）。
- 备选：要求用户自行设置环境变量 `SPRING_PROFILES_ACTIVE`——隐式、Windows/前台/后台容易不一致，且不便于在 README 中统一命令；脚本内改写 yml——拒绝，临时修改工作区文件。

### D4: 文档按 profile 重构联调说明

- `sample/login-boot-sample/README.md`：快速启动默认命令说明零外部依赖与默认只有账密入口；新增按 profile 联调的说明（前提：对应 IDP 已启动；期望入口集合；`sample-run.sh --profile ...` 命令）；删除/改写原有“取消注释”说明与不准确的入口描述；验证清单补充 profile 用法。
- `sample/auth-rbac-security-boot-sample/README.md`：SSO 手动 `java -jar --spring.profiles.active=sso` 示例改为 `sample-run.sh --sample auth-rbac-security --profile sso`，保留原配置说明与前提。

## Risks / Trade-offs

- [默认启动不再展示原先不联网的 OAuth2/SAML 按钮] → 已在 proposal 标为 BREAKING；README 明确默认只有账密、联调需带 profile，符合登录方式清单纯由配置驱动的既有语义。
- [同时激活 `local-idp` 与 `identity-hub` 不会合并列表，而是较后者整表覆盖] → README 说明一次联调选择一个 IDP profile；若未来确实需要同屏两个 IDP，新增专门 profile 声明并集。
- [新增或修改某身份源条目时要改对应 profile 文件] → 每条目只有单一出处，规范中固定两个 profile 的条目集合，README 同步列出预期入口。
- [激活 profile 后身份源不在线仍会启动失败] → 这是保留的 starter fail-fast 语义；文档写明先启动对应 IDP，失败信息仍由 starter 输出，本变更不做降级。

## Migration Plan

- 已有默认启动无需数据库或代码迁移，行为变为默认无 SSO 入口；需要联调的开发者改用 `sample-run --sample login --profile local-idp` 或 `--profile identity-hub`。
- 回滚：还原 `application.yml`、删除两个 profile 文件并还原脚本与 README 即可，不涉及数据与发布件变更。
