# auth/rbac-data-dictionary Specification

## Purpose

定义 RBAC 数据字典能力：用可管理的字典定义为用户、部门、角色保存单值文本扩展信息；值读写删通过按目标类型选择的策略收口，以后可将某类对象的值迁到独立存储而无需改动业务接口。

## Requirements

### Requirement: 字典定义管理端点提供增删改查

`auth-rbac` SHALL 提供 `/rbac/dict` 字典定义管理端点：`GET /list`（支持可选 `type` 过滤）、`GET /page`、`POST /add`、`POST /update`、`POST /delete`。请求与响应 MUST 使用独立模型且 MUST NOT 直接暴露数据库实体；请求与响应 MUST 包含值类型、大小限制、选项、加密标记与默认值；新增 MUST 校验 `type`、`code`、`name` 非空；值类型仅允许 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN`，为空时默认 `TEXT`，其它值类型 MUST 被拒绝。

#### Scenario: 新增字典定义成功

- **WHEN** 管理员提交有效的 `type`、`code`、`name`、`valueType=TEXT`、`maxLength` 与 `defaultValue`
- **THEN** 返回成功
- **AND** 字典定义被持久化，包含主键、值类型与对应配置
- **AND** 响应包含值类型、大小限制、加密标记与默认值

#### Scenario: 新增 LIST 字典定义成功

- **WHEN** 管理员提交 `valueType=LIST` 与有序 `value`/`label` 选项
- **THEN** 返回成功
- **AND** 字典定义按提交顺序保存选项

#### Scenario: 按类型过滤定义列表

- **WHEN** 同时存在 USER 与 DEPT 类型定义且请求 `/rbac/dict/list?type=USER`
- **THEN** 仅返回 USER 类型的定义
- **AND** 响应不包含任何字典值数据

#### Scenario: 不支持的值类型被拒绝

- **WHEN** 新增定义提交的值类型不在 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN` 中
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

### Requirement: 字典定义的类型与编码唯一且建档后不可变

同一 `(type, code)` MUST 只允许存在一个字典定义，重复新增 MUST 被拒绝。`type`、`code` 与 `encrypted` 建档后 MUST 不可修改；修改接口可作用于 `name`、`remark`、大小限制、`options` 与 `defaultValue`，但持久化后的 `type`、`code` 与 `encrypted` MUST 与建档时一致。

#### Scenario: 重复类型与编码被拒绝

- **WHEN** 已存在 `type=USER, code=employee_no` 的定义时再次新增相同 `(type, code)`
- **THEN** 返回业务错误
- **AND** 原定义保持不变

#### Scenario: 修改名称与备注成功

- **WHEN** 对已有定义提交新的 `name` 与 `remark`
- **THEN** 返回成功
- **AND** 新名称与备注生效且 `type`、`code` 与 `encrypted` 保持原值

#### Scenario: 修改不改变类型与编码

- **WHEN** 调用方试图通过修改接口变更定义的 `type`、`code` 或 `encrypted`
- **THEN** 持久化记录的 `type`、`code` 与 `encrypted` 仍为建档值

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

字典定义 MUST 持久化于 `sys_dict_define`，除类型、编码、名称与备注外 MUST 保存值类型、大小限制、列表选项、加密标记与默认值；字典值 MUST 持久化于 `sys_dict_value`。值表 MUST 以 `(dict_id, target_id)` 唯一，表示同一目标在同一字典定义下至多一个值，目标 ID 可指代 `USER`、`DEPT`、`ROLE` 类型对象。无论值类型与是否加密，接口与值列均以字符串表达；加密时值列保存密文，存储列 MUST 足以容纳明文上限对应的密文。相同 `(dict_id, target_id)` 重复保存 MUST 覆盖原值而非新增第二行。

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

#### Scenario: 四种类型的值均以字符串存储

- **WHEN** 分别保存 TEXT、NUMBER、LIST 与 BOOLEAN 定义的值
- **THEN** 对应值列均保存字符串
- **AND** 读取返回的也是字符串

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

`/rbac/user/detail/list|page`、`/rbac/dept/detail/list|page`、`/rbac/role/detail/list|page` 的每个响应项 MUST 包含 `dicts` 映射，key 为字典 `code`，value 为该定义的有效字符串值：存在已保存值时返回已保存值，否则返回非空默认值；既无已保存值也无非空默认值的定义 MUST NOT 出现，其它类型的定义 MUST NOT 混入。轻量列表与分页响应 MUST NOT 新增字典字段；复用用户详情模型的部门成员列表与角色用户列表 MUST 同样返回 `dicts`。

