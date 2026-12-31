# dict/data-dictionary Specification

## Purpose

定义可独立于认证与 RBAC 使用的通用数据字典能力：以可管理定义约束任意业务对象类型的单值文本扩展信息，并提供值校验、默认值兜底、存储与展示策略扩展、加解密及独立交付边界。

## Requirements

### Requirement: 字典模块可独立于认证体系交付与使用

`dict-core` SHALL 不依赖任何认证或 RBAC 模块；`dict-spring-boot-starter` MUST 仅提供自动装配与持久层扫描，MUST NOT 注册任何字典管理 Controller 或 HTTP 端点。独立应用 MUST 能在不引入认证模块的情况下装配字典服务，并在自有 Controller 或业务 Service 中调用定义与值服务。

#### Scenario: 独立应用无需认证模块启动

- **WHEN** 应用只引入基础能力、持久层与 `dict-spring-boot-starter`，不引入任何 auth 模块
- **THEN** 应用上下文正常启动
- **AND** 字典定义服务与值服务可被注入使用

#### Scenario: starter 不暴露管理端点

- **WHEN** 应用引入 `dict-spring-boot-starter` 且宿主未声明自己的字典 Controller
- **THEN** 应用不存在自动注册的字典定义管理 HTTP 路由

#### Scenario: 宿主自有接口调用字典服务

- **WHEN** 宿主 Controller 调用字典定义服务新增定义，再调用值服务为任意对象保存并读取值
- **THEN** 操作成功且不要求存在认证上下文或菜单权限

### Requirement: 字典类型开放且由默认策略兜底

字典 `type` SHALL 为任意非空字符串，通用内核 MUST NOT 将 `USER`、`DEPT`、`ROLE` 设为内置专用类型。未注册自定义策略的非空类型 MUST 由默认策略读写 `sys_dict_value`；宿主注册支持某类型的自定义存储策略后，该类型的读、写、删 MUST 优先由该策略处理，其它类型仍使用默认策略。

#### Scenario: 任意类型无需登记即可使用

- **WHEN** 宿主新增 `type=ORDER` 的合法字典定义并为对象保存合法值
- **THEN** 定义与值均成功持久化
- **AND** 值落在 `sys_dict_value`

#### Scenario: 自定义策略接管指定类型

- **WHEN** 宿主为 `ORDER` 类型注册自定义存储策略
- **THEN** `ORDER` 类型的值读取、保存与删除全部由该策略处理
- **AND** 其它未注册类型仍由默认策略读写 `sys_dict_value`

#### Scenario: 空白类型被拒绝

- **WHEN** 新增定义时 `type` 为空白字符串
- **THEN** 返回业务错误
- **AND** 不产生字典定义记录

#### Scenario: 删除按类型分发到存储策略

- **WHEN** 删除某类型定义或删除某类型目标对象
- **THEN** 对应值通过该类型的存储策略清理
- **AND** 其它类型及其它目标的值不受影响

### Requirement: 定义服务提供增删改查与新增校验

字典定义管理服务 SHALL 提供列表、分页、新增、修改与删除能力。列表与分页 MUST 支持可选 `type` 过滤、按定义 ID 升序且不返回字典值；新增 MUST 校验 `type`、`code`、`name` 非空并拒绝重复的 `(type, code)`；值类型仅允许 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN`，为空时默认 `TEXT`；持久化与响应 MUST 包含值类型、大小限制、选项、存储加密标记、展示加密标记、脱敏规则配置与默认值，且 MUST NOT 直接暴露持久化实体。

#### Scenario: 新增定义成功

- **WHEN** 调用方提交有效的 `type`、`code`、`name`、`valueType=TEXT`、`maxLength` 与合法 `defaultValue`
- **THEN** 定义被持久化并返回成功
- **AND** 查询结果包含值类型、大小限制、加密标记、脱敏配置与默认值

#### Scenario: 新增 LIST 定义保持选项顺序

- **WHEN** 调用方提交 `valueType=LIST` 与有序 `value`/`label` 选项
- **THEN** 定义按提交顺序保存与返回选项

#### Scenario: 重复类型与编码被拒绝

- **WHEN** 已存在 `(type=ORDER, code=channel)` 的定义时再次新增相同组合
- **THEN** 返回业务错误且原定义保持不变

#### Scenario: 不支持的值类型被拒绝

- **WHEN** 新增定义提交的值类型不在 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN` 中
- **THEN** 返回业务错误且不产生定义记录

