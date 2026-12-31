# dict-core

`dict-core` 是独立的数据字典内核：用可管理的定义约束任意业务对象类型的单值文本扩展信息，提供值校验、默认值兜底、存储策略分发、脱敏与加解密。它不依赖任何认证或 RBAC 模块，也不提供 HTTP Controller；需要自动装配时引入 [dict-spring-boot-starter](../dict-spring-boot-starter/README.md)。

## 模块边界

- 只依赖 `basic`、`basic-support`、MyBatis-Plus、Spring 事务与 JSON 工具。
- 不内置 `USER` / `DEPT` / `ROLE` 等业务类型；`type` 为任意非空字符串，由默认策略读写 `sys_dict_value`，宿主的自定义 `DictValueStrategy` 可按类型接管存储。
- 通用值类型常量为 `DictValueType.TEXT`、`NUMBER`、`LIST`、`BOOLEAN`；RBAC 的 `USER` / `DEPT` / `ROLE` 常量与类型策略位于 `auth-rbac`。
- 受信任的明文读取收敛到 `DictPlainValueService` 端口；普通读取始终执行展示策略（展示加密定义返回脱敏值，失败关闭）。

## 包结构

| 包 | 职责 |
| --- | --- |
| `com.cu.framework.dict.service` | 服务接口：`DictDefineService`（定义管理）、`DictValueService`（值读写分发）、`DictTypeService`、`DictMaskService`、`DictPlainValueService`（受信任明文读取）；外部调用注入接口 |
| `com.cu.framework.dict.service.impl` | 服务实现：`DictDefineServiceImpl`、`DictValueServiceImpl`、`DictTypeServiceImpl`、`DictMaskServiceImpl`、`DictPlainValueServiceImpl` |
| `com.cu.framework.dict.rule` | 字典共享规则：`DictValueRules` |
| `com.cu.framework.dict.strategy.value` | 值存储策略：`DictValueStrategy`、`DefaultDictValueStrategy` |
| `com.cu.framework.dict.strategy.type` | 字典类型展示策略：`DictTypeStrategy`、`AbstractDictTypeStrategy`、`NoDisplayDictTypeStrategy`、`DefaultDictTypeStrategy` |
| `com.cu.framework.dict.strategy.mask` | 脱敏规则策略：`DictMaskStrategy`、`MaskText`、`PhoneMaskStrategy`、`EmailMaskStrategy`、`NameMaskStrategy`、`IdCardMaskStrategy`、`CustomMaskStrategy` |
| `com.cu.framework.dict.model` | `DictOption`、`DictMaskConfig`、`DictValueType` |
| `com.cu.framework.dict.model.req` / `resp` | `DictDefineAddReq`、`DictDefineUpdateReq`、`DictDefineResp` |
| `com.cu.framework.dict.mp` | `sys_dict_define` / `sys_dict_value` 的实体、Mapper 与 MyBatis-Plus Service |

## 核心服务

### `DictDefineService` / `DictDefineServiceImpl`

字典定义的列表、分页、新增、修改与删除：`list(type)`、`page(pageReq, type)`、`add(req)`、`update(req)`、`delete(id)`；外部通过接口 `DictDefineService` 注入。

- 定义 `(type, code)` 唯一，新增校验 `type`、`code`、`name` 非空。
- `type`、`code`、`storageEncrypted` 建档后不可修改；修改只影响后续保存与读取，不回查已有值。
- 删除定义在同一事务内按类型策略清理其值。
- `storageEncrypted=true` 时默认值经 `TextCipher` 加密落库、查询时解密；`TextCipher` 未配置时仅在加密/解密操作报错。

### `DictValueService` / `DictValueServiceImpl`

按 `(type, targetId, dicts)` 读写删除目标对象的字典值：`replaceValues`、`replaceValuesOnUpdate`、`mapValuesByTargets`、`mapValuesByTarget`、`deleteByTarget`、`deleteByDict`；外部通过接口 `DictValueService` 注入。

- 读取顺序：已保存值优先，否则非空默认值；空白与无默认值的未保存定义不出现；`mapValuesByTarget` 支持 `codes` 过滤。
- 全量替换：`dicts == null` 保持原值；传入映射（含空映射）按当前类型全量替换；未知或跨类型 `code`、非法值在写库前失败。
- 普通读取按 `DictTypeStrategy` 决定展示脱敏；脱敏规则未注册或缺失直接报错，不回退明文。
- `DictValueServiceImpl.mapPlainValuesByTarget` 为实现包内可见方法，不通过 `DictValueService` 接口对外暴露未脱敏入口。

