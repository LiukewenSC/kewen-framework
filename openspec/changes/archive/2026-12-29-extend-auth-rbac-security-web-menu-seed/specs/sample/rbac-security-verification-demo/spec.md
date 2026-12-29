# Spec Delta

## ADDED Requirements

### Requirement: 模板联调菜单种子

示例 MUST 通过独立种子组（新 `seed_key`）提供前端模板联调菜单：新增 `sys_menu_route` 行覆盖组织机构管理（部门/用户/角色）、菜单路由（路由菜单/API 菜单）与权限框架测试页，并为 `/menu/route`、`/menu/api` 接口菜单根行向 `ROLE__1` 授权，使自动登记的子接口继承父权限；新种子组 MUST 幂等且不修改既有种子组。

#### Scenario: 新库初始化后模板菜单可用

- **WHEN** 在空库执行示例初始化并以 `admin` 登录前端模板
- **THEN** 侧栏出现组织机构管理、菜单路由与权限框架测试菜单
- **AND** 菜单管理页可成功读取路由菜单树与接口菜单树

#### Scenario: 自动登记子接口继承授权

- **WHEN** 应用启动自动登记 `/menu/route/tree`、`/menu/api/tree` 等子接口
- **THEN** `admin` 访问这些接口返回成功而不被 403 拒绝

#### Scenario: 增量初始化不复活旧种子

- **WHEN** 在已执行旧种子组的库上再次执行初始化
- **THEN** 新种子组的菜单行被补齐，旧种子组中被删除或修改的行保持不变

### Requirement: 前端模板联调说明

示例 README MUST 记录与 `kewen-web-admin` 模板联调的端口（8083）、前端 `VITE_API_TARGET` 代理约定、新增演示菜单范围，并说明数据字典管理页面不在本次联调范围。

#### Scenario: 按文档启动模板联调

- **WHEN** 开发者按 README 启动示例并把前端 `/api` 代理指向 `http://localhost:8083`
- **THEN** 可登录 `admin` 并通过模板访问组织机构、菜单管理与权限测试页面

#### Scenario: 覆盖边界标注

- **WHEN** 阅读 README
- **THEN** 文档标注数据字典页面不在本次联调范围及其后续归属
