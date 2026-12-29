# Tasks

## 1. login 示例 SSO 配置分档

- [x] 1.1 重构 `sample/login-boot-sample/src/main/resources/application.yml`：移除 `oauth2.clients` 与 `saml.registrations` 列表及被注释的 `demo-oidc`、`identity-hub-oidc`、`identity-hub-saml` 配置段，保留账密配置、`sso.result-url` 与 OAuth2/SAML 公共非列表配置，并注释说明联调配置位于 profile 文件；验证：默认文件中不存在 `clients:` / `registrations:` 与三个被注释凭据条目，YAML 可被解析，且启动条件不再装配 OAuth2/SAML。
- [x] 1.2 新增 `sample/login-boot-sample/src/main/resources/application-local-idp.yml`：声明完整 `cu.security.login.oauth2.clients`（`demo-oauth2`、`demo-oauth2-secondary`、`demo-oauth2-third`、`demo-oidc`）与完整 `cu.security.login.saml.registrations`（`demo-saml`），端点、凭据、回调、展示名与原有配置一致，恢复 `demo-oidc` 为生效配置；验证：YAML 可解析，列表为 4 条 OAuth2/OIDC 客户端与 1 条 SAML 注册项且 registration-id 集合与规范一致。
- [x] 1.3 新增 `sample/login-boot-sample/src/main/resources/application-identity-hub.yml`：声明完整 `cu.security.login.oauth2.clients`（`identity-hub-oauth2`、`identity-hub-oidc`）与完整 `cu.security.login.saml.registrations`（`identity-hub-saml`），恢复原被注释的 `identity-hub-oidc`、`identity-hub-saml` 为生效配置；验证：YAML 可解析，列表为 2 条 OAuth2/OIDC 客户端与 1 条 SAML 注册项且 registration-id 集合与规范一致。

## 2. 启动脚本 --profile 透传

- [x] 2.1 修改 `scripts/sample-run.sh`：新增 `--profile <name>` 选项解析（重复出现时按逗号拼接值，值按 Spring profiles 语法原样透传），启动时若已收集到 profile 则向 `start_java` 追加 `--spring.profiles.active=<profiles>`，未指定时不追加；更新 `usage` 帮助文本；验证：`bash -n scripts/sample-run.sh` 通过，`--help` 输出包含 `--profile <name>`，通过参数检查/桩或真实启动确认单 profile、逗号分隔、重复选项、未指定 profile 四种情形符合预期，且 `.cmd` 包装器无需改动即可转发该选项。
- [x] 2.2 更新 `scripts/README.md` 的 `sample-run` 选项说明，补充 `--profile` 用途、重复/逗号分隔规则及示例（`--sample login --profile local-idp`、`--sample login --profile identity-hub`、`--sample auth-rbac-security --profile sso`）；验证：文档示例与 `sample-run.sh --help` 一致。

## 3. 示例文档更新

- [x] 3.1 更新 `sample/login-boot-sample/README.md`：快速启动部分说明默认零外部身份源且默认只有账密入口；OIDC/SAML 联调章节改为 `sample-run.sh --sample login --profile local-idp`（先启动 9010，预期 5 条入口）与 `--profile identity-hub`（先启动 9001，预期 3 条入口），并说明单个 profile 对应一个身份源；删除“取消整段注释”的旧指引与“启动 identity-hub 后出现 OAuth2 与 OIDC 两个入口”等过期描述；验证：文档无取消注释指引，命令、前提与入口集合同规范一致。
- [x] 3.2 更新 `sample/auth-rbac-security-boot-sample/README.md` 的 SSO 启动示例，改用 `bash scripts/sample-run.sh --sample auth-rbac-security --profile sso`，保留原配置位置、身份源在线前提与回调说明；验证：README 出现该命令且不再要求手工 `--spring.profiles.active=sso` 的 `java -jar` 长命令。

## 4. 集成验证

- [x] 4.1 静态校验：`openspec validate login-sample-sso-profiles --strict` 通过；默认 `application.yml` 无 SSO 注册列表与旧注释块，两个 profile 文件注册项集合与规范一致，`bash -n scripts/sample-run.sh` 通过，README 不含旧指引；验证：上述检查全部成功。
- [x] 4.2 默认启动冒烟：在本地 IDP（:9010）与 identity-hub（:9001）均未运行时执行 `bash scripts/sample-run.sh --sample login --detach`，确认健康检查通过且 `curl http://localhost:8080/login/options` 仅返回账号密码与空 SSO 列表，随后用 `sample-stop.sh --sample login` 清理；验证：启动与接口断言符合规范第一条需求。
- [x] 4.3 profile 联调冒烟：本地 IDP（:9010）在线时执行 `bash scripts/sample-run.sh --sample login --profile local-idp --detach`，确认 `/login/options` 返回规范约定的 5 条入口并停止；identity-hub（:9001）在线时以 `--profile identity-hub` 确认返回 3 条入口并停止；验证：入口 registration-id 与协议类别同规范一致；若本机无法启动对应外部身份源，记录未实跑项与原因，不得记为通过。
- [x] 4.4 脚本组合验证：在无 jar 或无需启动应用的条件下执行 `bash scripts/sample-run.sh --sample login --profile identity-hub --init-only` 成功退出；核对重复/逗号分隔 `--profile` 生成的 `spring.profiles.active` 值，以及不传 `--profile` 时不追加该参数；验证：命令输出与参数断言符合规范。

## Workflow follow-up

- 实现并完成上述验证后归档变更 `login-sample-sso-profiles`。
