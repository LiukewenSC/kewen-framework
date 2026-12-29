# auth/rbac-data-dictionary Specification

## Purpose

定义 RBAC 数据字典能力：用可管理的字典定义为用户、部门、角色保存单值文本扩展信息；值读写删通过按目标类型选择的策略收口，以后可将某类对象的值迁到独立存储而无需改动业务接口。

## Requirements

### Requirement: 字典定义管理端点提供增删改查

`auth-rbac` SHALL 提供 `/rbac/dict` 字典定义管理端点：`GET /list`（支持可选 `type` 过滤）、`GET /page`、`POST /add`、`POST /update`、`POST /delete`。请求与响应 MUST 使用独立模型且 MUST NOT 直接暴露数据库实体；新增 MUST 校验 `type`、`code`、`name` 非空；值类型目前仅支持 `TEXT`，其它值类型 MUST 被拒绝。

#### Scenario: 新增字典定义成功

- **WHEN** 管理员提交有效的 `type`、`code`、`name` 与 `TEXT` 值类型
- **THEN** 返回成功
- **AND** 字典定义被持久化，包含主键与值类型 `TEXT`

#### Scenario: 按类型过滤定义列表

- **WHEN** 同时存在 USER 与 DEPT 类型定义且请求 `/rbac/dict/list?type=USER`
- **THEN** 仅返回 USER 类型的定义
- **AND** 响应不包含任何字典值数据

#### Scenario: 不支持的值类型被拒绝

- **WHEN** 新增定义提交的值类型不是 `TEXT`
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

### Requirement: 字典定义的类型与编码唯一且建档后不可变

同一 `(type, code)` MUST 只允许存在一个字典定义，重复新增 MUST 被拒绝。`type` 与 `code` 建档后 MUST 不可修改，修改接口只作用于 `name` 与 `remark`，持久化后的 `type` 与 `code` MUST 与建档时一致。

#### Scenario: 重复类型与编码被拒绝

- **WHEN** 已存在 `type=USER, code=employee_no` 的定义时再次新增相同 `(type, code)`
- **THEN** 返回业务错误
- **AND** 原定义保持不变

#### Scenario: 修改名称与备注成功

- **WHEN** 对已有定义提交新的 `name` 与 `remark`
- **THEN** 返回成功
- **AND** 新名称与备注生效且 `type`、`code` 保持原值

#### Scenario: 修改不改变类型与编码

- **WHEN** 调用方试图通过修改接口变更定义的 `type` 或 `code`
- **THEN** 持久化记录的 `type` 与 `code` 仍为建档值

### Requirement: 删除字典定义时一并清理其值

删除字典定义 MUST 在同一事务内先删除该定义对应的全部字典值再删除定义本身；任一步失败 MUST 整体回滚。删除 MUST NOT 影响其它定义的值、字典定义或目标业务对象。

#### Scenario: 删除带值的定义清理其值

- **WHEN** 删除一个已有字典值的定义
- **THEN** 返回成功
- **AND** 该定义及其全部值记录都不存在
- **AND** 目标业务对象本身仍然存在

#### Scenario: 其它定义的值不受影响

- **WHEN** 删除字典定义 A
- **THEN** 其它字典定义及其值保持不变

### Requirement: 字典定义与值按单值文本持久化

字典定义 MUST 持久化于 `sys_dict_define`，字典值 MUST 持久化于 `sys_dict_value`；值表 MUST 以 `(dict_id, target_id)` 唯一，表示同一目标在同一字典定义下至多一个值，目标 ID 可指代 `USER`、`DEPT`、`ROLE` 类型对象，值以文本保存。相同 `(dict_id, target_id)` 重复保存 MUST 覆盖原值而非新增第二行。

#### Scenario: 同一目标在不同定义下分别存值

- **WHEN** 同一用户分别保存两个 USER 类型字典定义的值
- **THEN** 值表中产生两条记录，每个定义一条

#### Scenario: 重复保存覆盖原值

- **WHEN** 同一目标与同一字典定义再次保存新值
- **THEN** 该 `(dict_id, target_id)` 仍只有一条记录
- **AND** 值更新为新值

