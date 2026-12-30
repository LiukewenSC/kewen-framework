# auth/rbac-data-dictionary Specification

## Purpose

定义 RBAC 数据字典能力：用可管理的字典定义为用户、部门、角色保存单值文本扩展信息；值读写删通过按目标类型选择的策略收口，以后可将某类对象的值迁到独立存储而无需改动业务接口。

## Requirements

### Requirement: 字典定义管理端点提供增删改查

`auth-rbac` SHALL 提供 `/rbac/dict` 字典定义管理端点：`GET /list`（支持可选 `type` 过滤）、`GET /page`、`POST /add`、`POST /update`、`POST /delete`。请求与响应 MUST 使用独立模型且 MUST NOT 直接暴露数据库实体；请求与响应 MUST 包含值类型、大小限制、选项、存储加密标记、展示加密标记、脱敏规则配置与默认值；新增 MUST 校验 `type`、`code`、`name` 非空；值类型仅允许 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN`，为空时默认 `TEXT`，其它值类型 MUST 被拒绝。

#### Scenario: 新增字典定义成功

- **WHEN** 管理员提交有效的 `type`、`code`、`name`、`valueType=TEXT`、`maxLength` 与 `defaultValue`
- **THEN** 返回成功
- **AND** 字典定义被持久化，包含主键、值类型与对应配置
- **AND** 响应包含值类型、大小限制、存储加密标记、展示加密标记、脱敏规则配置与默认值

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

### Requirement: 业务详情响应返回对象的字典值

`/rbac/user/detail/list|page`、`/rbac/dept/detail/list|page`、`/rbac/role/detail/list|page` 的每个响应项 MUST 包含 `dicts` 映射，key 为字典 `code`，value 为该定义的有效字符串值：存在已保存值时返回已保存值，否则返回非空默认值；开启展示加密的 USER 定义 MUST 返回生效值的脱敏形态（规则见展示加密相关要求），对管理员与目标用户本人一致；既无已保存值也无非空默认值的定义 MUST NOT 出现，其它类型的定义 MUST NOT 混入。轻量列表与分页响应 MUST NOT 新增字典字段；复用用户详情模型的部门成员列表与角色用户列表 MUST 同样返回 `dicts`。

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

#### Scenario: 展示加密用户字典返回脱敏值

- **WHEN** 用户存在开启展示加密的 USER 字典已保存值或非空默认值，并查询 `/rbac/user/detail/list|page`、`/rbac/dept/user/list` 或 `/rbac/role/user/list`
- **THEN** 该用户响应项的 `dicts` 中对应编码的值为生效值的脱敏形态
- **AND** 管理员与目标用户本人查询同一接口看到的都是脱敏值

### Requirement: 当前用户可按编码读取本人 USER 字典值

`auth-rbac-security-spring-boot-starter` SHALL 提供 `GET ${cu.security.current-user-url:/currentUser}/dicts`，接受查询参数 `codes`（逗号分隔的字典编码）。端点 MUST 仅要求已登录、不挂 `@AuthMenu`（不要求 `/rbac/dict` 菜单权限），MUST 始终以登录态用户作为目标且 MUST NOT 接受客户端传入的用户或目标标识。响应 MUST 为 `code -> 有效字符串值` 的 `USER` 类型映射：已保存值优先、否则非空默认值，缺失或空白值不出现；存储加密定义 MUST 解密后返回明文；展示加密定义 MUST 返回明文而不脱敏，本端点 MUST 是 USER 字典明文唯一出口；密钥缺失或解密失败 MUST 返回错误且不回退明文或空值；只读取并解密请求编码对应的定义，未请求定义 MUST NOT 被访问或解密。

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

#### Scenario: 展示加密定义经本人通道返回明文

- **WHEN** 已登录用户调用 `GET /currentUser/dicts` 请求开启展示加密的本人 USER 字典编码
- **THEN** `data` 返回该编码的未脱敏明文值
- **AND** 不会返回脱敏形态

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

用户、部门、角色修改请求 MUST 接受可选 `dicts`。`dicts` 缺失或为 `null` MUST 保持已存值不变；传入映射（含空映射）时 MUST 按当前业务类型全量替换：出现的 `code` 经校验与规范化后保存或覆盖，未出现的已存 `code` 删除，值为 `null` 或空白的 `code` 视为清除；规范化后等于当前默认值的 `code` MUST 按未覆盖处理并清除已有显式值；展示加密 USER 定义的提交值等于当前生效值脱敏形态时 MUST 视为未修改并保留原值，不校验不写入（详见脱敏值回写视为未修改要求）；未知或跨类型 `code`、不合法值 MUST 抛业务错误并回滚主对象修改；主对象修改与值替换 MUST 在同一事务内完成。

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

### Requirement: 展示加密仅适用于 USER 定义的 TEXT 与 NUMBER 值类型

字典定义新增 `displayEncrypted`（缺省 `false`）与 `maskConfig`（脱敏规则配置）。仅 `type=USER` 且值类型为 `TEXT` 或 `NUMBER` 的定义可开启展示加密；`type` 为 `DEPT`、`ROLE` 或值类型为 `LIST`、`BOOLEAN` 时开启 MUST 被拒绝。`displayEncrypted=true` 时 `maskConfig` MUST 非空且通过已注册规则校验；`displayEncrypted=false` 时 `maskConfig` MUST 归一化为 `null`。`displayEncrypted` 与 `maskConfig` 建档后可修改，关闭展示加密 MUST 同步清空 `maskConfig`。`displayEncrypted` 与 `storageEncrypted` 相互独立，可任意组合开启或关闭。

#### Scenario: USER 的 TEXT 与 NUMBER 定义可开启展示加密

- **WHEN** 管理员为 USER 类型的 TEXT 或 NUMBER 定义提交 `displayEncrypted=true` 与合法 `maskConfig`
- **THEN** 返回成功
- **AND** 定义响应包含 `displayEncrypted=true` 与对应 `maskConfig`

#### Scenario: 非 USER 类型开启展示加密被拒绝

- **WHEN** 对 DEPT 或 ROLE 类型定义提交 `displayEncrypted=true`
- **THEN** 返回业务错误
- **AND** 不产生或修改字典定义

#### Scenario: LIST 与 BOOLEAN 定义开启展示加密被拒绝

- **WHEN** 对 USER 类型的 LIST 或 BOOLEAN 定义提交 `displayEncrypted=true`
- **THEN** 返回业务错误
- **AND** 不产生或修改字典定义

#### Scenario: 开启展示加密缺少或提交非法 maskConfig 被拒绝

- **WHEN** 提交 `displayEncrypted=true` 但 `maskConfig` 为空或规则配置不合法
- **THEN** 返回业务错误
- **AND** 不产生或修改字典定义

#### Scenario: 关闭展示加密归一化清空脱敏规则

- **WHEN** 将已有定义的 `displayEncrypted` 修改为 `false`
- **THEN** 返回成功
- **AND** 持久化与响应中的 `maskConfig` 为 `null`

#### Scenario: 展示加密与存储加密相互独立

- **WHEN** 对 USER TEXT 定义分别提交仅 `storageEncrypted=true`、仅 `displayEncrypted=true` 或两者同时为 `true`
- **THEN** 三种组合均可成功保存
- **AND** 存储加密只影响落库形态，展示加密只影响非本人通道的响应形态

### Requirement: 详情读取对展示加密用户字典值统一脱敏

开启展示加密的 USER 字典定义在 `/rbac/user/detail/list|page`、`/rbac/dept/user/list` 与 `/rbac/role/user/list` 的 `dicts` 响应中 MUST 返回生效值（已保存值优先，否则非空默认值）的脱敏形态，脱敏 MUST 在处理存储加密解密之后进行；该行为对所有调用者一致，包括管理员与目标用户本人，MUST NOT 因菜单权限、数据权限或本人身份豁免。`/currentUser/dicts` MUST 保持返回未脱敏明文；字典定义查询接口的默认值 MUST 保持可读明文。未开启展示加密的定义 MUST 仍按原契约返回明文有效值。

#### Scenario: 已保存值在详情接口返回脱敏形态

- **WHEN** 用户存在开启展示加密的 USER 字典已保存值并查询任一用户详情响应接口
- **THEN** 该编码的 `dicts` 值为已保存值的脱敏形态
- **AND** 响应中不出现明文原值

#### Scenario: 默认值在详情接口返回脱敏形态

- **WHEN** 开启展示加密的 USER 定义配置了非空默认值且目标用户没有已保存值
- **THEN** 该编码的 `dicts` 值为默认值的脱敏形态
- **AND** 不产生该用户的字典值记录

#### Scenario: 管理员与本人查看详情均脱敏

- **WHEN** 拥有管理权限的管理员或目标用户本人查询 `/rbac/user/detail/list|page`
- **THEN** 展示加密编码的 `dicts` 值均为脱敏形态

#### Scenario: 存储加密与展示加密叠加

- **WHEN** USER 定义同时开启 `storageEncrypted` 与 `displayEncrypted`，且已保存值
- **THEN** 详情接口返回对解密后明文应用脱敏规则的结果
- **AND** `/currentUser/dicts` 返回解密后的未脱敏明文

#### Scenario: 管理端定义查询仍返回可读默认值

- **WHEN** 调用 `/rbac/dict/list` 或 `/rbac/dict/page` 查询开启展示加密的定义
- **THEN** 响应中的 `defaultValue` 为可读明文而非脱敏值

### Requirement: 脱敏值回写视为未修改

用户修改请求的 `dicts` 中，展示加密 USER 定义的提交值与当前生效值（已保存值解密后的明文，否则默认值）的脱敏形态相同时 MUST 视为未修改：不校验、不写入、不删除已有显式值；当前生效值来自默认值时 MUST 保持无显式值记录。该比较 MUST 在值校验与规范化之前执行，避免脱敏形态（如 NUMBER 含 `*`）触发校验错误。空白提交仍按清除处理，其它值按新明文校验、规范化与保存。回写保护 MUST 仅作用于修改路径，新增路径 MUST NOT 将等于默认值掩码的字面值判定为未修改。

#### Scenario: 回写已保存值的脱敏形态保留原值

- **WHEN** 用户已有展示加密字典值，修改请求提交的值等于当前生效值的脱敏形态
- **THEN** 修改成功
- **AND** 数据库中原显式值保持不变
- **AND** 后续详情读取仍返回原值的脱敏形态

#### Scenario: 回写默认值的脱敏形态不产生显式值

- **WHEN** 用户没有展示加密字典的显式值且存在默认值，修改请求提交的值等于默认值的脱敏形态
- **THEN** 修改成功
- **AND** 不为该编码产生显式值记录
- **AND** 之后修改默认值会影响该对象的有效值

#### Scenario: 提交新的明文值正常保存

- **WHEN** 修改请求对展示加密定义提交不等于当前脱敏形态的新明文值
- **THEN** 按现有规则校验并保存新值
- **AND** 后续详情读取返回新值的脱敏形态，`/currentUser/dicts` 返回新明文

#### Scenario: 空白提交仍清除显式值

- **WHEN** 修改请求对展示加密定义提交空白值
- **THEN** 已有显式值被删除并回退默认值兜底
- **AND** 不视为脱敏回写

#### Scenario: NUMBER 脱敏形态回写不触发数字校验错误

- **WHEN** 展示加密 NUMBER 定义当前生效值为 `12345` 且脱敏形态为 `12***`，修改请求提交 `12***`
- **THEN** 修改成功且原显式值保持不变
- **AND** 不返回数字格式业务错误

#### Scenario: 新增路径不启用回写保护

- **WHEN** 新增用户时提交的字面值恰好等于某展示加密默认值的脱敏形态且不等于默认值本身
- **THEN** 该字面值按新明文校验并保存为显式值
- **AND** 不被当作未修改跳过

### Requirement: RBAC 字典集成复用通用字典服务语义

`auth-rbac` 集成 MUST 依赖独立通用字典模块，并将定义管理、值校验、默认值兜底、存储策略分发、展示脱敏与回写保护委托通用字典服务；`/rbac/dict` 管理端点 MUST 接受通用字典开放类型规则（默认策略可处理任意非空类型），同时继续为 `USER`、`DEPT`、`ROLE` 注册展示加密策略。`(type, code)` 唯一、不可变字段、删除级联、值规范化与脱敏回写保护等通用契约 MUST 通过 RBAC 端点与业务接口继续生效。

#### Scenario: RBAC 管理端点接受开放类型定义

- **WHEN** 管理员通过 `/rbac/dict/add` 提交 `type=ORDER` 的合法定义
- **THEN** 定义创建成功并由通用默认策略读写 `sys_dict_value`

#### Scenario: 通用唯一性与不可变约束通过 RBAC 端点生效

- **WHEN** 已存在 `(type=USER, code=employee_no)` 定义，管理员再次新增相同组合或尝试修改其 `type`、`code`
- **THEN** 重复新增被拒绝且修改不改变不可变字段

#### Scenario: 删除定义级联清理值通过 RBAC 端点生效

- **WHEN** 管理员通过 `/rbac/dict/delete` 删除一个已有字典值的定义
- **THEN** 该定义及其全部值在同一事务内被清理

#### Scenario: RBAC 注册内置展示加密策略

- **WHEN** 管理员对 `USER` 的 `TEXT`/`NUMBER` 定义开启展示加密，或对 `DEPT`/`ROLE` 定义尝试开启展示加密
- **THEN** 前者通过通用脱敏策略校验并可生效
- **AND** 后者被拒绝且不产生或修改定义
