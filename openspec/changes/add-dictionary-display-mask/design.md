# Design

## Context

参考 `proposal.md` 的动机。当前实现的关键约束：

- `sys_dict_define` 只有 `encrypted` 一个开关，由 `RbacDictService` 在定义新增/修改时加密默认值，由 `DictValueService` 在 `replaceValues` 写值前加密、读取时解密；加密实现是可替换的 `TextCipher`。
- `DictValueService.replaceValues(type, targetId, dicts)` 是全量替换语义：先构造 upserts，再调用 `DictValueStrategy.listValues(dictIds, [targetId])` 读取已有值，保存 upserts 后删除未出现的已有 `dict_id`。该查询已覆盖回写保护所需的“当前值”。
- 用户详情响应统一经 `RbacOrganizationService.toUserResps` 调用 `DictValueService.mapValuesByTargets(USER, userIds)`；`/currentUser/dicts` 通过 `mapValuesByTarget` 读取本人值，要求已登录且目标固定为登录用户。
- 项目沿用“无存量数据”前提（见已归档的 `enhance-data-dictionary`），SQL 直接更新建表定义即可。

## Goals / Non-Goals

**Goals:**

- 以最小结构变化把落库加密与展示脱敏拆成两个独立开关，并把脱敏规则收口到可替换策略。
- 展示脱敏对所有通用用户详情读取统一生效；本人明文仅保留在 `/currentUser/dicts`。
- 在现有全量替换写入流程中以零额外查询实现脱敏值回写保护，不破坏新增/部门/角色路径。

**Non-Goals:**

- 不为已有数据库提供列迁移或存量值重加密脚本。
- 不改变 `/currentUser/dicts` 的鉴权、目标绑定与响应模型，不新增其他本人明文接口。
- 不为 `DEPT`/`ROLE` 或 `LIST`/`BOOLEAN` 提供展示加密。
- 不修改前端模板工程，只给出字段改名与响应兼容影响。

## Decisions

### 1. 字段与模型命名

- `sys_dict_define`：`encrypted` 重命名为 `storage_encrypted`，新增 `display_encrypted tinyint(1) NOT NULL DEFAULT 0` 与 `mask_config text NULL`（JSON，与 `list_options` 同风格）。
- API 模型：`DictDefineAddReq`/`DictDefineUpdateReq`/`DictDefineResp` 中 `encrypted` 改为 `storageEncrypted`，新增 `displayEncrypted` 与 `maskConfig`；`maskConfig` 模型为记录 `DictMaskConfig(String type, Integer prefix, Integer suffix)`。
- `storageEncrypted` 与 `type`、`code` 一致保持建档不可变；`displayEncrypted`/`maskConfig` 只影响出参，允许随时更新，不触碰已有值。

理由：显式拆开两个概念，避免继续用 `encrypted` 表达两种语义；规则沿用现有类型专属配置以 JSON 列持久化的习惯，避免为规则参数反复加列。

### 2. 展示加密定义校验

在 `RbacDictService` 收口新增/修改流程，类型专属规则委托 `DictTypeService` 解析的 `DictTypeStrategy`（修改按最终状态校验，字段为 `null` 表示保持原值）：

- `UserDictTypeStrategy` 仅允许 `type=USER` 且 `valueType` 为 `TEXT`/`NUMBER` 令 `displayEncrypted=true`；`DeptDictTypeStrategy`、`RoleDictTypeStrategy` 与兜底策略拒绝展示加密。
- `displayEncrypted=true` 时 `maskConfig` 必填，规则类型必须能由已注册 `DictMaskStrategy` 解析并通过该策略的配置校验；规则配置归一化后再序列化持久化。
- `displayEncrypted=false` 时忽略/清空 `maskConfig`，持久化为 `null`。
- 默认值的加解密仍只受 `storageEncrypted` 控制；`/rbac/dict` 响应中的 `defaultValue` 继续返回解密后的明文。