#### Scenario: 不同目标的值相互独立

- **WHEN** 两个用户分别保存同一字典定义的值
- **THEN** 每个用户各自拥有一条独立的值记录

### Requirement: 值读写删按目标类型策略分发

字典值的读取、保存与删除 MUST 经按字典定义 `type` 选择的策略执行：未注册自定义策略的类型 MUST 使用默认策略读写 `sys_dict_value`；为某类型注册自定义策略后，该类型的读、写、删 MUST 优先由该策略处理，其它类型仍使用默认策略；仅新增策略实现 MUST 即可将该类型值迁至其它存储，无需修改业务端点或定义管理接口。

#### Scenario: 默认策略处理三类值

- **WHEN** 未注册任何自定义策略
- **THEN** USER、DEPT、ROLE 类型值的读写删都落在 `sys_dict_value`

#### Scenario: 自定义 USER 策略接管

- **WHEN** 宿主为 USER 类型注册自定义策略实现
- **THEN** USER 类型值的读、写、删全部由自定义策略处理
- **AND** DEPT 与 ROLE 类型值仍由默认策略读写 `sys_dict_value`

#### Scenario: 迁移存储后业务契约不变

- **WHEN** USER 类型的值改由自定义策略写入独立存储
- **THEN** 用户新增、修改、详情与删除端点对 `dicts` 的进出语义保持不变

### Requirement: 业务详情响应返回对象的字典值

`/rbac/user/detail/list|page`、`/rbac/dept/detail/list|page`、`/rbac/role/detail/list|page` 的每个响应项 MUST 包含 `dicts` 映射，key 为字典 `code`，value 为文本值；`dicts` MUST 仅包含该对象在其业务类型（USER/DEPT/ROLE）下已保存的值，未保存值的定义 MUST NOT 出现，其它类型的定义 MUST NOT 混入。轻量列表与分页响应 MUST NOT 新增字典字段；复用用户详情模型的部门成员列表与角色用户列表 MUST 同样返回 `dicts`。

#### Scenario: 用户详情返回 USER 类型扩展值

- **WHEN** 用户存在 USER 类型字典值时查询 `/rbac/user/detail/list` 或 `/rbac/user/detail/page`
- **THEN** 该用户响应项的 `dicts` 包含对应 `code -> value`
- **AND** DEPT、ROLE 类型定义的值不出现在该 `dicts` 中

#### Scenario: 未设置值的定义不出现

- **WHEN** 存在 USER 类型定义但目标用户没有对应值
- **THEN** 该定义不会出现在该用户的 `dicts` 映射中

#### Scenario: 部门与角色详情返回对应类型值

- **WHEN** 部门或角色存在对应类型的字典值
- **THEN** 部门详情与角色详情响应项的 `dicts` 分别包含 DEPT 或 ROLE 类型的值

#### Scenario: 轻量列表响应不新增字典字段

- **WHEN** 调用 `/rbac/user/list|page`、`/rbac/dept/list|page`、`/rbac/role/list|page`
- **THEN** 响应模型不包含 `dicts` 字段

#### Scenario: 成员列表中的用户详情携带字典值

- **WHEN** 调用 `/rbac/dept/user/list` 或 `/rbac/role/user/list`
- **THEN** 返回的每个用户项都包含其 USER 类型的 `dicts`

### Requirement: 新增业务对象时同事务写入字典值

用户、部门、角色的新增请求 MUST 接受可选 `dicts`（key 为字典 `code`，value 为文本值）；提供 `dicts` 时 MUST 在新增主对象的同一事务内保存对应类型的值；`code` 不存在或属于其它类型 MUST 抛出业务错误并回滚主对象新增；`dicts` 缺失时 MUST 正常新增主对象且不写值。

#### Scenario: 新增用户时写入字典值

- **WHEN** 调用 `/rbac/user/add` 携带 `dicts` 且 key 为有效的 USER 类型定义 `code`
- **THEN** 用户创建成功
- **AND** 对应字典值被保存

#### Scenario: 非法或跨类型编码使新增回滚

