# Design

## Context

见 `proposal.md` 的 Why/What Changes 与 `specs/` 下的行为契约。实现现状需要关注以下约束：

- 字典相关代码目前位于 `auth-rbac` 的 `com.cu.framework.auth.rbac.dict` 包、`mp` 下的 `SysDictDefine`/`SysDictValue` 实体与 Mapper，以及 `auth.rbac.model` 下的 `DictOption`、`DictMaskConfig`、请求/响应模型；`RbacDictController` 使用 `@AuthMenu`。
- `DictValueService` 与 `DictDefineService`（现 `RbacDictService`）只依赖 `basic`/`basic-support`、MyBatis-Plus、`TextCipher` 与 Spring 事务，不直接依赖 `auth-core`。
- 表 `sys_dict_define`、`sys_dict_value` 没有指向 RBAC 表的外键；`sys_dict_define.type` 是 `varchar(32)`，`sys_dict_value` 以 `(dict_id, target_id)` 唯一。
- 装配入口分散在 `AuthRbacConfig` 与 `AuthRbacScanConfig`；建表脚本位于 `relation/auth-rbac/auth-rbac.sql`，示例资源与 `scripts/lib/common.sh` 也默认该归属。
- 默认 `TextCipher` Bean 由 `basic-spring-boot-starter` 的 `CryptoConfig` 注册，`auth-rbac-spring-boot-starter` 目前传递依赖该 starter。

## Goals / Non-Goals

**Goals:**

- 让字典核心与 starter 在没有任何 auth 模块的 classpath 上可独立装配和使用。
- 保持 `auth-rbac`、`auth-rbac-spring-boot-starter`、`auth-rbac-security-spring-boot-starter` 的现有字典行为、HTTP 路径与权限语义不变。
- 把 `USER` / `DEPT` / `ROLE` 策略与常量从通用内核剥离到 RBAC 集成侧。
- 让数据库脚本、BOM、示例与测试显式表达新模块的所有权。

**Non-Goals:**

- 不把字典变成 `auth-rbac` 的可选依赖（不实现方案 B）。
- 不提供通用管理 Controller、通用管理页面或独立 REST 管理适配模块。
- 不做存量表结构变更或数据迁移；表名、列与唯一键保持不变。
- 不为旧 `com.cu.framework.auth.rbac.dict.*` / `auth.rbac.model.Dict*` 包保留兼容壳。
- 不将默认 `AesGcmCipher` Bean 迁移进字典 starter；它继续由 `basic-spring-boot-starter` 提供。

## Decisions

### 1. 模块布局与坐标

新增顶层聚合模块 `dict/`，包含：

- `dict/dict-core`：坐标 `com.cu.framework.dict:dict-core`，包根 `com.cu.framework.dict`。
- `dict/dict-spring-boot-starter`：坐标 `com.cu.framework.dict:dict-spring-boot-starter`，自动装配类沿用现有 starter 的 `com.cu.framework.boot.*` 包风格，`AutoConfiguration.imports` 注册自动配置。

依赖方向：

```text
basic + basic-support <-- dict-core <-- auth-rbac
                               ^            ^
                               |            |
                    dict-spring-boot-starter auth-rbac-spring-boot-starter
                                               ^
                                               |
                               auth-rbac-security-spring-boot-starter

auth-core <-- auth-rbac  (RBAC 控制器使用 @AuthMenu，dict 模块不依赖 auth-core)
```

`dependencies/pom.xml` 加入两个新坐标；根 POM 增加 `dict` 聚合；`sample/dict-boot-sample` 只依赖 `basic-spring-boot-starter` 与 `dict-spring-boot-starter`，不依赖 auth 模块。

**备选**：把字典放进 `basic-support`。放弃，因为 `basic-support` 是基础持久化工具，且这样无法表达“按需引入字典 starter”，还会让所有基础库使用方被动携带字典代码。

### 2. 通用内核边界与开放类型

`dict-core` 接收定义/值实体、Mapper、规则、加解密、脱敏、存储 SPI、类型策略 SPI 与模型；不硬编码 `USER` / `DEPT` / `ROLE`：