### 3. 脱敏策略接口与内置实现

- 新增 `DictMaskStrategy` 接口（`com.cu.framework.auth.rbac.dict`），职责：声明支持的规则类型、校验并规范化规则配置、把原始值转换为脱敏值。类似 `DictValueStrategy` 按 `@Order` 收集所有 Bean；内置实现覆盖 `PHONE`/`EMAIL`/`NAME`/`ID_CARD`/`CUSTOM`，宿主声明自定义 Bean 即扩展新规则类型。
- 内置规则算法严格按规格执行：`*` 逐字符替换被隐藏部分；保留位/边界见规格。`CUSTOM` 要求 `prefix`、`suffix` 均为非负整数且和大于 0；非 `CUSTOM` 规则要求 `prefix`、`suffix` 为 `null`。
- 抽出共享的解析/校验/脱敏入口 `DictMaskService`，供定义校验、读取脱敏、回写比较三处复用，避免各自复制规则；`DictTypeStrategy` 持有规则校验与脱敏入口，`RbacDictService` 使用 `DictMaskService` 解析存储配置；`AuthRbacConfig` 负责注册全部策略 Bean 并注入 `RbacDictService`、`DictValueService` 与 `DictTypeService`。

理由：与 `DictValueStrategy` 的扩展方式保持一致；策略只依赖字符串与配置，不接触存储和 `TextCipher`。

### 4. 读取路径分流

- 在 `DictValueService` 解析生效值（解密后的已保存值，否则默认值）后，通过 `DictTypeService.maskForDisplay(define, plain)` 按字典类型策略转换返回值；`UserDictTypeStrategy` 在 `displayEncrypted=true` 时应用脱敏规则。通用方法 `mapValuesByTargets`/`mapValuesByTarget` 默认执行该转换，因此覆盖 `/rbac/user/detail/list|page`、`/rbac/dept/user/list`、`/rbac/role/user/list`，且与管理权限、是否本人无关。
- 为 `/currentUser/dicts` 提供显式的明文读取方法（例如 `mapPlainValuesByTarget(type, targetId, codes)` 或带 `applyDisplayMask=false` 的内部读取入口），仅该端点调用，避免其他调用方误用通用方法拿到明文。
- `DEPT`/`ROLE` 定义不会带 `displayEncrypted=true`，其行为不变。

理由：方案 2 不需要在服务层判断当前登录人 ID，保持 `auth-core` 上下文不变；把“明文出口”收敛为一个被明确命名的方法调用点，便于测试和后续审计。

### 5. 脱敏值回写保护

- 给 `DictValueService.replaceValues` 增加回写保护开关（重载或独立方法如 `replaceValuesOnUpdate`），只有 `RbacOrganizationService.updateUser` 开启；`addUserWithDepts` 与部门/角色调用保持原方法，避免新增时字面值与默认值掩码相同被误判。
- 流程调整：把 `strategy.listValues(dictIds, [targetId])` 读取已有值提前到遍历 `dicts` 之前（与原先同一查询，无新增 SQL）。遍历时对 `DictTypeService.protectMaskedEcho(define)` 为真的定义（展示加密 USER 定义），先用原始提交值比较当前生效值的脱敏形态：相等则记入 keep 集合跳过校验与写入；否则走原有校验/规范化/默认值比较/加密/upserts 流程。
- 删除阶段跳过 `upserts` 与 keep 集合中的 `dict_id`，避免把“未修改”的编码当成未提交删除。
- 生效值计算复用 `resolveDefines` 已解密的默认值；已有存储值按 `storageEncrypted` 解密后使用。
- 比较发生在 `DictValueRules.normalizeValue` 之前，确保 `NUMBER` 的脱敏形态不会被十进制校验拒绝。

理由：无需额外查询且对现有流程侵入最小；限制在用户修改路径，避免新增路径语义扭曲。

### 6. 数据与示例