#### Scenario: 列表与分页按类型过滤且不返回值

- **WHEN** 同时存在 `ORDER` 与 `PRODUCT` 类型定义并请求 `type=ORDER` 的列表或分页
- **THEN** 仅返回 `ORDER` 类型定义
- **AND** 响应不包含字典值数据

### Requirement: 定义关键字段建档后不可变

字典定义的 `type`、`code` 与 `storageEncrypted` 建档后 MUST 不可修改；修改能力 MUST 仅作用于 `name`、`remark`、大小限制、`options`、`defaultValue`、`displayEncrypted` 与 `maskConfig`；调用方尝试提交不可变字段时，持久化结果 MUST 保持建档值。

#### Scenario: 修改名称、备注与默认值成功

- **WHEN** 对已有定义提交新的 `name`、`remark` 与合法 `defaultValue`
- **THEN** 修改成功且新值生效
- **AND** `type`、`code`、`storageEncrypted` 保持原值

#### Scenario: 提交不可变字段不生效

- **WHEN** 修改请求试图变更已有定义的 `type`、`code` 或 `storageEncrypted`
- **THEN** 持久化记录中对应字段仍为建档值

### Requirement: 字典定义的类型专属配置合法

新增定义时 MUST 按值类型校验配置：`TEXT` 必须提供正整数 `maxLength`；`NUMBER` 必须提供合法十进制 `maxValue`；`LIST` 必须提供至少一个选项，每项 `value` 与 `label` 非空且 `value` 唯一并保持顺序；`BOOLEAN` 不要求大小限制；`LIST` 与 `BOOLEAN` 的大小限制 MUST 被忽略或为空。`storageEncrypted` 与 `displayEncrypted` 缺省均为 `false`。非空 `defaultValue` MUST 通过当前类型约束校验与规范化，`null` 或空白允许且按未配置处理。

#### Scenario: TEXT 缺少最大长度被拒绝

- **WHEN** 新增 `TEXT` 定义时未提供 `maxLength` 或其值不是正整数
- **THEN** 返回业务错误且不产生定义记录

#### Scenario: NUMBER 最大值非法被拒绝

- **WHEN** 新增 `NUMBER` 定义时未提供 `maxValue` 或其值不是合法十进制数
- **THEN** 返回业务错误且不产生定义记录

#### Scenario: LIST 选项非法被拒绝

- **WHEN** 新增 `LIST` 定义时选项为空、`value` 或 `label` 为空白、或 `value` 重复
- **THEN** 返回业务错误且不产生定义记录

#### Scenario: 默认值不符合约束被拒绝

- **WHEN** 新增定义的 `defaultValue` 不符合该类型的格式、大小限制或 `LIST` 选项
- **THEN** 返回业务错误且不产生定义记录

### Requirement: 定义修改只影响后续保存与读取

修改定义 MUST 只更新定义配置，MUST NOT 回查或改写已存值。更新后的大小限制与选项只用于后续值保存；被移除的 `LIST` 选项或调小的长度上限不得使旧值读取报错；默认值在更新后的约束下必须仍合法，否则整次修改 MUST 被拒绝；修改展示加密配置 MUST 在后续读取时生效而无需改写已存值。

#### Scenario: 调小长度限制不清理旧值

- **WHEN** 将 `TEXT` 定义的 `maxLength` 调小，而目标已保存超出新上限的值
- **THEN** 修改定义成功且旧值仍原样读取
- **AND** 之后保存超过新上限的值被拒绝

#### Scenario: 移除选项不清理旧值

- **WHEN** 从 `LIST` 定义移除某选项，而目标已保存该选项值
- **THEN** 修改定义成功且旧值仍可读取
- **AND** 再次保存该旧选项被拒绝

#### Scenario: 修改导致默认值失效被拒绝

- **WHEN** 修改限制、选项或默认值后导致默认值不符合新约束
- **THEN** 返回业务错误且原定义保持不变

#### Scenario: 切换展示加密无需改写已存值

- **WHEN** 对已有定义开启或关闭 `displayEncrypted` 并提交合法配置
- **THEN** 修改成功且已存值记录不被改写
- **AND** 后续读取按新配置返回脱敏值或原值