#### Scenario: 用户详情返回 USER 类型扩展值

- **WHEN** 用户存在 USER 类型字典已保存值时查询 `/rbac/user/detail/list` 或 `/rbac/user/detail/page`
- **THEN** 该用户响应项的 `dicts` 包含对应 `code -> value`
- **AND** DEPT、ROLE 类型定义的值不出现在该 `dicts` 中

#### Scenario: 未设置值时返回默认值

- **WHEN** USER 类型定义配置了非空默认值但用户没有对应的已保存值
- **THEN** 该用户响应项的 `dicts` 包含 `code -> 默认值`
- **AND** 不产生该用户的字典值记录

#### Scenario: 未设置值的定义不出现

- **WHEN** 存在 USER 类型定义但目标用户没有对应值且默认值为空
- **THEN** 该定义不会出现在该用户的 `dicts` 映射中

#### Scenario: 默认值为空按无默认值处理

- **WHEN** 定义默认值为 `null` 或空白且目标对象没有已保存值
- **THEN** 该定义不会出现在目标对象的 `dicts` 映射中

#### Scenario: 部门与角色详情返回对应类型值

- **WHEN** 部门或角色存在对应类型的字典值或默认值
- **THEN** 部门详情与角色详情响应项的 `dicts` 分别包含 DEPT 或 ROLE 类型的有效值

#### Scenario: 轻量列表响应不新增字典字段

- **WHEN** 调用 `/rbac/user/list|page`、`/rbac/dept/list|page`、`/rbac/role/list|page`
- **THEN** 响应模型不包含 `dicts` 字段

#### Scenario: 成员列表中的用户详情携带字典值

- **WHEN** 调用 `/rbac/dept/user/list` 或 `/rbac/role/user/list`
- **THEN** 返回的每个用户项都包含其 USER 类型的有效 `dicts`

### Requirement: 当前用户可按编码读取本人 USER 字典值

`auth-rbac-security-spring-boot-starter` SHALL 提供 `GET ${cu.security.current-user-url:/currentUser}/dicts`，接受查询参数 `codes`（逗号分隔的字典编码）。端点 MUST 仅要求已登录、不挂 `@AuthMenu`（不要求 `/rbac/dict` 菜单权限），MUST 始终以登录态用户作为目标且 MUST NOT 接受客户端传入的用户或目标标识。响应 MUST 为 `code -> 有效字符串值` 的 `USER` 类型映射：已保存值优先、否则非空默认值，缺失或空白值不出现；加密定义 MUST 解密后返回明文，密钥缺失或解密失败 MUST 返回错误且不回退明文或空值；只读取并解密请求编码对应的定义，未请求定义 MUST NOT 被访问或解密。

#### Scenario: 已登录用户读取本人指定字典值

- **WHEN** 已登录用户调用 `GET /currentUser/dicts?codes=code1,code2`，且本人对应 USER 定义有有效值
- **THEN** 响应业务码为 200
- **AND** `data` 只包含请求编码中有有效值的 `code -> 明文值`
- **AND** 其它用户、其它类型与未请求编码的值不出现

#### Scenario: 缺失空白值与空编码处理

- **WHEN** 请求的编码不存在、未保存值且无默认值、值为空白，或 `codes` 为空或全部为空白
- **THEN** 对应编码不出现在 `data` 中，空编码请求返回空映射
- **AND** 不影响同请求中其它有效编码的返回

#### Scenario: 未登录与无管理菜单权限

- **WHEN** 未登录用户调用端点，或已登录但不拥有 `/rbac/dict` 菜单权限的用户调用端点
- **THEN** 未登录返回 401 语义
- **AND** 无 `/rbac/dict` 权限的已登录用户仍可读取本人请求的 USER 字典值，不返回 403

#### Scenario: 加密读取失败不回退

- **WHEN** 请求的加密字典定义密钥缺失、格式非法或密文无法解密
- **THEN** 端点返回业务错误
- **AND** 响应中不返回密文、替代明文或空值伪装成功

#### Scenario: 未请求的加密定义不被解密

- **WHEN** 请求只包含编码 A，而同一用户类型下存在损坏或依赖未配置密钥的加密编码 B
- **THEN** 端点只解析并解密编码 A 的定义
- **AND** 不因未请求编码 B 而失败

### Requirement: 新增业务对象时同事务写入字典值

