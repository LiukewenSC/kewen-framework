# auth-rbac-security-boot-sample

## 这是什么

`auth-rbac-security-spring-boot-starter` 的融合示例：**登录身份来自 RBAC 用户表，权限在登录时装载进会话**，菜单、数据范围、行级数据操作与部门继承四类判定全部按登录人计算。starter 的 README 里「当前没有单独使用本 starter 的示例」指的就是这个缺口。

依赖链由 starter 传递：

```
auth-rbac-security-spring-boot-starter
  +-- auth-rbac-spring-boot-starter       (RBAC 表、菜单/数据权限实现)
  +-- login-security-spring-boot-starter  (JSON 账密登录、会话、SSO)
  +-- dict-spring-boot-starter            (通用数据字典，经 auth-rbac-spring-boot-starter 传递)
```

本示例刻意**不声明** `SecurityUserDetailsService`、`AuthCurrentUserContextHolder` 或 `PasswordEncoder`：这三个 Bean 一旦由示例提供，starter 的默认实现就会按 `@ConditionalOnMissingBean` 让位，登录身份便不再参与判权。

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample auth-rbac-security                 # 幂等初始化独立 MySQL 库并启动
bash scripts/sample-run.sh --sample auth-rbac-security --reset --yes   # 清空重建后启动
bash scripts/sample-stop.sh --sample auth-rbac-security                # 停止
# Windows: scripts\sample-run.cmd --sample auth-rbac-security
```

打开 <http://localhost:8083/login.html>（默认数据库 `127.0.0.1:3306/kf_sample_auth_rbac_security`，配置在 `sample/config.properties`）。不需要本地 IDP。

- 本示例只使用 MySQL 8，不依赖任何嵌入式数据库；应用启动期不执行建表或种子 SQL。
- 端口 **8083**（8080/8081/8082 已被其它示例占用）。
- 请用打包后的 exec jar 启动（脚本已使用 `*-exec.jar`）。与 `auth-rbac-boot-sample` 一样，`mvn spring-boot:run` 在当前工程可能遇到权限实体的类路径扫描问题；`java -jar` 是验证过的方式。

## 演示账号

密码统一 `123456`，存的是 `{bcrypt}` 编码。

| 账号 | 部门 | 角色 | 用途 |
| --- | --- | --- | --- |
| `admin` | 根部门(1) | 超级管理员(角色 1，权限串 `ROLE__1`) | 菜单、数据操作全部放行；数据范围看到 1 行 |
| `admin2` | 总部(2) + 外部合作部(4) | 无 | 菜单与数据操作全部拒绝；数据范围允许但 0 行 |
| `subordinate` | 研发部(3，总部的子部门) | 无 | 只有部门继承端点放行 |
| `outsider` | 外部合作部(4，独立根) | 无 | 没有任何放行 |

部门层级：`1 根部门 -> 2 总部 -> 3 研发部`，`4 外部合作部` 是另一棵根。

## 判权矩阵

期望值来自 `sql/sample.sql`；`verify.sh` 与验证台页面内置同一张表。

| # | 调用 | admin | admin2 | subordinate | outsider | 判定的层 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | `GET /currentUser` | 200 | 200 | 200 | 200 | 登录态 |
| 2 | `GET /test/checkMenu` | 200 | 403 | 403 | 403 | 菜单（继承父授权） |
| 3 | `GET /test/checkMenuNone` | 403 | 403 | 403 | 403 | 菜单（无授权） |
| 4 | `GET /test/dataRange` | 200 / 1 行 | 200 / 0 行 | 200 / 0 行 | 200 / 0 行 | 数据范围 |
| 5 | `POST /test/dataEdit` | 200 | 403 | 403 | 403 | 行级数据操作 |
| 6 | `GET /deptInherit/rooms` | 403 | 403 | 200 | 403 | 部门继承 |

两点容易误读：

- 权限拒绝以 **HTTP 403 + 响应体 `code=403` + `errorType=AUTHORIZATION`** 交付；页面与脚本只看响应体，因此 HTTP 状态变化不影响验证台。
- 未登录访问 `/currentUser` 为 **HTTP 401 + `errorType=AUTHENTICATION`**，账号密码错误同样是 401，提示为“用户名或密码错误”。
- 第 4 行的 `200 / 0 行` 是「允许访问但看不到数据」，与第 2/3/5/6 行的拒绝不是一回事。

## 权限从哪来

| 数据 | 作用 |
| --- | --- |
| `sys_user` / `sys_user_credential` | 登录账号与 `{bcrypt}` 密码，`enabled=1` |
| `sys_user_role` / `sys_role` | `admin` -> 角色 1 -> 权限串 `ROLE__1` |
| `sys_user_dept` / `sys_dept` | 用户部门与上级链；`subordinate` 的上级链含总部，所以带出 `RELATIONDEPT__2` |
| `sys_auth_data` | `testrange` 槽位把业务 ID 1 授权给 `ROLE__1`；`testedit` 同理 |
| `sys_menu_api` / `sys_auth_menu` | 请求路径与授权行；`/test/checkMenu` 的 `auth_type=2` 继承父菜单 `/test` 的 `ROLE__1`；`/deptInherit/rooms` 显式 `auth_type=1` 并挂 `RELATIONDEPT__2` |

登录成功后，权限是**会话快照**：改库后需要重新登录才生效。

## 接口与页面

| 地址 | 用途 |
| --- | --- |
| `/login.html` | 登录页：账密表单 + 按配置动态渲染的单点登录入口 |
| `/` 或 `/index.html` | 验证台：当前身份、期望/实际/结果、一键测试、身份切换 |
| `GET /login/options` | 未认证可访问的登录方式清单 |
| `POST /login` | JSON 账密登录（`Content-Type` 必须是精确的 `application/json`） |
| `GET /currentUser` | starter 的当前用户端点，页面判定登录态的唯一来源 |
| `GET /test/dataRange` | 数据范围列表（`testrange` 槽位） |
| `GET /test/pageDataRange` | 数据范围分页版本（列表与计数各一条声明） |
| `POST /test/dataEdit` | 行级数据操作（`testedit` 槽位）；方法体不写数据 |
| `GET /test/checkMenu` | 菜单正例：继承父菜单授权 |
| `GET /test/checkMenuNone` | 菜单反例：没有任何授权行 |
| `GET /deptInherit/rooms` | 部门继承：只有总部的严格子孙放行 |
| `POST /logout` | 退出登录 |

验证台只发起只读请求和一条无副作用的数据操作调用；身份切换走真实的 `POST /logout` 与 `POST /login`。

## 验证

```bash
# 应用启动后
bash verify.sh
# 换地址：BASE=http://host:port bash verify.sh
```

脚本对四个账号逐条断言上表的 6 行用例，另加「admin 权限集合含 `ROLE__1` / 其它账号不含」的对照，共 32 条断言；任一失败以非零状态退出。

页面侧打开 <http://localhost:8083/>，切换身份即可看到同一张表的期望、实际与结论；「测试当前身份」会重跑当前账号的全部用例。

也可以直接看接口：

```bash
curl -s -X POST http://localhost:8083/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"123456"}' -c target/admin.cookie
curl -s -b target/admin.cookie http://localhost:8083/currentUser
curl -s -b target/admin.cookie 'http://localhost:8083/test/pageDataRange?page=1&size=10'
```

`Content-Type` 必须是精确的 `application/json`，带 charset 参数会被当成表单解析。

## 可选：单点登录

默认配置**不包含任何 SSO 客户端**，所以没有本地 IDP 也能启动；登录页显示「当前没有配置单点登录身份源」。

需要联调时使用独立配置档（先启动本地 IDP，默认 `http://localhost:9010`）：