### Requirement: 删除字典定义时一并清理其值

删除字典定义 MUST 在同一事务内先通过该定义类型的存储策略删除其全部值，再删除定义本身；任一步失败 MUST 整体回滚。删除 MUST NOT 影响其它定义及其值或目标业务对象本身。

#### Scenario: 删除带值的定义清理其值

- **WHEN** 删除一个已有字典值的定义
- **THEN** 该定义及其全部值记录都不存在，其它定义的值保持不变
- **AND** 目标业务对象本身仍然存在

### Requirement: 字典定义与值按单值文本持久化

字典定义 MUST 持久化于 `sys_dict_define`，值 MUST 持久化于 `sys_dict_value`。值表 MUST 以 `(dict_id, target_id)` 唯一，表示同一目标在同一字典定义下至多一个值；`target_id` 可指代宿主任意业务对象。接口与值列 MUST 以字符串表达，存储加密时值列保存密文；相同 `(dict_id, target_id)` 重复保存 MUST 覆盖原值而非新增第二行。

#### Scenario: 同一目标在不同定义下分别存值

- **WHEN** 同一目标对象分别保存两个类型定义的合法值
- **THEN** 值表中产生两条记录，每个定义一条

#### Scenario: 重复保存覆盖原值

- **WHEN** 同一目标与同一字典定义再次保存新值
- **THEN** 该 `(dict_id, target_id)` 仍只有一条记录且值更新为新值

#### Scenario: 四种值类型均以字符串存储