用户、部门、角色的新增请求 MUST 接受可选 `dicts`（key 为字典 `code`，value 为字符串值）；提供 `dicts` 时 MUST 在新增主对象的同一事务内保存对应类型的值；`code` 不存在或属于其它类型 MUST 抛出业务错误并回滚主对象新增；值不符合定义校验规则 MUST 抛出业务错误并回滚主对象新增；值规范化后等于当前默认值 MUST 按未覆盖处理而不写入显式值；`dicts` 缺失时 MUST 正常新增主对象且不写值。

#### Scenario: 新增用户时写入字典值

- **WHEN** 调用 `/rbac/user/add` 携带 `dicts` 且 key 为有效的 USER 类型定义 `code`
- **THEN** 用户创建成功
- **AND** 对应字典值被保存

#### Scenario: 非法或跨类型编码使新增回滚

- **WHEN** 新增请求的 `dicts` 包含不存在的 `code` 或 DEPT、ROLE 类型的 `code`
- **THEN** 返回业务错误
- **AND** 主对象未被创建
- **AND** 没有写入任何字典值

#### Scenario: 值校验失败使新增回滚

- **WHEN** 新增请求的某个值不符合定义的类型、大小限制或选项要求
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

#### Scenario: 新增值等于默认值不写入显式值

- **WHEN** 新增请求的字典值经规范化后等于当前定义默认值
- **THEN** 主对象创建成功
- **AND** 该 `code` 不产生值记录
- **AND** 读取时仍返回该默认值

### Requirement: 修改业务对象时按需全量替换字典值

用户、部门、角色修改请求 MUST 接受可选 `dicts`。`dicts` 缺失或为 `null` MUST 保持已存值不变；传入映射（含空映射）时 MUST 按当前业务类型全量替换：出现的 `code` 经校验与规范化后保存或覆盖，未出现的已存 `code` 删除，值为 `null` 或空白的 `code` 视为清除；规范化后等于当前默认值的 `code` MUST 按未覆盖处理并清除已有显式值；未知或跨类型 `code`、不合法值 MUST 抛业务错误并回滚主对象修改；主对象修改与值替换 MUST 在同一事务内完成。

#### Scenario: 不传字典值保持原值

- **WHEN** 修改请求不携带 `dicts` 或 `dicts` 为 `null`
- **THEN** 该对象已有字典值保持不变

#### Scenario: 传入映射时全量替换

- **WHEN** 修改请求的 `dicts` 更新了一个已存 `code` 并省略了另一个已存 `code`
- **THEN** 出现的 `code` 值被更新
- **AND** 未出现的已存 `code` 被删除

#### Scenario: 空映射清空全部值

- **WHEN** 修改请求传入空的 `dicts` 映射
- **THEN** 该对象在当前业务类型下的全部显式字典值被删除
- **AND** 读取时按各定义默认值兜底

#### Scenario: 非法编码使修改回滚

- **WHEN** 修改请求的 `dicts` 包含未知或跨类型的 `code`
- **THEN** 返回业务错误
- **AND** 主对象修改与字典值变更全部回滚

#### Scenario: 值校验失败使修改回滚

- **WHEN** 修改请求的某个值不符合定义的类型、大小限制或选项要求
- **THEN** 返回业务错误
- **AND** 主对象修改与字典值变更全部回滚

#### Scenario: 清空值回退默认值

- **WHEN** 修改请求把已有显式值的字段提交为空字符串且定义存在非空默认值
- **THEN** 该字段的显式值记录被删除
- **AND** 之后读取返回该默认值

#### Scenario: 保存值等于默认值按未覆盖处理

- **WHEN** 修改请求中某个字段的值经规范化后等于当前默认值
- **THEN** 该字段已有显式值记录被删除
- **AND** 之后修改默认值会影响该对象的有效值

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

### Requirement: 字典定义的类型专属配置合法

新增字典定义时 MUST 按值类型校验专属配置：`TEXT` MUST 提供正整数 `maxLength`；`NUMBER` MUST 提供合法十进制 `maxValue`；`LIST` MUST 提供至少一个 `options` 项，每项包含非空且唯一的 `value` 与非空 `label` 并保持顺序；`BOOLEAN` MUST NOT 要求大小限制；`LIST` 与 `BOOLEAN` 的大小限制 MUST 被忽略或为空。`encrypted` 缺省为 `false`。非空 `defaultValue` MUST 通过当前类型、大小限制与选项校验并按值类型规范化；默认值可以为 `null` 或空白。

#### Scenario: TEXT 缺少或提交非法最大长度被拒绝

- **WHEN** 新增 `TEXT` 定义时未提供 `maxLength` 或其值不是正整数
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

