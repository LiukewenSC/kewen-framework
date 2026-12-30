# Proposal

## Why

数据字典现有的 `encrypted` 标记只保护数据库落库存储，所有业务详情接口仍向前端返回明文，手机号、邮箱、姓名、证件号等敏感字典值会被任意有查看权限的用户看到。需要把“存储加密”和“展示脱敏”拆成两个独立配置，并保证展示脱敏的明文只能由用户本人通过本人通道读取。

## What Changes

- **BREAKING** 将字典定义字段 `encrypted` 重命名为 `storageEncrypted`（表列 `storage_encrypted`），语义明确为“落库加密”；`/rbac/dict` 请求/响应模型同步改名，建档后仍不可修改。
- 新增 `displayEncrypted`（是否展示加密）与 `maskConfig`（脱敏规则配置）字典定义字段：仅 `type=USER` 且 `valueType` 为 `TEXT`/`NUMBER` 时允许开启，开启时 `maskConfig` 必填且合法；两者建档后可修改，关闭展示加密时 `maskConfig` 归一化为 `null`。
- 新增脱敏策略接口 `DictMaskStrategy` 与内置规则 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM(prefix/suffix)`；宿主可注册自定义 Bean 扩展规则类型，未注册规则类型在新增/修改定义时被拒绝。
- 新增字典类型策略 `DictTypeStrategy`/`DictTypeService`（内置 `USER`/`DEPT`/`ROLE` 与兜底策略），将类型专属的展示加密限定、配置校验、读取脱敏与回写保护从通用字典服务剥离；宿主可注册自定义类型策略。
- 在 `basic` 模块新增通用 `JsonUtil`（Jackson）与独立 `JsonException`，字典定义的列表选项与脱敏规则 JSON 读写统一使用该工具，不再在字典规则类内嵌序列化实现。
- 通用字典读取（`/rbac/user/detail/list|page`、`/rbac/dept/user/list`、`/rbac/role/user/list`）对开启展示加密的 USER 定义统一返回脱敏后的生效值（含默认值），对所有人一致（含管理员与本人）；`/currentUser/dicts` 保持为本人专用明文通道，不脱敏。
- 用户修改的字典写入增加脱敏回写保护：提交值等于当前生效值的脱敏形态时视为未修改并保留原值，空白仍清除，其他值按新明文校验保存；新增路径不启用该保护。
- 同步更新 `sys_dict_define` 建表脚本、示例种子数据、认证文档与数据字典单测/接口测试。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `auth/rbac-data-dictionary`: 定义管理字段由单一 `encrypted` 拆分为 `storageEncrypted` 与 `displayEncrypted`/`maskConfig`；新增展示脱敏规则、通用读取脱敏语义、本人明文通道边界与脱敏值回写保护要求。

## Impact

- `basic`: 新增 `JsonUtil` 与 `JsonException`（`JsonUtil` 失败不抛业务异常），`tools.jackson.core:jackson-databind` 提升为编译依赖；更新 `basic` README 与测试。
- `auth/auth-rbac`: `SysDictDefine` 实体、`DictDefineAddReq`/`DictDefineUpdateReq`/`DictDefineResp`、`RbacDictService`、`DictValueService`、`DictValueRules`、`RbacOrganizationService`（更新用户时开启回写保护）；新增脱敏规则策略与字典类型策略（`DictMaskStrategy`/`DictMaskService`、`DictTypeStrategy`/`DictTypeService`）及内置实现。
- `auth/auth-rbac-security-spring-boot-starter`: `/currentUser/dicts` 行为保持明文通道语义，补充展示加密场景测试。
- `relation/auth-rbac/auth-rbac.sql`: `sys_dict_define` 列重命名与新增。
- `sample/auth-rbac-security-boot-sample/sql/sample.sql`: 种子定义列名与可选展示脱敏示例更新。
- 文档：`auth/docs/rbac-and-extension.md`、`auth/auth-rbac-spring-boot-starter/README.md`、`auth/auth-rbac-security-spring-boot-starter/README.md` 及模块 README。
- 前端模板 `kewen-web-admin` 的数据字典页面需将 `encrypted` 字段改为 `storageEncrypted`，后续增量联调。
- 无新增外部依赖；沿用“无存量数据”前提直接改列名，不提供数据库迁移脚本。