- **WHEN** 分别保存 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN` 定义的值
- **THEN** 对应值列保存字符串且读取返回字符串

### Requirement: TEXT 与 BOOLEAN 值按定义校验

保存 `TEXT` 值时 MUST 按保存前明文字符串长度校验不超过 `maxLength`，空白值 MUST 按清除处理而不保存；保存 `BOOLEAN` 值时 MUST 严格等于 `true` 或 `false`，其它大小写、数字或近似写法 MUST 被拒绝。

#### Scenario: TEXT 超过最大长度被拒绝

- **WHEN** 保存的 `TEXT` 明文长度超过定义 `maxLength`
- **THEN** 返回业务错误且原值保持不变

#### Scenario: TEXT 达到边界长度允许保存

- **WHEN** 保存的 `TEXT` 明文长度等于定义 `maxLength`
- **THEN** 保存成功

#### Scenario: BOOLEAN 非法字符串被拒绝

- **WHEN** 保存 `BOOLEAN` 值时提交 `TRUE`、`1`、`yes` 或其它非 `true`/`false` 字符串
- **THEN** 返回业务错误且原值保持不变

#### Scenario: BOOLEAN 合法值保存

- **WHEN** 保存 `BOOLEAN` 值为 `true` 或 `false`
- **THEN** 保存成功且读取返回同一字符串

### Requirement: NUMBER 值按十进制格式与最大值校验并规范化

保存 `NUMBER` 值 MUST 仅接受普通十进制写法：可选负号、整数部分与可选小数部分，不含空白、正号、千分位或科学计数法；数值 MUST 小于等于定义 `maxValue`，对负数无下限，`maxValue` 与默认值按十进制数值比较并规范化。保存前 MUST 规范化为普通十进制字符串：移除多余前导零与末尾小数零，零统一为 `0`，不输出指数形式。

#### Scenario: 数字边界与负数允许

- **WHEN** `NUMBER` 定义 `maxValue=100.5`，保存 `100.5`、`-20` 或 `0`
- **THEN** 保存成功

#### Scenario: 超过最大值被拒绝

- **WHEN** `NUMBER` 定义 `maxValue=100`，保存 `100.01` 或 `101`
- **THEN** 返回业务错误且原值保持不变

#### Scenario: 非法数字格式被拒绝

- **WHEN** 保存 `NUMBER` 值时提交 `1e3`、`1,000`、`+10`、` 10 `、`NaN` 等非法写法
- **THEN** 返回业务错误且原值保持不变

#### Scenario: 数字保存时规范化

- **WHEN** 保存 `NUMBER` 值 `0010.50` 或 `0.00`
- **THEN** 保存成功且读取与存储值为 `10.5` 或 `0`

### Requirement: LIST 值必须匹配当前已配置选项

保存 `LIST` 值 MUST 严格等于定义当前某个选项的 `value`；提交 `label`、已被移除的旧选项或未配置值 MUST 被拒绝。读取 `LIST` 值 MUST 返回选项 `value`，找不到对应选项的旧值 MUST 原样返回而不报错。

#### Scenario: 保存合法选项值

- **WHEN** `LIST` 定义包含 `{value: "HIGH", label: "高级"}` 并保存 `HIGH`
- **THEN** 保存成功且读取返回 `HIGH`

#### Scenario: 提交标签或未知值被拒绝

- **WHEN** `LIST` 定义保存时提交 `高级` 或不在当前选项中的值
- **THEN** 返回业务错误且原值保持不变

#### Scenario: 已移除选项的旧值仍可读取

- **WHEN** 目标已保存 `LOW`，随后定义移除 `LOW` 选项
- **THEN** 读取该目标仍返回 `LOW`，再次保存 `LOW` 被拒绝

### Requirement: 按类型全量替换目标对象的字典值

字典值替换 MUST 支持按 `(type, targetId, dicts)` 全量替换：`dicts` 为 `null` 时 MUST 保持已存值不变；传入映射（含空映射）时 MUST 将出现的 `code` 校验并规范化后保存，未出现的已存 `code` 删除，值为空白按清除处理，规范化后等于当前默认值的 `code` 按未覆盖处理并清除显式值；未知 `code`、跨类型 `code` 或非法值 MUST 在写入前抛出业务错误，由调用方事务保证原子回滚。

#### Scenario: 不传映射保持原值

- **WHEN** 替换时 `dicts` 为 `null`
- **THEN** 该目标已有字典值保持不变

#### Scenario: 传入映射全量替换

- **WHEN** 替换映射更新一个已存 `code` 并省略另一个已存 `code`
- **THEN** 出现的 `code` 更新为新值，未出现的已存 `code` 被删除

#### Scenario: 空映射清空全部显式值

- **WHEN** 替换映射为空映射
- **THEN** 该目标在当前类型下的全部显式字典值被删除
- **AND** 后续读取按定义默认值兜底，不产生显式值记录

#### Scenario: 非法编码或值使替换失败

- **WHEN** 映射包含未知 `code`、其它类型 `code` 或不符合定义的值
- **THEN** 返回业务错误且不写入任何变更

### Requirement: 读取返回有效值并支持按编码过滤

按目标读取字典值 MUST 返回 `code -> 有效字符串值`：存在已保存值时优先返回，否则返回非空默认值；既无已保存值也无非空默认值的定义 MUST NOT 出现，空白值不出现，不因默认值生成显式记录。读取 MUST 支持按 `codes` 过滤，非 `null` 的 `codes` 只解析、读取并解密命中的定义；空 `codes` MUST 返回空映射且不访问定义或值。

#### Scenario: 已保存值优先于默认值

- **WHEN** 目标存在已保存值且定义配置了不同默认值
- **THEN** 读取返回已保存值

#### Scenario: 未设置值时返回默认值

- **WHEN** 定义配置了非空默认值且目标没有对应已保存值
- **THEN** 读取包含 `code -> 默认值` 且不产生显式值记录

#### Scenario: 缺失或空白值不出现

- **WHEN** 目标无已保存值、默认值为 `null` 或空白，或已保存值为空白
- **THEN** 对应编码不出现在读取结果中

#### Scenario: 按编码过滤不触碰未请求定义

- **WHEN** 读取请求只包含编码 A，而同一类型下存在依赖未配置密钥或已损坏的编码 B
- **THEN** 读取成功返回 A 的有效值且不因 B 失败

#### Scenario: 空编码集合返回空映射

- **WHEN** 读取请求的 `codes` 为空集合或全部为空白
- **THEN** 返回空映射且不访问字典定义或值

### Requirement: 普通读取执行展示策略且明文读取收敛到受信任端口

普通字典读取 MUST 按类型策略返回展示值：未开启展示加密或类型策略未要求脱敏时返回原值，开启展示加密时返回脱敏值；脱敏规则缺失、规则未注册或脱敏服务缺失 MUST 报错且不回退明文。未脱敏的生效值读取 MUST 仅通过独立、显式标识的受信任明文读取端口提供，普通读取 API MUST NOT 暴露绕过展示脱敏的入口。

#### Scenario: 普通读取对展示加密定义返回脱敏值

- **WHEN** 某类型策略允许展示加密且定义开启展示加密，目标存在生效值
- **THEN** 普通读取返回该值的脱敏形态且不出现明文

#### Scenario: 脱敏不可用时报错而非明文

- **WHEN** 展示加密定义的脱敏规则缺失、未注册或脱敏服务不可用
- **THEN** 普通读取返回业务错误且响应中不出现明文或空白替代值

#### Scenario: 受信任端口返回未脱敏明文

- **WHEN** 受信任集成通过明文读取端口请求已开启展示加密的目标值
- **THEN** 返回存储加密解密后的未脱敏明文
- **AND** 普通读取对同一目标仍返回脱敏值

#### Scenario: 受信任明文端口保持默认值与缺失语义

- **WHEN** 受信任端口读取的目标没有已保存值但存在非空默认值
- **THEN** 返回默认值明文
- **AND** 对缺失、空白或未请求编码不返回条目

### Requirement: 展示加密配置由类型策略决定

`displayEncrypted` 缺省 MUST 为 `false`。类型策略未明确允许展示加密时，开启 `displayEncrypted` MUST 被拒绝；允许展示加密的类型策略 MUST 校验目标值类型并规范化 `maskConfig`；`displayEncrypted=true` 时 `maskConfig` MUST 非空且合法，`false` 时 MUST 归一化为 `null`。`displayEncrypted` 与 `storageEncrypted` 相互独立，可任意组合开启或关闭。

#### Scenario: 类型策略允许时开启展示加密成功

- **WHEN** 调用方对允许展示加密的类型提交 `displayEncrypted=true` 与合法 `maskConfig`
- **THEN** 定义保存成功且响应包含对应展示加密配置

#### Scenario: 未注册类型策略时开启展示加密被拒绝

- **WHEN** 调用方对没有允许展示加密的类型策略提交 `displayEncrypted=true`
- **THEN** 返回业务错误且不产生或修改定义

#### Scenario: 开启展示加密缺少合法规则被拒绝

- **WHEN** 提交 `displayEncrypted=true` 但 `maskConfig` 为空或规则配置不合法
- **THEN** 返回业务错误且不产生或修改定义

#### Scenario: 关闭展示加密清空规则配置

- **WHEN** 将已有定义的 `displayEncrypted` 修改为 `false`
- **THEN** 持久化与响应中的 `maskConfig` 均为 `null`

#### Scenario: 展示加密与存储加密相互独立

- **WHEN** 对允许展示加密的类型分别提交仅 `storageEncrypted=true`、仅 `displayEncrypted=true` 或两者同时为 `true`
- **THEN** 三种组合均可成功保存

### Requirement: 加密字典值与默认值经独立加密服务落库

`storageEncrypted=true` 时，字典值与定义默认值落库前 MUST 经独立、可替换的加密服务加密，读取时解密后返回明文；加密服务 MUST NOT 与具体字典存储策略绑定。密钥缺失、密文损坏或解密失败 MUST 报错且 MUST NOT 回退明文；未开启存储加密的定义 MUST 在加密服务缺失时仍可正常使用；定义查询返回的默认值 MUST 为可读明文。

#### Scenario: 加密值落库为密文且读取为明文

- **WHEN** 对 `storageEncrypted=true` 的定义保存合法明文并读取
- **THEN** 数据库值列保存的不是明文
- **AND** 读取返回解密后的明文

#### Scenario: 加密默认值落库为密文且返回明文

- **WHEN** 创建 `storageEncrypted=true` 且配置默认值的定义
- **THEN** 定义表默认值列为密文
- **AND** 定义查询返回可读明文默认值，未保存值的目标读取得到该明文默认值

#### Scenario: 密钥缺失或解密失败不回退明文

- **WHEN** 使用存储加密定义时密钥缺失、格式非法或密文无法解密
- **THEN** 操作返回业务错误且不返回密文、替代明文或空值伪装成功

#### Scenario: 替换加密服务实现

- **WHEN** 宿主提供自定义加密服务实现替换默认实现
- **THEN** 字典值与默认值的写入和读取都调用该实现

#### Scenario: 非加密定义不依赖加密服务

- **WHEN** 宿主未提供加密服务或密钥，但定义与值均未开启存储加密
- **THEN** 定义管理与值读写正常成功

### Requirement: 脱敏规则由可扩展策略提供

展示脱敏 MUST 由可替换的规则策略执行，策略按规则类型接收脱敏配置并把原始字符串转换为脱敏字符串。系统 MUST 内置 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM` 与 `PASSWORD` 六种规则；宿主声明支持自定义规则类型的策略后，对应规则 MUST 可用于定义新增与修改；未注册规则类型 MUST 在定义校验时被拒绝。规则策略 MUST NOT 与具体存储或加密实现绑定。

