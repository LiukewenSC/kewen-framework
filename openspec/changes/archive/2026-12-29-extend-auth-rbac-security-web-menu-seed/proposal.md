# Proposal

## Why

`auth-rbac-security-boot-sample` 的前端路由菜单种子只挂载了首页、文档、组件示例、个人中心和会议室；`sys_menu_api` 也没有 `/menu/route`、`/menu/api` 的授权行。升级后的 `kewen-web-admin` 模板把组织机构管理、菜单工作台、权限测试页作为核心联调入口，而示例服务端口为 8083（前端旧代理固定 8080），导致模板启动后看不到对应菜单或被 403 拒绝。需要为模板联调补齐独立的增量种子组并在文档中约定联调方式。

## What Changes

- 在 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 追加独立种子组（新 `seed_key`，如 `auth-rbac-security-web-menu-v1`），不修改既有 `auth-rbac-security-demo-v1` 组：
  - 新增 `sys_menu_route` 行：组织机构管理（含部门管理/用户管理/角色管理）、菜单路由（路由菜单管理/API 菜单管理）、权限框架测试（数据范围/菜单权限/数据编辑）等，`component` 对齐 `kewen-web-admin/src/views` 下既有视图（`layout/publics` 包装、`organization/*`、`menu/*`、`test/*`），固定 ID 使用安全小区段避免 JS 精度丢失。
  - 为 `/menu/route`、`/menu/api` 写入固定 ID 的 `sys_menu_api` 根行（`auth_type=1`），并写入 `sys_auth_menu` 授权给 `ROLE__1`，使启动器跳过自动登记并为后续自动登记的子接口提供父权限继承。
  - 种子组按既有约定以 `seed_state` 守卫，重复初始化不重复插入，已删除/修改行不被复活或覆盖。
- 更新 `sample/auth-rbac-security-boot-sample/README.md`：说明与 `kewen-web-admin` 模板联调的端口（8083）、前端 `VITE_API_TARGET` 代理约定、新增演示菜单与账号可见范围，以及数据字典页面不在本次联调范围。

## Capabilities

### New Capabilities
（无）

### Modified Capabilities
- `sample/rbac-security-verification-demo`: 新增「模板联调菜单种子」要求：示例必须通过独立种子组提供组织机构/菜单管理/权限测试等前端路由菜单与 `/menu/route`、`/menu/api` 的 `ROLE__1` 授权，并保持幂等与不复活既有种子；文档必须说明与前端模板联调的端口与代理约定。

## Impact

- `kewen-framework/sample/auth-rbac-security-boot-sample/sql/sample.sql`
- `kewen-framework/sample/auth-rbac-security-boot-sample/README.md`
- `kewen-framework/openspec/specs/sample/rbac-security-verification-demo/spec.md`
- 不修改后端 Java 代码、数据库表结构、启动脚本与会话/登录契约。