- 直接更新 `relation/auth-rbac/auth-rbac.sql` 的 `sys_dict_define` 定义；同步更新 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 的种子插入列名，并按需补充一个展示加密示例定义（保持幂等与既有种子组结构）。
- 更新 `auth/docs/rbac-and-extension.md` 与相关 README 的数据字典说明。

### 7. 字典类型策略分层

- 新增 `DictTypeStrategy` 接口与 `DictTypeService` 解析服务，按 `type` 分发类型专属规则（是否支持展示加密、允许的值类型、展示配置校验、读取脱敏、回写保护开关）；内置 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy`，未注册策略的自定义类型使用 `DefaultDictTypeStrategy` 兜底（不允许展示加密）。
- 类型策略与存储策略 `DictValueStrategy`、规则策略 `DictMaskStrategy` 三层独立：宿主替换某类型存储实现不会改变展示规则，规则策略只负责字符串转换，类型策略承载 USER/DEPT/ROLE 后续各自的专属逻辑。
- `RbacDictService` 与 `DictValueService` 只调用 `DictTypeService` / `DictMaskService`，不再出现 `if (USER)` 等类型分支；宿主声明自定义 `DictTypeStrategy` Bean 即可扩展类型专属行为，按 `@Order` 收集。
- 字典相关服务、规则与策略实现统一放在 `com.cu.framework.auth.rbac.dict` 包，与 `extension` 中的其他接缝服务分离；控制器、请求响应模型与 `mp` 持久层仍遵循现有分层包。

### 8. 通用 JSON 工具与异常

- 在 `basic` 模块新增 `com.cu.framework.basic.utils.JsonUtil`（基于 Jackson 3 `tools.jackson.databind.ObjectMapper` 静态共享实例，提供 `toJson`、`fromJson(String, Class)`、`fromJson(String, TypeReference)`；null/空白输入返回 null）与独立 `com.cu.framework.basic.exception.JsonException`；`JsonUtil` 失败只抛 `JsonException`，不抛业务异常。`basic/pom.xml` 将 `tools.jackson.core:jackson-databind` 提升为 compile 依赖。
- `DictValueRules` 删除内嵌 `ObjectMapper` 与 `serializeMaskConfig`/`deserializeMaskConfig`，`list_options` JSON 读写改经 `JsonUtil`（保留字典领域校验与既有业务错误）；脱敏规则存储 JSON 的序列化使用 `JsonUtil.toJson`，解析与格式校验收口在 `DictMaskService.parseStored`。

## Risks / Trade-offs

- [前端模板仍使用 `encrypted` 字段] → 属于明确的破坏性改名，在文档/提案中注明，`kewen-web-admin` 字典页面需同步改为 `storageEncrypted` 后再联调。
- [提交的脱敏值恰好等于某个真实新明文] → 会被当作未修改保留原值；该巧合概率极低且不会泄露或损坏数据，接受。
- [管理端加载详情后、提交前管理员修改了脱敏规则] → 旧的脱敏值不再等于新规则下的脱敏形态，可能被当作新值校验；规则修改属于低频管理操作，若命中通常仍能通过校验并落库，属于可接受的已知边界，后续可通过前端提示或版本标记增强。
- [脱敏保留部分字符与长度] → 按约定保留隐藏字符数，会暴露原值长度；这是既定规则取舍，如需隐藏长度可后续新增规则类型。
- [脱敏后的 NUMBER 不是合法数字] → 仅在展示层使用；回写保护已覆盖原样回写，前端不应将其作为业务数值参与计算。
- [有历史库已执行旧建表脚本] → 本次不提供迁移脚本；如有历史库需人工重命名 `encrypted` 并新增两列（项目当前无存量数据约定）。

## Migration Plan

无存量数据，无需数据迁移或回滚脚本。部署顺序：先更新 SQL/代码与示例种子；前端模板随后改字段名。若回滚代码，需同步回滚数据库列定义。