#### Scenario: 内置规则类型可用于定义配置

- **WHEN** 定义提交内置六种规则类型之一及合法配置
- **THEN** 定义校验通过并持久化规则配置

#### Scenario: 宿主自定义规则类型扩展

- **WHEN** 宿主注册支持新规则类型的策略并提交该规则类型的展示加密配置
- **THEN** 定义校验通过且读取脱敏值时调用该策略完成转换

#### Scenario: 未注册规则类型被拒绝

- **WHEN** 定义提交未内置且未由宿主策略支持的规则类型
- **THEN** 返回业务错误且不产生或修改定义
### Requirement: 内置脱敏规则按规则类型转换值

内置脱敏规则 MUST 以 `*` 作为掩码字符，被隐藏的每个字符替换为一个 `*`（按原字符数计）。`PHONE` 保留前 3 与后 4 字符，总长不超过 7 时全掩码；`EMAIL` 在本地部分与域名均非空时保留本地部分首字符与 `@` 后域名，本地部分其余字符补 `*`，本地部分长度为 1 时本地字符也掩码为 `*`，缺少 `@` 或本地部分/域名为空时全掩码；`NAME` 保留首字符，长度为 1 时全掩码；`ID_CARD` 保留前 6 与后 4 字符，总长不超过 10 时全掩码；`CUSTOM` 要求 `prefix`、`suffix` 均为非负整数且二者之和大于 0，长度大于二者之和时保留首 `prefix` 与尾 `suffix` 字符、中间补 `*`，长度不大于二者之和时全掩码；`PASSWORD` 隐藏全部字符，按原字符数逐个替换为 `*` 且不保留任何明文字符；非 `CUSTOM` 规则 MUST NOT 携带非空 `prefix` 或 `suffix`。

