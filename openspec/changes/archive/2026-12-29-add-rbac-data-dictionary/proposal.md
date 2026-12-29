# Proposal

## Why

`auth-rbac` 的 `sys_user`、`sys_dept`、`sys_role` 只有固定字段，业务需要为这些对象保存额外的文本信息（如用户工号、部门成本中心等）时只能不断改表加列。需要一套由定义驱动的数据字典：扩展字段可配置管理，值按对象单值保存，业务接口直接进出，同时为以后把某类对象的值拆分到独立表保留唯一改动点——只新增一个策略实现即可。

## What Changes

- 新增两张表：`sys_dict_define`（`type` + `code` 唯一，字段名，值类型目前固定文本 `TEXT`）与 `sys_dict_value`（`dict_id` + `target_id` 唯一，`target_value` 文本）；DDL 追加到 `relation/auth-rbac/auth-rbac.sql`。
- 新增 `/rbac/dict` 字典定义管理接口（`list` / `page` / `add` / `update` / `delete`，标注 `@AuthMenu` / `@AuthMenuDoc`），使用独立请求/响应模型；`type` / `code` 建后不可修改，删除定义时事务内先清理值。
- 新增按 `type` 匹配的值存储 SPI 与分发服务：自定义策略优先、默认策略兜底读写 `sys_dict_value`；读、写、删统一收口，宿主新增一个实现即可接管某类型的值存储。不暴露值管理 Controller。
- 用户、部门、角色各自的新增与修改请求增加可选 `dicts: Map<code, value>`：新增时写入，修改时传了就按该类型全量替换（缺少的已存 code 删除），不传或 `null` 不动；未知 code 或类型不匹配抛业务异常并回滚主数据事务。
- `UserResp` / `DeptResp` / `RoleResp` 增加 `dicts: Map<String, String>`，批量装配避免 N+1；删除用户、部门、角色时一并删除其字典值。
- 更新相关 README 与表清单文档，并补充服务层、模型、端点与 SQL 校验测试。
- 非目标：多值、非文本值类型、值管理 Controller、`/currentUser` 返回字典值、租户隔离。

## Capabilities

### New Capabilities

- `auth/rbac-data-dictionary`: RBAC 数据字典的定义管理端点契约、定义表与值表的单值文本语义、按类型策略化的值存储 SPI，以及用户/部门/角色新增、修改、详情返回、删除联动清理的行为契约。

### Modified Capabilities

（无）

## Impact

- 代码：`auth/auth-rbac` 新增字典实体、MpService、策略与分发服务、定义管理控制器、请求响应模型，扩展 `RbacOrganizationService`、用户/部门/角色请求与详情响应；`auth/auth-rbac-spring-boot-starter` 的 `AuthRbacConfig` 注册默认策略与字典服务 Bean；既有用户/部门/角色相关测试同步更新。
- 接口：新增 `/rbac/dict/*` 定义管理端点；`/rbac/user/add|update`、`/rbac/dept/add|update`、`/rbac/role/add|update` 新增可选 `dicts`；`/rbac/user/detail/*`、`/rbac/dept/detail/*`、`/rbac/role/detail/*` 响应新增 `dicts`；删除端点内部追加字典值清理。`UserResp` 被 `/rbac/dept/user/list`、`/rbac/role/user/list` 复用，这两个端点也会带上 `dicts`。
- 数据：`relation/auth-rbac/auth-rbac.sql` 新增 `sys_dict_define`、`sys_dict_value` 两张表，不改既有表结构。
- 依赖：不新增第三方依赖。
- 文档：`relation/README.md`、`auth/docs/rbac-and-extension.md`、`auth/auth-rbac/README.md` 更新表数量与接口说明。