#### Scenario: NUMBER 缺少或提交非法最大值被拒绝

- **WHEN** 新增 `NUMBER` 定义时未提供 `maxValue` 或其值不是合法十进制数
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

#### Scenario: LIST 选项非法被拒绝

- **WHEN** 新增 `LIST` 定义时选项为空、任一 `value` 或 `label` 为空白、或 `value` 重复
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

#### Scenario: 默认值不符合定义被拒绝

- **WHEN** 新增定义提交的 `defaultValue` 不符合该类型的格式、大小限制或 `LIST` 选项
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

#### Scenario: 默认值为空允许新增

- **WHEN** 新增合法定义时 `defaultValue` 为 `null` 或空白
- **THEN** 返回成功
- **AND** 定义不配置默认值

### Requirement: 定义修改只影响后续保存

修改字典定义时，`name`、`remark`、大小限制、`options` 与 `defaultValue` MUST 可更新；更新后的大小限制与选项只用于后续值保存，MUST NOT 回查或改写已存值。更新 MUST 保证默认值在更新后的类型、大小限制与选项下仍合法，否则 MUST 拒绝且不修改定义。移除 `LIST` 选项后，已保存的旧值 MUST 仍可读取并原样返回，之后再次保存该值 MUST 被校验拒绝。`type`、`code`、`encrypted` MUST NOT 被更新改变。

#### Scenario: 修改大小限制不清理旧值

- **WHEN** 将 TEXT 定义的 `maxLength` 调小，而某对象已保存超出新上限的值
- **THEN** 更新定义成功
- **AND** 该对象读取时仍返回原值
- **AND** 下次保存超过新上限的值被拒绝

#### Scenario: 修改选项不清理旧值

- **WHEN** 从 LIST 定义移除某选项值，而某对象已保存该值
- **THEN** 更新定义成功
- **AND** 该对象读取时仍返回原选项值
- **AND** 下次保存该值被拒绝

#### Scenario: 修改后默认值失效被拒绝

- **WHEN** 修改限制、选项或默认值后导致默认值不符合新的定义约束
- **THEN** 返回业务错误
- **AND** 原定义保持不变

#### Scenario: 同时调整约束与默认值成功

- **WHEN** 修改 LIST 定义移除旧默认选项并在同一请求中把默认值改为仍存在的选项值
- **THEN** 更新成功
- **AND** 新默认值生效

### Requirement: TEXT 与 BOOLEAN 值按定义校验

保存 TEXT 字典值时，保存前明文字符串长度 MUST 不超过定义的 `maxLength`；空白值按清除处理而不保存。保存 BOOLEAN 字典值时，值 MUST 严格等于 `true` 或 `false`；其它大小写、数字或近似写法 MUST 被拒绝。TEXT 长度按明文字符串计数且前后端计数方式一致，与落库密文长度无关。

#### Scenario: TEXT 超过最大明文长度被拒绝

- **WHEN** 保存的 TEXT 明文字符串长度超过定义 `maxLength`
- **THEN** 返回业务错误
- **AND** 原值保持不变

#### Scenario: TEXT 达到边界长度允许保存

- **WHEN** 保存的 TEXT 明文字符串长度等于定义 `maxLength`
- **THEN** 返回成功
- **AND** 值被保存

#### Scenario: BOOLEAN 非法字符串被拒绝

- **WHEN** 保存 BOOLEAN 值时提交 `TRUE`、`1`、`yes` 或其它非 `true`/`false` 字符串
- **THEN** 返回业务错误
- **AND** 原值保持不变

#### Scenario: BOOLEAN 合法值保存

- **WHEN** 保存 BOOLEAN 值时提交 `true` 或 `false`
- **THEN** 返回成功
- **AND** 读取返回同一字符串

### Requirement: NUMBER 值按十进制格式与最大值校验并规范化

保存 NUMBER 值 MUST 仅接受普通十进制写法：可选负号、整数部分与可选小数部分，不含空白、正号、千分位或科学计数法；数值 MUST 小于等于定义 `maxValue`，对负数无下限，`maxValue` 本身按十进制数值比较。保存前 MUST 规范化为普通十进制字符串：移除多余前导零与末尾小数零，零统一为 `0`，不输出指数形式；规范化后的字符串用于存储与默认值比较。默认值与 `maxValue` 同样 MUST 规范化。

#### Scenario: 数字边界与负数允许

- **WHEN** NUMBER 定义 `maxValue=100.5`，保存 `100.5`、`-20` 或 `0`
- **THEN** 返回成功