```bash
bash scripts/sample-run.sh --sample auth-rbac-security --profile sso
# 需要后台运行可追加 --detach；脚本会先幂等初始化数据库，再启动应用并等待健康检查
```

- 配置在 [application-sso.yml](src/main/resources/application-sso.yml)，只有激活 `sso` profile 时才生效；需要本地 IDP（默认 `http://localhost:9010`）在线。
- OIDC 条目会在启动期拉取 `{issuer-uri}/.well-known/openid-configuration`，IDP 不在线时整个应用起不来；只联调 OAuth2 / SAML 时把 `demo-oidc` 注释掉。
- `client-id` / `client-secret` 是占位值（**不要把真实凭据提交进仓库**）。填入与 [login-boot-sample](../login-boot-sample/README.md) 相同的本地 IDP 客户端，或在 IDP 后台登记本示例的回调地址。
- 本示例默认端口 8083，而 login 示例登记的回调是 8080；直接复用那套客户端时，用 `--server.port=8080` 启动，或把 `http://localhost:8083/login/oauth2/code/{registrationId}` 登记到 IDP。
- 三类协议认证成功后都由同一个 `SecurityUserDetailsService` 按用户名落到本地 RBAC 账号：**SSO 只证明是谁，权限仍来自本系统**。本地已实测 OAuth2 完整往返（IDP 登录 -> 授权 -> 回调 -> `/currentUser` 为本地 `admin` 且权限为 RBAC 装载结果）。
- `verify.sh` 不覆盖 SSO；它需要外部 IDP 参与。

