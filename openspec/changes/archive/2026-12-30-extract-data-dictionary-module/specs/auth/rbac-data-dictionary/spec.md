# Spec Delta

## REMOVED Requirements

### Requirement: 字典定义的类型与编码唯一且建档后不可变

**Reason**: 通用字典定义管理语义已移入独立能力 `dict/data-dictionary`，不再属于 RBAC 专属行为。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 端点通过通用字典服务继续提供相同约束，见本增量新增的“RBAC 字典集成复用通用字典服务语义”。

### Requirement: 删除字典定义时一并清理其值

**Reason**: 通用字典删除级联语义已移入独立能力 `dict/data-dictionary`。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 的 `/rbac/dict/delete` 继续委托通用字典服务执行并保持事务语义。

### Requirement: 字典定义与值按单值文本持久化

**Reason**: 表结构与单值文本持久化语义属于通用字典能力，且目标对象不再限定为 RBAC 对象类型。

**Migration**: 由 `dict/data-dictionary` 承接；物理表仍为 `sys_dict_define` / `sys_dict_value`，DDL 迁至 `relation/dict/dict.sql`。

### Requirement: 值读写删按目标类型策略分发

**Reason**: 按开放类型选择存储策略属于通用字典能力，不再与 RBAC 内置类型绑定。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 业务继续通过通用字典服务读写 `USER`、`DEPT`、`ROLE` 类型值。

### Requirement: 字典定义的类型专属配置合法

**Reason**: 值类型与类型专属配置校验属于通用字典定义规则。

**Migration**: 由 `dict/data-dictionary` 承接；`/rbac/dict` 端点提交的不合法定义继续返回业务错误。

### Requirement: 定义修改只影响后续保存

**Reason**: 定义修改只影响后续保存与读取的规则属于通用字典定义生命周期。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 管理端点继续通过通用字典服务执行定义修改。

### Requirement: TEXT 与 BOOLEAN 值按定义校验

**Reason**: 通用值类型校验规则已迁入 `dict/data-dictionary`。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 业务接口写入 `TEXT`/`BOOLEAN` 值时的校验结果保持不变。

### Requirement: NUMBER 值按十进制格式与最大值校验并规范化

**Reason**: 通用数值校验与规范化规则已迁入 `dict/data-dictionary`。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 业务接口写入 `NUMBER` 值时的校验与规范化结果保持不变。

### Requirement: LIST 值必须匹配已配置选项

**Reason**: 通用列表值校验与旧值读取规则已迁入 `dict/data-dictionary`。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 业务接口写入 `LIST` 值时的行为保持不变。

### Requirement: 加密字典值与默认值经独立加密服务落库

**Reason**: 通用存储加密与可替换加密服务属于独立字典模块能力，不再由 RBAC 规格定义。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 示例继续通过 `basic-spring-boot-starter` 提供默认 `AesGcmCipher` 实现，行为保持不变。

### Requirement: 脱敏规则由可扩展策略提供

**Reason**: 脱敏规则扩展 SPI 与内置规则注册属于通用字典能力。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 集成继续注册内置规则并允许宿主自定义规则类型。

### Requirement: 内置脱敏规则按规则类型转换值

**Reason**: 五种内置脱敏算法的行为属于通用字典能力。

**Migration**: 由 `dict/data-dictionary` 承接；RBAC 详情与本人明文通道的脱敏结果保持不变。

## ADDED Requirements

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