#### Scenario: PHONE 规则脱敏

- **WHEN** 对 `13800138000` 与 `1234567` 应用 `PHONE` 规则
- **THEN** 分别得到 `138****8000` 与 `*******`

#### Scenario: EMAIL 规则脱敏

- **WHEN** 对 `alice@example.com`、`a@example.com` 与 `not-an-email` 应用 `EMAIL` 规则
- **THEN** 分别得到 `a****@example.com`、`*@example.com` 与 `************`

#### Scenario: NAME 规则脱敏

- **WHEN** 对 `张三`、`欧阳娜娜` 与 `李` 应用 `NAME` 规则
- **THEN** 分别得到 `张*`、`欧***` 与 `*`

#### Scenario: ID_CARD 规则脱敏

- **WHEN** 对 `110101199001011234` 与 `1234567890` 应用 `ID_CARD` 规则
- **THEN** 分别得到 `110101********1234` 与 `**********`

#### Scenario: CUSTOM 规则脱敏与边界

- **WHEN** 对 `abcdef` 与 `abc` 应用 `prefix=1, suffix=2` 的 `CUSTOM` 规则
- **THEN** 分别得到 `a***ef` 与 `***`

#### Scenario: PASSWORD 规则脱敏

- **WHEN** 对 `abc123`、`a` 与空串应用 `PASSWORD` 规则
- **THEN** 分别得到 `******`、`*` 与空串
- **AND** 结果中不包含任何原值字符

#### Scenario: CUSTOM 规则配置非法被拒绝

- **WHEN** `CUSTOM` 规则的 `prefix` 或 `suffix` 为空、为负数或二者之和为 0，或非 `CUSTOM` 规则携带非空 `prefix`/`suffix`
- **THEN** 定义校验返回业务错误且不产生或修改定义

#### Scenario: PASSWORD 规则配置非法被拒绝

- **WHEN** `PASSWORD` 规则携带非空 `prefix` 或 `suffix`
- **THEN** 定义校验返回业务错误且不产生或修改定义
