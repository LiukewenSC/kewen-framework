# Tasks

## 1. 种子数据扩展

- [x] 1.1 在 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 追加 `auth-rbac-security-web-menu-v1` 种子组：新增 2016–2034 `sys_menu_route` 行（组织机构管理、菜单路由、权限框架测试、表单页、工具类集成及组件例子补齐的天地图/表格/瀑布流）并绑定 `api_id`，验证每个 `component` 对应的 `kewen-web-admin/src/views` 文件存在
- [x] 1.2 在同一新种子组写入 `/menu/route`(id=190001)、`/menu/api`(id=190002) 的 `sys_menu_api` 根行，并按 path 子查询实际根行写入路由菜单 `api_id` 与 `sys_auth_menu` 的 `ROLE__1` 授权行（兼容已有库雪花 ID 根行），组末写入 `seed_state`（id=2，`seed_key='auth-rbac-security-web-menu-v1'`），验证所有插入均受新 `seed_key` 守卫且不修改旧种子组

## 2. 文档与验证

- [x] 2.1 更新 `sample/auth-rbac-security-boot-sample/README.md` 增加“与前端模板联调”说明（8083 端口、`VITE_API_TARGET` 代理、新增演示菜单、`--profile sso` 与 demo-saml/demo-oauth2、数据字典不在范围），验证文档中命令与配置项与实际一致
- [x] 2.2 运行 `scripts/check-sql-mysql.sh` 与真实 MySQL 初始化校验，验证新库/已有库重复执行幂等、旧种子删除后不复活、新种子组记录正确
- [x] 2.3 启动 sample（8083）以 `admin` 登录联调冒烟：验证 `/menu/route/tree`、`/menu/api/tree` 返回 200 且前端模板能看到组织机构/菜单路由/权限框架测试菜单，记录结果

## Workflow follow-up

- Archive the change after review and verification are complete, and sync delta specs into `openspec/specs/`.
