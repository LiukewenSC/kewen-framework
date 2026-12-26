# auth-rbac

`auth-rbac` 是权限框架的默认 RBAC 实现：用户、部门、角色、菜单 API、菜单路由与权限数据的持久层、组合服务和管理端点都在这里。它是库模块，不负责自动装配；实际接入用 [auth-rbac-spring-boot-starter](../auth-rbac-spring-boot-starter/README.md)。

## 包结构

| 包 | 职责 |
| --- | --- |
| `composite` | 用户权限与菜单权限的组合服务接口：`SysUserComposite`、`SysAuthMenuComposite`、`AuthMenuStore` |
| `composite.impl` | 默认实现：`SysUserCompositeImpl`、`DefaultSysAuthMenuComposite`、`MemoryExpiredAuthMenuStore` |
| `composite.mapper` | 用户-角色-部门联合查询 `SysUserUnionCompositeMapper` |
| `composite.model` | 权限实体与权限体：`User`、`Role`、`Dept`、`ParentDept`、`DeptRole`、`SimpleAuthObject`、`UserAuthInfo` |
| `mp` | MyBatis-Plus 的实体、Mapper、Service：`sys_user*`、`sys_role`、`sys_dept`、`sys_auth_data`、`sys_auth_menu`、`sys_menu_api`、`sys_menu_route` |
| `controller` | RBAC 管理端点：用户、角色、部门、菜单 API、菜单路由、当前用户路由与改密 |
| `extension` | `RbacCurrentUserService`、`RbacMenuApiService` 等对 core 接缝的实现 |
| `model` | 请求/响应模型、菜单类型常量、`UserAuthObject` |
| `RbacAnnotationAuthHandler` | 菜单权限的默认处理器，只实现 `AuthMenuHandler` |

## 默认 Bean

| Bean | 实现 | 说明 |
| --- | --- | --- |
| `SysUserComposite` | `SysUserCompositeImpl` | 按用户名装载用户、凭证与权限体；`listAncestorDepts` 展开严格上级链 |
| `SysAuthMenuComposite` | `DefaultSysAuthMenuComposite` | 菜单鉴权、菜单树、路由树、菜单权限编辑 |
| `AuthMenuStore` | `MemoryExpiredAuthMenuStore` | `cu.auth.cache-auth=true` 时的内存缓存，10 分钟过期 |
| `AuthMenuHandler` | `RbacAnnotationAuthHandler` | 菜单鉴权；使用方声明同类型 Bean 时让位 |
| `AuthDataAdaptor` | `auth-core` 的 `AuthDataAdaptor` | 由 `auth-rbac-spring-boot-starter` 用 `AuthDataHandler` 组装 |
| `RbacCurrentUserService` | `auth-rbac` 自带 | 当前用户、改密等扩展服务 |
| `RbacMenuApiService` | `auth-rbac` 自带 | 菜单 API 的持久化实现 |
| `RbacOrganizationService` | `auth-rbac` 自带 | 用户-部门、角色-用户关联维护，列表关联摘要，部门层级与删除守卫 |

`auth-rbac` 不提供 `AuthCurrentUserContextHolder`，也不提供 `PasswordEncoder`。只用本模块时这两个 Bean 需要使用方自己声明；接 Spring Security 登录态时由 [auth-rbac-security-spring-boot-starter](../auth-rbac-security-spring-boot-starter/README.md) 提供默认实现。

## 管理端点

| 路径 | 用途 |
| --- | --- |
| `/rbac/user/list`、`/rbac/user/page` | 用户列表与分页（保持原始轻量实体响应，不查询关联摘要） |
| `/rbac/user/detail/list`、`/rbac/user/detail/page` | 用户详情列表与分页（附带所属部门与角色摘要） |
| `/rbac/user/add`、`update`、`delete` | 新增（必须携带主要部门与可选兼任部门）、修改基础资料、删除（清理关联） |
| `/rbac/user/dept/list` | 查询用户所属部门（主要部门排在首位） |
| `/rbac/user/dept/save` | 全量保存用户部门归属：一个主要部门 + 可选兼任部门 |
| `/rbac/role/list`、`/rbac/role/page` | 角色列表与分页（保持原始轻量实体响应，不查询关联用户数） |
| `/rbac/role/detail/list`、`/rbac/role/detail/page` | 角色详情列表与分页（附带关联用户数） |
| `/rbac/role/add`、`update`、`delete` | 新增、修改、删除（清理用户关联） |
| `/rbac/role/user/list` | 查询角色关联用户（含部门摘要） |
| `/rbac/role/user/save` | 全量保存角色关联用户 |
| `/rbac/dept/list`、`/rbac/dept/page` | 部门列表与分页（保持原始轻量实体响应，不查询直属成员数） |
| `/rbac/dept/detail/list`、`/rbac/dept/detail/page` | 部门详情列表与分页（附带直属成员数） |
| `/rbac/dept/add`、`update`、`delete` | 新增、修改（上级校验、禁止成环、仅允许一个根部门）、删除（有子部门或成员时拒绝） |
| `/rbac/dept/user/list` | 查询部门直属成员（含部门摘要） |
| `/menu/api/tree` | API 菜单树（含权限） |
| `/menu/api/update` | 更新菜单名称、备注、权限类型、父节点与权限；请求路径不可改 |
| `/menu/route/tree` | 前端路由树 |
| `/currentUser/routeMenus` | 当前用户可见的路由树 |
| `/currentUser/updatePassword` | 修改当前用户密码 |

`GET /currentUser` 由 `auth-rbac-security-spring-boot-starter` 的 `RbacCurrentUserEndpoint` 提供，不在本模块。

## 数据表

依赖 [relation/auth-rbac/auth-rbac.sql](../../relation/auth-rbac/auth-rbac.sql) 的 10 张表；表关系、权限串编码与部门继承语义见 [auth/docs/rbac-and-extension.md](../docs/rbac-and-extension.md)。

用户-部门与角色-用户关联通过 `RbacOrganizationService` 维护：如果用户有部门归属，则必须至少关联一个部门，且有且只有一个主要部门（`is_primary=1`）；两类关联保存均为事务内去重全量替换。删除用户或角色会清理对应关联行；删除部门前校验子部门与直属成员，修改部门上级时禁止自引用与成环。

## 替换点

- 接自己的用户中心：实现 `SysUserComposite` 并声明为 Bean。
- 换菜单实现或缓存：实现 `SysAuthMenuComposite` 或 `AuthMenuStore`。
- 换菜单鉴权：实现 `AuthMenuHandler`；`RbacAnnotationAuthHandler` 会在使用方已提供时让位。
- 换数据权限存储：实现 `AuthDataHandler`；默认 `JdbcAuthDataHandler` 会在使用方已提供时让位。
- 自定义权限维度（岗位等）：见 [auth/docs/rbac-and-extension.md](../docs/rbac-and-extension.md#新增一个权限维度以岗位为例)。

## 相关文档

- [auth 总览](../README.md)
- [RBAC 模型与扩展](../docs/rbac-and-extension.md)
- [权限注解与权限编辑](../docs/annotations.md)
- [auth-rbac-spring-boot-starter](../auth-rbac-spring-boot-starter/README.md)
- [auth-rbac-security-spring-boot-starter](../auth-rbac-security-spring-boot-starter/README.md)
- [auth-rbac 会议室示例](../../sample/auth-rbac-boot-sample/README.md)
