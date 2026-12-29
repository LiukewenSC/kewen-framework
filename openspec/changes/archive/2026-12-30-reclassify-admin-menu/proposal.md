# Proposal

## Why

前端模板联调示例的侧栏菜单当前平铺展示文档、组件例子、会议管理、权限框架测试、表单页与工具类集成，常用业务菜单不够突出；数据字典也需要提升为独立入口，便于联调时快速定位。

## What Changes

- 新增独立幂等种子组 `auth-rbac-security-web-menu-other-v1`：新增顶层“其它”菜单（`/other`），将文档、组件例子、会议管理、权限框架测试、表单页、工具类集成归入其下，并将数据字典（`/organization/dict`）提升为顶层菜单。
- 调整后顶层菜单顺序为：首页、组织机构管理、菜单路由、数据字典、其它；既有菜单 ID 与子节点关系保持不变，仅调整父节点。
- 同步更新示例 README 中的菜单顺序说明，并移除“数据字典管理页面不在联调范围”的过时描述。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `sample/rbac-security-verification-demo`: 模板联调菜单种子增加菜单分组与顺序要求，联调说明覆盖数据字典页面与最新菜单范围。

## Impact

- `sample/auth-rbac-security-boot-sample/sql/sample.sql`
- `sample/auth-rbac-security-boot-sample/README.md`
- 本地示例/联调库需要重新执行种子 SQL 或重建后生效