## 与前端模板联调

本示例默认端口为 `8083`，已为 `kewen-web-admin` 模板补齐独立种子组 `auth-rbac-security-web-menu-v1` 与菜单重排种子组 `auth-rbac-security-web-menu-other-v1`，最终侧栏顺序为：

- 首页
- 组织机构管理：部门管理 / 用户管理 / 角色管理（路由 `organization/*`）
- 菜单路由：路由菜单管理 / API 菜单管理（路由 `menu/*`）
- 数据字典
- 其它：文档、组件例子、会议管理、权限框架测试（`@DataRange` / `@AuthMenu` / `@AuthCheckDataOperation`）、表单页、工具类集成

种子同时为 `/menu/route`、`/menu/api` 写入固定 ID 根行并授权给 `ROLE__1`，启动时自动登记的子接口默认继承父权限，`admin` 登录后可直接访问菜单管理页。已有数据库重复执行初始化会增量补齐菜单种子组并将既有菜单调整到上述顺序，不影响其它种子组。

前端在 `kewen-web-admin` 中执行 `npm run dev` 即可；其 `/api` 代理目标通过 `VITE_API_TARGET` 配置，默认已对齐本示例 `http://localhost:8083`（并剥除 `/api` 前缀）。使用 `admin / 123456` 登录后可看到上述菜单。单点登录入口仍只在 `--profile sso` 启动时可用，前端 `.env.development` 中的 `demo-saml` / `demo-oauth2` 与本示例 `application-sso.yml` 一致。

## 数据与初始化

本示例使用独立 MySQL 数据库（默认 `kf_sample_auth_rbac_security`），由 `scripts/db-init.sh --sample auth-rbac-security` 外部初始化，应用启动期不执行任何 SQL。执行顺序：

1. [relation/dict/dict.sql](../../relation/dict/dict.sql)（通用数据字典 2 表）
2. [relation/auth-rbac/auth-rbac.sql](../../relation/auth-rbac/auth-rbac.sql)（RBAC 10 表 + 视图）
3. [relation/login-security/spring-session-mysql.sql](../../relation/login-security/spring-session-mysql.sql)（会话表）
4. [sql/schema.sql](sql/schema.sql)（示例业务表 `security_sample_business`、`security_sample_meeting_room` 与 `seed_state`）
5. [sql/sample.sql](sql/sample.sql)（幂等种子）

SQL 只面向 MySQL 8，表使用 `CREATE TABLE IF NOT EXISTS`，种子整份归入 `seed_state` 种子组 `auth-rbac-security-demo-v1`，以 `INSERT IGNORE` + 组守卫写入固定主键（`admin2` 的主键固定为 2）。`spring.session.jdbc.initialize-schema` 固定为 `never`，会话表由外部脚本唯一创建。

重复执行 `db-init` 不重复插入，也不覆盖人工修改或复活人工删除的种子行；干净重建使用 `db-init --sample auth-rbac-security --reset --yes`。SQL 校验由 `scripts/check-sql-mysql.sh` 在真实 MySQL 临时库上完成。

## 覆盖边界

| 能力 | 在哪 |
| --- | --- |
| 会议室业务（编辑 / 预约 / 主权限管理） | [auth-rbac-boot-sample](../auth-rbac-boot-sample/README.md) |
| 单点登录的完整联调 | 需要本地 IDP；本示例只提供可选配置与已验证的 OAuth2 往返 |
| 副作用证据 / 启动期声明校验 | 框架单测与 auth-core 示例 |
| 无凭证账号登录 | 不作为演示账号：`RbacSecurityUserDetailsService` 对无凭证用户不设置 `enabled`，`SecurityUser.isEnabled()` 拆箱会 NPE。已记录为框架待修项，不在本示例修 |
| `/currentUser` 的 `loginTime` | 装载器不写该字段，值为 null；页面不展示 |

## 相关文档

- [auth-rbac-security-spring-boot-starter](../../auth/auth-rbac-security-spring-boot-starter/README.md)
- [dict-spring-boot-starter](../../dict/dict-spring-boot-starter/README.md)
- [auth 总览](../../auth/README.md)
- [权限注解与权限编辑](../../auth/docs/annotations.md)
- [RBAC 模型与扩展](../../auth/docs/rbac-and-extension.md)
- [login-boot-sample](../login-boot-sample/README.md)
- [auth-rbac-boot-sample](../auth-rbac-boot-sample/README.md)
- [项目根 README](../../README.md)
