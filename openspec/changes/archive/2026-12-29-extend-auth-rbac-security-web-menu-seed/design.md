# Design

## Context

See `proposal.md` for motivation. `sample/auth-rbac-security-boot-sample/sql/sample.sql` 已使用 `seed_state` 种子组守卫（组 `auth-rbac-security-demo-v1`，`seed_state.id=1`），包含 15 条 `sys_menu_route`（2001–2015，首页/文档/组件例子及子页/个人中心/会议管理）与组织架构、会议室、权限演示相关的 `sys_menu_api` / `sys_auth_menu` 授权行。`auth-rbac` 的 `RbacMenuRouteController`（`/menu/route`）与 `RbacMenuApiController`（`/menu/api`）类上有 `@AuthMenu`，但种子中没有任何 `/menu/**` 行。

框架的 `MenuApiGeneratorProcessor` 在启动时扫描全部 `@AuthMenu` 端点，按 path 跳过已存在于 `sys_menu_api` 的记录；新方法路径按父路径找到已存在的父行后以父行 ID 作为 `parent_id` 批量入库（非根行默认基于父权限继承）。`sys_menu_route.api_id` 用于按接口授权过滤用户可见路由（`api_id` 为空表示所有登录用户可见）。

## Goals / Non-Goals

**Goals:**

- 新库初始化与已有库增量初始化都能补齐模板联调所需的菜单路由与 `/menu/*` 授权。
- 不改变既有种子组语义、不复活/覆盖人工修改过的旧种子行。
- 文档写清 8083 端口、前端 `VITE_API_TARGET` 代理约定与联调范围。

**Non-Goals:**

- 不修改 Java 代码、表结构、启动脚本或权限模型。
- 不改动旧种子组 `auth-rbac-security-demo-v1` 的任何行。
- 不覆盖数据字典页面或数据字典 API 授权。

## Decisions

### 1. 追加独立种子组 `auth-rbac-security-web-menu-v1`

- 在 `sample.sql` 末尾按既有模式追加一组 `INSERT IGNORE ... SELECT ... WHERE NOT EXISTS (SELECT 1 FROM seed_state WHERE seed_key = 'auth-rbac-security-web-menu-v1')` 语句，并在组末写入 `seed_state`（固定 id=2，`seed_key='auth-rbac-security-web-menu-v1'`）。
- 理由：旧组已被已有数据库记录在 `seed_state` 中，修改旧组既不会在已有库生效，也违反“后续新增种子必须使用新 seed_key”的约定。新组在新库与已有库上均可增量执行，且组内同样受守卫保护。
- 备选“直接改写旧组”被放弃：已有库无法补齐且会破坏幂等/不复活语义。

### 2. 路由菜单行固定 ID（2016 起）与 `api_id` 绑定

- 新增 `sys_menu_route` 行（component 对齐 `kewen-web-admin/src/views` 既有文件）：
  - 组织机构管理（2016，`/organization`，`layout/publics`，redirect `/organization/user`）；子项 部门管理（2017，`organization/Dept`，api_id=1818496367898750979）、用户管理（2018，`organization/User`，api_id=1818496367898750991）、角色管理（2019，`organization/Role`，api_id=1818496367898750985）。
  - 菜单路由（2020，`/menu-route`，`layout/publics`，redirect `/route`）；子项 路由菜单管理（2021，`/route`，`menu/RouteMenu`，api_id=190001）、API 菜单管理（2022，`/api`，`menu/ApiMenu`，api_id=190002）。
  - 权限框架测试（2023，`/test`，`layout/publics`，redirect `/test/datarange`，api_id=1825772501489168384）；子项 @DataRange（2024，`test/DataRange`）、@AuthMenu（2025，`test/AuthMenu`）、@AuthCheckDataOperation（2026，`test/AuthCheckDataOperation`）。
  - 表单页（2027，`/forms`，`layout/publics`，redirect `/forms/basic-form`）及子项 基础表单（2028，`forms/basicForm/index`）、分步表单（2029，`forms/stepForm/index`）、高级表单（2030，`forms/advancedForm/index`）。
  - 工具类集成（2031，`/tools`，`tools`）。
  - 组件例子（父 2003）补齐原模板的 天地图（2032，`demo/tianditu/index`）、表格（2033，`demo/table/index`）、瀑布流（2034，`demo/waterfall/index`）。