- **WHEN** 新增请求的 `dicts` 包含不存在的 `code` 或 DEPT、ROLE 类型的 `code`
- **THEN** 返回业务错误
- **AND** 主对象未被创建
- **AND** 没有写入任何字典值

#### Scenario: 新增不带字典值正常成功

- **WHEN** 新增用户、部门或角色时不提供 `dicts`
- **THEN** 主对象创建成功
- **AND** 不产生该对象的字典值记录

#### Scenario: 新增时空白值不写入

- **WHEN** 新增请求的 `dicts` 中某个 `code` 的值为 `null` 或空白
- **THEN** 主对象创建成功
- **AND** 该 `code` 不产生值记录

### Requirement: 修改业务对象时按需全量替换字典值

用户、部门、角色修改请求 MUST 接受可选 `dicts`。`dicts` 缺失或为 `null` MUST 保持已存值不变；传入映射（含空映射）时 MUST 按当前业务类型全量替换：出现的 `code` 保存或覆盖，未出现的已存 `code` 删除，值为 `null` 或空白的 `code` 视为清除；未知或跨类型 `code` MUST 抛业务错误并回滚主对象修改；主对象修改与值替换 MUST 在同一事务内完成。

#### Scenario: 不传字典值保持原值

- **WHEN** 修改请求不携带 `dicts` 或 `dicts` 为 `null`
- **THEN** 该对象已有字典值保持不变

#### Scenario: 传入映射时全量替换

- **WHEN** 修改请求的 `dicts` 更新了一个已存 `code` 并省略了另一个已存 `code`
- **THEN** 出现的 `code` 值被更新
- **AND** 未出现的已存 `code` 被删除

#### Scenario: 空映射清空全部值

- **WHEN** 修改请求传入空的 `dicts` 映射
- **THEN** 该对象在当前业务类型下的全部字典值被删除

#### Scenario: 非法编码使修改回滚

- **WHEN** 修改请求的 `dicts` 包含未知或跨类型的 `code`
- **THEN** 返回业务错误
- **AND** 主对象修改与字典值变更全部回滚

### Requirement: 删除业务对象时一并删除其字典值

删除用户、部门或角色时 MUST 在同一事务内通过对应类型策略删除该对象的全部字典值；MUST NOT 删除其它目标的值或字典定义本身。删除被拒绝或失败时 MUST 回滚且字典值保持不变。

#### Scenario: 删除用户清理其字典值

- **WHEN** 删除一个存在字典值的用户
- **THEN** 该用户全部 USER 类型字典值被删除
- **AND** 其它用户的字典值与字典定义保持不变

#### Scenario: 删除部门与角色清理对应类型值

- **WHEN** 删除部门或角色且存在对应类型的字典值
- **THEN** 该对象的 DEPT 或 ROLE 类型字典值被删除

#### Scenario: 删除被拒绝时值保持不变

- **WHEN** 删除部门因存在子部门或成员被拒绝
- **THEN** 该部门及其字典值都保持不变

### Requirement: 定义管理端点自动登记并受菜单权限保护

`/rbac/dict` 定义管理端点 MUST 标注 `@AuthMenu` 并在启动时自动登记 API 菜单；路径前缀 `/rbac/dict` MUST 形成父菜单节点，子端点默认继承父路径权限；缺少 `/rbac/dict` 权限的用户调用 MUST 被拒绝且不修改定义或值。

#### Scenario: 启动后自动登记定义管理端点

- **WHEN** 使用字典能力的应用启动完成
- **THEN** API 菜单中存在 `/rbac/dict/list`、`/rbac/dict/page`、`/rbac/dict/add`、`/rbac/dict/update`、`/rbac/dict/delete`
- **AND** 其父节点为 `/rbac/dict` 且权限模式继承父权限

#### Scenario: 继承父权限调用

- **WHEN** 拥有 `/rbac/dict` 权限的用户调用定义管理端点
- **THEN** 请求通过权限校验并执行定义管理操作

#### Scenario: 无权限调用被拒绝

- **WHEN** 已登录但缺少 `/rbac/dict` 权限的用户调用定义管理端点
- **THEN** 请求返回权限拒绝
- **AND** 字典定义与值保持不变