- `DefaultDictValueStrategy` 视为通用默认值存储策略，`supports(type)` 对所有非空 `type` 返回 `true`，继续读写 `sys_dict_value`。
- `DictValueService` 保持“自定义策略优先、默认策略兜底”的排序与解析逻辑；`supportsType` 对非空类型不再限制业务类型名。
- `DefaultDictTypeStrategy` 继续作为未注册类型的展示策略兜底，拒绝展示加密；`DictTypeService` / `DictMaskService` 保留。
- `DictTypeConstant` 中通用的 `VALUE_TYPE_*` 常量迁入通用模块（命名可按实际实现整理，如 `DictValueType`）；`USER/DEPT/ROLE` 常量与 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy` 迁入 `auth-rbac` 集成包，由 `AuthRbacConfig` 注册。
- `RbacDictService` 改名为 `DictDefineService`；`DictValueService` 名称保持不变。

**备选**：保留 `USER/DEPT/ROLE` 为通用内置类型并使用类型注册表白名单。放弃，因为独立应用为新增业务类型必须写样板策略，违背“引用即用”；RBAC 如需额外白名单可在适配层追加校验。

### 3. 通用 starter 只做装配，不提供管理接口

`dict-spring-boot-starter`：

- 新增独立 `@AutoConfiguration`，扫描 `com.cu.framework.dict` 下的 Mapper / `mp.service.impl`，注册 `DefaultDictValueStrategy`、脱敏策略与 `DictMaskService`、`DictTypeService`、`DictValueService`、`DictDefineService` 以及默认 `DictTypeStrategy` 兜底（由 `DictTypeService` 内部创建）。
- 不注册任何 `@RestController`，不依赖 `auth-core`，不引入 `@AuthMenu`。
- `auth-rbac-spring-boot-starter` 依赖 `dict-spring-boot-starter` 并从 `AuthRbacConfig` 移除已迁出的字典 Bean；`AuthRbacConfig` 只保留 `USER/DEPT/ROLE` 类型策略注册与 RBAC 自身 Bean。
- `RbacDictController` 留在 `auth-rbac` 的 `controller` 包，注入 `DictDefineService`，路径 `/rbac/dict`、方法签名与 `@AuthMenu` 注解保持不变，成为薄适配层。

**备选**：把通用 Controller 放入字典 starter，再由 RBAC 替换权限注解。放弃，独立使用时会默认暴露无鉴权 CRUD，或需要引入 auth-core；方案 A 已确认独立应用自行暴露接口。

### 4. 明文读取与展示脱敏隔离

- `DictValueService` 的普通读取方法（如 `mapValuesByTargets` / `mapValuesByTarget`）统一返回展示值，保持脱敏策略执行与失败关闭。
- 把当前 `mapPlainValuesByTarget` 从普通服务 API 收敛到独立受信任端口（设计名 `DictPlainValueReader`，可再按最终代码风格调整），实现复用同一读取内核但显式跳过展示脱敏；文档标注仅供受信任集成适配层使用，不通过普通展示读取 API 暴露。
- `auth-rbac-security-spring-boot-starter` 的 `RbacCurrentUserEndpoint` 改为注入该受信任端口读取 `USER` 明文；普通详情读取仍走展示值方法。密钥/密文错误继续由通用服务抛出，不回退。

**备选**：继续在 `DictValueService` 保留公开的 `mapPlainValuesByTarget`。放弃，独立模块中容易被误用为通用读取入口，弱化展示脱敏边界。

### 5. TextCipher 可选，不强制依赖 basic starter

- `dict-spring-boot-starter` 不强制依赖 `basic-spring-boot-starter`；自动装配使用 `ObjectProvider<TextCipher>` 或 `@Nullable` 方式解析加密服务，缺失时允许无存储加密的定义/值正常使用，仅在执行加密或解密时抛业务错误。
- `DictDefineService` / `DictValueService` 在加密或解密前检查加密服务缺失并按失败关闭处理，保持不回退明文。
- 现有 `auth-rbac-spring-boot-starter` 仍依赖 `basic-spring-boot-starter`，因此 RBAC 示例与既有接入继续自动获得 `AesGcmCipher`；独立应用可引入 `basic-spring-boot-starter` 或自行提供 `TextCipher` Bean 来启用存储加密。

**备选**：让 `dict-spring-boot-starter` 传递依赖 `basic-spring-boot-starter`。放弃，这会把完整 Web/MySQL/p6spy starter 强加给只需字典核心的小应用。

### 6. DDL 与脚本归属

- `sys_dict_define`、`sys_dict_value` 从 `relation/auth-rbac/auth-rbac.sql` 移到新建的 `relation/dict/dict.sql`，保持表名、列定义与索引不变；`auth-rbac.sql` 仅剩 RBAC 表与 `view_menu_api_auth`。
- `relation/README.md`、`scripts/lib/common.sh`、示例 POM 的 `<resources>` 挂载与测试 SQL 读取路径同步改为同时加载 `relation/dict` 与 `relation/auth-rbac`。
- 不保留 `auth-rbac.sql` 内的字典兼容副本；新接入按文档执行两个脚本，已有数据库因表已存在无需数据迁移。
- 示例种子数据中的 `sys_dict_*` 插入仍留在示例 `sample.sql`，只调整资源挂载与文档说明。

**备选**：`auth-rbac.sql` 保留两份字典表兼容旧接入。放弃，避免同一 DDL 出现两个事实源。

### 7. 包迁移与破坏性变更

- 核心代码迁至 `com.cu.framework.dict`（可分子包 `model` / `mp` / `mask` / `spi`，保持现有类职责划分）；`DictDefineReq/Resp` 等模型随迁。`DictOption`、`DictMaskConfig` 等通用模型迁入核心，`DictTypeConstant` 拆分。
- 一次性更新仓库内所有 import、示例、测试、README、`auth/docs/rbac-and-extension.md`、`relation/README.md`、BOM 与脚本；不保留 deprecated 别名或桥接接口。
- 由于 0.3.x 对外发布，此变更在发布说明中标记为破坏性包名迁移，宿主自定义 `DictValueStrategy` / `DictTypeStrategy` / `DictMaskStrategy` 需更新 import。

**备选**：在旧包保留兼容接口与桥接 Bean。放弃，旧 `DictTypeStrategy` / `DictMaskStrategy` 方法签名引用旧模型类型，完整兼容会形成双套 SPI 与转换逻辑，成本远高于一次性迁移收益。

### 8. 验证范围

- 将当前 `auth-rbac` 中与通用字典规则/存储/脱敏/加密相关的测试迁至 `dict-core` / `dict-spring-boot-starter`，保留并适配 RBAC 集成测试（`RbacDictEndpointsTest`、`RbacOrganizationDictionaryTest`、`RbacCurrentUserEndpointTest` 等）。
- 新增隔离测试：无 auth 模块 classpath 下 `dict-spring-boot-starter` 可启动并完成定义 CRUD、开放类型值读写、自定义策略接管；无 `TextCipher` 时非加密定义可用、加密操作失败关闭；不注册管理端点。
- 新增 `sample/dict-boot-sample`（仅 basic + dict starter，示例接口由示例自己声明），更新 `scripts/lib/common.sh` 与 `relation/README.md` 示例初始化说明。
- 验证现有 RBAC 示例的 `/rbac/dict`、`/currentUser/dicts` 与用户/部门/角色详情 `dicts` 行为不回归，更新 `scripts/check-sql-mysql.sh` 相关数据库初始化。

## Risks / Trade-offs

- **[破坏性包迁移导致宿主编译失败]** → 这是已确认的 clean break；同步更新所有仓库内引用、README 与发布说明，并提供自定义策略迁移指引。
- **[RBAC 类型策略注册依赖 Bean 收集顺序]** → `AuthRbacConfig` 的 `DictTypeStrategy` Bean 由 Spring 容器统一收集，`dict-spring-boot-starter` 的 `DictTypeService` 始终接收完整 `List<DictTypeStrategy>`；用 RBAC 集成测试覆盖 USER/DEPT/ROLE 展示加密。
- **[独立应用缺失 TextCipher 时启动失败]** → starter 中按可选依赖注入，仅在加解密操作失败关闭，并用独立启动测试覆盖无密钥场景。
- **[脚本拆分导致旧接入漏建表]** → 更新根 README、`relation/README.md`、auth-rbac/security README 与示例初始化脚本，明确执行 `relation/dict/dict.sql` 后再执行 `relation/auth-rbac/auth-rbac.sql`；`scripts/check-sql-mysql.sh` 覆盖新脚本幂等。
- **[展示脱敏边界弱化]** → 普通读取不暴露跳过脱敏入口，受信任明文端口命名与文档显式标示用途，RBAC `/currentUser/dicts` 测试确认只走该端口。
- **[字典 starter 被误当作带管理 API 的完整应用]** → 文档与 README 明确 starter 只装配服务，独立应用需自行提供 Controller；示例 `dict-boot-sample` 展示该模式。

## Migration Plan

1. 新增 `dict` 聚合模块、两个子模块与 `sample/dict-boot-sample`；更新根 POM 与 `cu-dependencies` BOM。
2. 将通用字典代码、实体/Mapper、模型、规则、脱敏与加密相关逻辑迁入 `dict-core`，拆分 `DictTypeConstant` 与策略实现，修正包名与通用命名（`DictDefineService`）。
3. 新增 `dict-spring-boot-starter` 自动配置与可选 `TextCipher` 装配；从 `AuthRbacConfig`/`AuthRbacScanConfig` 移除字典装配并让 `auth-rbac` 依赖通用模块。
4. 在 `auth-rbac` 恢复/注册 `USER/DEPT/ROLE` 类型策略；改造 `RbacDictController`、`RbacOrganizationService`、`RbacCurrentUserEndpoint` 与相关模型/测试；引入受信任明文端口。
5. 拆分 DDL 与脚本、资源挂载、示例种子与文档；迁移测试并补充独立 starter/无认证/无加密/无端点验证。
6. 执行 `mvn clean install`（至少覆盖受影响模块与测试）、`scripts/check-sql-mysql.sh`、`scripts/check-config-docs.sh`、`scripts/check-pom-version-sync.sh`；回滚按版本回退，数据库表名与结构未变，无需数据回滚脚本。