- 所有 ID 取 JS 安全整数范围内的小固定值，避免 JSON number 精度丢失；已有 2001–2015 与 2003 的 `/demo/*` 子项不重复、不修改。
- `api_id` 绑定使非 admin 账号不会因无权限看到组织/菜单管理菜单（与现有按权限过滤路由的行为一致）；`/test` 父项沿用旧 `routeMenu.json` 的 `api_id` 以保持演示语义。

### 3. `/menu/route` 与 `/menu/api` 根接口菜单授权

- 在 `sys_menu_api` 写入固定 ID 的根行：`190001` → `/menu/route`、名称「菜单路由相关接口」、`auth_type=1`；`190002` → `/menu/api`、名称「菜单路径相关接口」、`auth_type=1`。
- 根行先于路由菜单插入；`sys_menu_route` 的 `路由菜单管理/API菜单管理` 两行与 `sys_auth_menu` 的 `ROLE__1` 授权行（沿用现有 id 序列 8、9）都通过 `sys_menu_api.path` 在 SQL 内子查询实际根行 ID：新库命中本组写入的 190001/190002，已有库命中应用此前自动登记的雪花 ID 根行，保证增量场景下路由可见且菜单接口可访问。
- 应用启动时 `MenuApiGeneratorProcessor` 按 path 跳过这两行，并自动登记 `/menu/route/tree`、`/menu/api/tree`、`/menu/api/update` 等方法路径，其 `parent_id` 指向已存在的根行，默认继承父权限，因此 `admin` 可访问而无需额外授权；新登记行仍由启动器生成 ID，不在种子中写死。
- 备选“只写新增子端点授权”被放弃：子端点尚未在 DB 时 ID 不可预知，且每次重启可能变化；根行方案稳定且符合现有组织架构种子（`/rbac/*` 根行 + 子行继承）的模式。

### 4. README 联调说明

- 在 `sample/auth-rbac-security-boot-sample/README.md` 增加“与前端模板联调”小节：端口 8083、`kewen-web-admin` 使用 `VITE_API_TARGET`（默认 `http://localhost:8083`）代理 `/api`、`admin/123456` 可见的新增演示菜单、`--profile sso` 下 `demo-saml`/`demo-oauth2` 与前端 `.env.development` 对齐、数据字典页面不在本次联调范围。
- 不修改验证脚本的既有断言矩阵；新增菜单不影响 32 条只读判权用例。

## Risks / Trade-offs

- [新增路由/接口授权行影响现有 32 条判权断言或初始化 SQL 校验] → 新种子组只新增不影响既有断言的行；运行 `scripts/check-sql-mysql.sh` 与示例初始化校验确认通过。
- [已有库执行初始化时新组插入失败导致组状态不一致] → 整组语句均为 `INSERT IGNORE ... WHERE NOT EXISTS`，末尾才写 `seed_state`；失败重跑可补齐缺失行，与现有约定一致。
- [`sys_menu_route.api_id` 绑定错误导致某些账号看不到菜单或看到不该看的菜单] → 对照 `sample.sql` 既有 API 行 ID 与新增 190001/190002 核对；`admin` 可见全部新增菜单，`admin2`/`subordinate`/`outsider` 不显示无授权管理入口。
- [端口/代理约定与 sample 实际启动方式不一致] → README 同时给出默认配置与 `VITE_API_TARGET` 覆盖方式，前端实现默认 8083 但允许覆盖。

## Migration Plan

1. 在 `sample.sql` 追加新种子组与 `seed_state` 记录。
2. 更新 README 联调章节。
3. 执行 `scripts/db-init.sh --sample auth-rbac-security` 验证新库与已有库幂等（重复执行不翻倍、已删旧种子不复活）；运行 `scripts/check-sql-mysql.sh`。
4. 以 `--profile sso` 可选验证单点登录入口；默认 profile 验证 `admin` 登录后前端模板新增菜单可访问。
5. 回滚：删除新增种子组插入的行并删除 `seed_state` 中该 `seed_key` 记录即可；无表结构变更，也可 `--reset --yes` 重建。

## Open Questions

无。
