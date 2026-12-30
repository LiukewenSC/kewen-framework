# 必填清单的生成规则

清单按四类组织：依赖形状、配置、代码 Bean、数据。每一项必须标注严重度：

- **启动失败**：缺失时应用起不来。
- **功能不可用**：能启动，但对应能力不工作。

## 生成步骤

1. 按 `mapping.md` 确定入口构件组合。
2. 配置类别的来源是 `docs/application.yml` 中带 `[必填]` 标记的键；生成时现读该文件，不凭记忆列举。
3. 过滤：只保留选中构件所属配置节的必填项；未选能力的必填项不出现。例如未选文件存储时，清单与生成物都不出现七牛配置。
4. 依赖树包含 `login-security-spring-boot-starter`（含经 `auth-rbac-security-spring-boot-starter` 传递）时，依赖形状必须包含 Shibboleth 仓库与镜像覆盖提示。
5. 对每一项标注严重度；无法判断时按最严处理并写明原因。

## ① 依赖形状（写代码之前确认）

- 先在本仓库执行 `mvn clean install`：框架构件与 BOM 只进本地仓库，没有私服。严重度：启动失败（构件无法解析）。
- 接入方 parent 留给项目自己；通过 `<dependencyManagement>` import `com.cu.framework:cu-dependencies`。严重度：启动失败。
- 需要覆盖 BOM 中某个版本时，自定义条目排在 import 之前：同一 `dependencyManagement` 内先声明者胜。严重度：配置不生效。
- 依赖树含登录 starter 时：声明 Shibboleth 仓库；并检查接入方 `settings.xml` 的 `mirrorOf`，`*` 或 `external:*` 会吞掉该仓库。严重度：启动失败（构件无法解析）。
- parent 不是 `spring-boot-starter-parent` 时：自行开启 `-parameters` 编译参数。严重度：功能不可用（不写名称的 `@RequestParam` 在运行期才报参数名解析失败，编译期无提示）。

## ② 配置

来源为 `docs/application.yml`，按选中构件过滤。常见必填与严重度：

| 配置 | 何时需要 | 严重度 |
| --- | --- | --- |
| 数据源 `spring.datasource.*` | 默认权限实现（`JdbcAuthDataHandler` 读权限表） | 启动失败 |
| `spring.session.jdbc.initialize-schema: never` | 使用 MySQL 持久化会话且手工执行过会话脚本 | 功能不可用（会话写入失败） |
| 七牛 `cu.storage.access-key` / `secret-key` / `bucket` / `download-domain` | 选了文件存储 | 功能不可用 |
| 方糖 `cu.notify.fang-tang.key` | `cu.notify.fang-tang.enabled=true` 时 | 启动失败 |
| OAuth2 / OIDC / SAML2 客户端各项 | 选了对应单点登录协议 | 功能不可用（协议无法登录） |
| `cu.security.current-user-url` | 使用默认当前用户端点 | 有默认值；改动时与端点保持一致 |

不要把未选能力的键写进清单或生成物。

## ③ 代码 Bean

| 组合 | 必须实现 | 严重度 |
| --- | --- | --- |
| 只要注解能力（core） | `AuthCurrentUserContextHolder`、`AuthMenuHandler` | 启动失败 |
| 默认 RBAC、沿用已有登录态 | `AuthCurrentUserContextHolder`、`PasswordEncoder` | 启动失败 |
| 默认 RBAC + 框架登录 | 无，登录态由 starter 接管 | — |
| 按需 | `MenuApiService`（菜单注册）、`AuthDataHandler`（替换权限数据源） | 功能不可用 |

## ④ 数据

| 内容 | 何时执行 |
| --- | --- |
| `relation/dict/dict.sql`（通用数据字典 2 表） | 使用 RBAC 或独立数据字典时（与 RBAC 同时使用时先执行） |
| `relation/auth-rbac/auth-rbac.sql`（RBAC 权限表与视图） | 使用 RBAC 或默认权限数据表时 |
| `relation/login-security/spring-session-mysql.sql` + `initialize-schema: never` | 使用 MySQL 持久化会话时 |
| `relation/basic-support/basic-support.sql` | 开启请求日志落库时 |
| 用户数据（`sys_user` / `sys_user_credential` 等） | 使用框架登录且沿用默认 RBAC 用户表时 |

- 密码列必须是带编码前缀的值（如 `{bcrypt}`）；默认 `DelegatingPasswordEncoder` 对无前缀密码报错。严重度：功能不可用（登录失败）。
- 建表脚本按上表顺序执行；已存在的库不要重复执行，先与接入者确认。