### `DictPlainValueService` / `DictPlainValueServiceImpl`

受信任明文值服务，实现 `DictPlainValueServiceImpl` 委托 `DictValueServiceImpl` 读取不应用展示脱敏的有效值。仅供宿主受信任适配层（例如 RBAC 的 `/currentUser/dicts`）使用，调用方必须自行做访问控制。

## 扩展点

| 扩展点 | 默认实现 | 说明 |
| --- | --- | --- |
| `DictValueStrategy` | `DefaultDictValueStrategy` | 默认策略对任意非空 `type` 读写 `sys_dict_value`；声明自定义 Bean 且 `supports(type)` 返回 `true` 时优先接管读取、保存与删除 |
| `DictTypeStrategy` | 兜底策略 `DefaultDictTypeStrategy` | 按类型封装展示加密支持范围、配置校验、读取脱敏与回写保护；未注册类型使用兜底策略并拒绝展示加密 |
| `DictMaskStrategy` | `PhoneMaskStrategy`、`EmailMaskStrategy`、`NameMaskStrategy`、`IdCardMaskStrategy`、`CustomMaskStrategy`、`PasswordMaskStrategy` | 按规则类型校验配置并转换脱敏值（`PASSWORD` 按原字符数全量替换为 `*`）；宿主可声明自定义规则 Bean |
| `TextCipher` | 由宿主提供（`basic-spring-boot-starter` 提供 AES-256-GCM 默认实现） | 存储加密实现；缺失时非加密定义正常可用，加密/解密操作失败关闭 |

## 数据库

执行 [relation/dict/dict.sql](../../relation/dict/dict.sql)，创建 `sys_dict_define` 与 `sys_dict_value` 两张表。`sys_dict_value` 以 `(dict_id, target_id)` 唯一，`target_id` 可指代宿主任意业务对象。字典定义与值始终以字符串表达；开启 `storageEncrypted` 时值列为密文。

## 破坏性包迁移

原 `auth-rbac` 的通用字典包已迁移到本模块，不保留兼容壳：

| 迁移前 | 迁移后 |
| --- | --- |
| `com.cu.framework.auth.rbac.dict.DictValueService`、`DictMaskService`、`DictTypeService` | `com.cu.framework.dict.service.*` 接口，实现位于 `com.cu.framework.dict.service.impl.*` |
| `com.cu.framework.auth.rbac.dict.DictValueRules` | `com.cu.framework.dict.rule.DictValueRules` |
| `com.cu.framework.auth.rbac.dict.DictValueStrategy`、`DefaultDictValueStrategy` | `com.cu.framework.dict.strategy.value.*` |
| `com.cu.framework.auth.rbac.dict.DictTypeStrategy`、`AbstractDictTypeStrategy`、`NoDisplayDictTypeStrategy`、`DefaultDictTypeStrategy` | `com.cu.framework.dict.strategy.type.*` |
| `com.cu.framework.auth.rbac.dict.DictMaskStrategy` 及内置脱敏规则实现 | `com.cu.framework.dict.strategy.mask.*` |
| `com.cu.framework.auth.rbac.dict.RbacDictService` | `com.cu.framework.dict.service.DictDefineService`（实现 `DictDefineServiceImpl`） |
| 新增受信任明文服务 | `com.cu.framework.dict.service.DictPlainValueService` / `service.impl.DictPlainValueServiceImpl` |
| `com.cu.framework.auth.rbac.model.DictOption`、`DictMaskConfig` | `com.cu.framework.dict.model.*` |
| `com.cu.framework.auth.rbac.model.req.DictDefineAddReq`、`DictDefineUpdateReq` | `com.cu.framework.dict.model.req.*` |
| `com.cu.framework.auth.rbac.model.resp.DictDefineResp` | `com.cu.framework.dict.model.resp.*` |
| `com.cu.framework.auth.rbac.mp.*.SysDict*` | `com.cu.framework.dict.mp.*.SysDict*` |
| `DictTypeConstant` 的 `VALUE_TYPE_*` 常量 | `com.cu.framework.dict.model.DictValueType` |

RBAC 专用的 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy`、`DictTypeConstant.USER/DEPT/ROLE` 仍位于 `auth-rbac`，并继续由 RBAC 自动装配注册。
