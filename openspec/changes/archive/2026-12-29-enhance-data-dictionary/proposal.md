# Proposal

## Why

当前 RBAC 数据字典只支持单一 `TEXT` 值类型，无法按业务语义限制输入、保存敏感信息或为未配置对象提供默认值。需要扩展字典定义能力，同时保持值在数据库和接口中仍以 `String` 表达，并保持现有按目标类型分发的存储策略不变。

## What Changes

- 字典值类型从仅 `TEXT` 扩展为 `TEXT`、`NUMBER`、`LIST`、`BOOLEAN`，保存入参时按定义的类型、大小限制和选项校验，读取时统一返回字符串。
- `TEXT` 支持必填的最大明文长度，`NUMBER` 支持必填且包含边界的最大十进制值；`NUMBER` 允许负数和小数并规范化为普通十进制字符串；`LIST` 使用有序 `value/label` 选项对，保存选项 `value`；`BOOLEAN` 仅接受 `true` / `false`。
- 新增 `encrypted` 标记：标记为加密的字典值与默认值落库前经独立加密服务加密，读取后解密；本期只保护落库数据，接口与界面仍返回明文，`encrypted` 建档后不可修改。
- 新增可空默认值：读取时 `dicts` 已保存值优先，否则返回默认值；显式保存值等于当前默认值时按未覆盖处理，修改默认值影响未覆盖对象；默认值可以为空。
- 调整定义编辑规则：`type`、`encrypted` 建档后不可修改；大小限制、`LIST` 选项、默认值、名称与备注可修改，更新仅影响后续保存，不回查已有值，但默认值必须始终满足当前定义约束。
- 新增独立、可替换的加密服务扩展点：默认提供 AES-256-GCM 实现，字典服务只依赖加密接口，后续可替换为密钥轮换或 KMS 实现。
- **BREAKING**：现有规格中“值类型仅支持 `TEXT`”“未保存值的定义不出现在 `dicts`”“编辑仅允许修改名称与备注”等约定被本变更取代；字典表结构需新增列并扩大值存储列。
- 同步更新建表脚本、示例种子数据、模块文档、扩展文档与自动化测试。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `auth/rbac-data-dictionary`: 扩展字典定义模型与接口字段、值类型校验、大小限制、列表选项、加密存储、默认值读取与覆盖语义、定义可编辑规则以及独立加密服务扩展点。

## Impact

- 后端模块：`auth/auth-rbac`、`auth/auth-rbac-spring-boot-starter`、`relation/auth-rbac/auth-rbac.sql`、示例库脚本与相关文档。
- 接口：`/rbac/dict/add|update|list|page` 的请求与响应增加字段；用户、部门、角色详情响应中的 `dicts` 在缺失已保存值时可能返回定义默认值；新增/更新业务对象的 `dicts` 写入语义与默认值覆盖规则保持一致。
- 存储：`sys_dict_define` 新增类型限制、加密、默认值与选项相关列；`sys_dict_value.target_value` 需能容纳加密后的密文；不迁移、不重加密任何旧数据。
- 运行时：使用加密定义时需要配置外部密钥；密钥缺失或解密失败按失败处理，不回退明文。
- 外部协作：`kewen-web-admin` 的 `enhance-data-dictionary-ui` 变更负责前端定义维护页与动态字段组件适配。
