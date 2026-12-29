# Tasks

## 1. 菜单种子与说明

- [x] 1.1 在 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 追加独立种子组 `auth-rbac-security-web-menu-other-v1`，新增 `2036 其它` 菜单、将六个菜单归入“其它”并将 `2035 数据字典` 提升为顶层；在 `kf_dict_demo` 上执行并核对顶层与子节点顺序，二次执行幂等。
- [x] 1.2 更新 `sample/auth-rbac-security-boot-sample/README.md` 的模板联调菜单说明，记录最新顶层顺序、“其它”菜单内容与数据字典联调范围；重启示例后端并通过 `/currentUser/routeMenus` 核对菜单顺序。