#### Scenario: 超过最大值被拒绝

- **WHEN** NUMBER 定义 `maxValue=100`，保存 `100.01` 或 `101`
- **THEN** 返回业务错误
- **AND** 原值保持不变

#### Scenario: 非法数字格式被拒绝

- **WHEN** 保存 NUMBER 值时提交 `1e3`、`1,000`、`+10`、` 10 `、`NaN` 等非法写法
- **THEN** 返回业务错误
- **AND** 原值保持不变

#### Scenario: 数字保存时规范化

- **WHEN** 保存 NUMBER 值 `0010.50` 或 `0.00`
- **THEN** 返回成功
- **AND** 读取与存储值为 `10.5` 或 `0`

#### Scenario: 规范化后等于默认值按未覆盖处理

- **WHEN** NUMBER 定义默认值为 `10`，保存值为 `010.0`
- **THEN** 两者规范化后相等
- **AND** 不保留显式值记录
- **AND** 读取返回 `10`

### Requirement: LIST 值必须匹配已配置选项

保存 LIST 字典值时，值 MUST 严格等于当前定义某个选项的 `value`；提交 `label`、已被移除的旧选项或未配置的值 MUST 被拒绝。读取值时接口仍返回选项 `value`，由调用方或前端结合定义中的 `options` 解析展示标签；找不到对应选项的旧值 MUST 原样返回而不报错。

#### Scenario: 保存合法选项值

- **WHEN** LIST 定义选项包含 `{value: "HIGH", label: "高级"}` 并保存 `HIGH`
- **THEN** 返回成功
- **AND** 读取返回 `HIGH`

#### Scenario: 提交标签或未知值被拒绝

- **WHEN** LIST 定义保存时提交 `高级` 或不在当前选项中的值
- **THEN** 返回业务错误
- **AND** 原值保持不变

#### Scenario: 已移除选项的旧值仍可读取

- **WHEN** 某对象已保存选项值 `LOW`，随后定义移除了 `LOW` 选项
- **THEN** 读取该对象时 `dicts` 仍包含 `LOW`
- **AND** 再次保存 `LOW` 被拒绝

### Requirement: 加密字典值与默认值经独立加密服务落库

字典定义 `encrypted=true` 时，字典值与定义默认值落库前 MUST 使用 AES-256 对称加密，读取时解密后返回明文；接口响应与管理界面 MUST 保持明文且不新增打码要求。加密能力 MUST 由独立、可替换的加密服务提供，字典校验与存储策略 MUST NOT 直接绑定具体加密实现；默认实现为 AES-256，宿主替换加密服务 Bean 后所有字典加解密 MUST 使用替换实现。密钥缺失、密文损坏或解密失败 MUST 报错且 MUST NOT 回退明文；默认值加密仅保护数据库存储，字典定义查询仍返回可读的默认值。

#### Scenario: 加密值落库为密文且读取为明文

- **WHEN** 对 `encrypted=true` 的 TEXT 定义保存合法明文并随后查询目标详情
- **THEN** 数据库值列中不是该明文
- **AND** 详情响应 `dicts` 返回原明文
- **AND** 解密由独立加密服务完成

#### Scenario: 加密默认值落库为密文且返回明文

- **WHEN** 创建 `encrypted=true` 且配置默认值的定义
- **THEN** 定义表默认值列为密文
- **AND** 定义查询响应中的默认值仍为可读明文
- **AND** 未配置值的对象读取 `dicts` 时得到该明文默认值

#### Scenario: 加密与大小限制同时生效

- **WHEN** 对 `encrypted=true` 的 TEXT 定义保存长度等于 `maxLength` 的明文
- **THEN** 校验以加密前明文长度为准并通过
- **AND** 密文可完整落库并解密回原明文

#### Scenario: 自定义策略接管时也不接触解密逻辑

- **WHEN** 宿主为某类型注册自定义存储策略且该类型定义启用加密
- **THEN** 存储策略写入与读出的仍是加密后的字符串
- **AND** 业务详情响应返回解密后的明文

#### Scenario: 替换加密服务实现

- **WHEN** 宿主提供自定义加密服务实现替换默认 AES 实现
- **THEN** 字典值与默认值的写入和读取都调用该实现
- **AND** 字典校验、存储策略与接口契约无需修改

#### Scenario: 密钥缺失或解密失败不回退明文

- **WHEN** 使用加密定义时缺少密钥或读取到无法解密的密文
- **THEN** 操作返回错误
- **AND** 响应中不返回密文或替代明文
