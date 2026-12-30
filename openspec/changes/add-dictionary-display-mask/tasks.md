# Tasks

## 1. 表结构、实体与模型

- [x] 1.1 更新 `relation/auth-rbac/auth-rbac.sql` 的 `sys_dict_define`：`encrypted` 重命名为 `storage_encrypted`（注释明确为落库加密），新增 `display_encrypted tinyint(1) NOT NULL DEFAULT 0` 与 `mask_config text NULL`；同步更新 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 种子定义列名，并确认两份 SQL 字段一致、可直接执行。
- [x] 1.2 新增 `DictMaskConfig` 模型（`type`、`prefix`、`suffix`），扩展 `SysDictDefine` 实体（遵循无 Lombok 风格补齐 getter/setter/toString），更新 `DictDefineAddReq`、`DictDefineUpdateReq`、`DictDefineResp` 为 `storageEncrypted`、`displayEncrypted`、`maskConfig`；运行 `mvn -pl auth/auth-rbac -am test-compile` 确认模型与实体编译通过。

## 2. 脱敏策略与装配

- [x] 2.1 在 `auth/auth-rbac` 新增 `DictMaskStrategy` 接口与内置实现（`PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM`），实现配置校验与规范化及规格中的掩码算法；新增 `DictMaskStrategyTest` 覆盖五类规则算法、边界与非法配置场景，运行该单测通过。
- [x] 2.2 新增策略解析/校验共享组件（按 `@Order` 收集策略、拒绝未注册规则类型、归一化 `maskConfig`），在 `AuthRbacConfig` 注册内置规则 Bean 并注入 `DictValueService` 与 `RbacDictService`；更新 `AuthRbacConfigTest` 验证内置规则可用、宿主自定义 `DictMaskStrategy` Bean 可扩展规则类型，补充策略解析单测，运行 starter 测试通过；在 `auth/docs/rbac-and-extension.md` 与 `auth/auth-rbac/README.md` 补充脱敏策略接口与扩展方式说明。

## 3. 定义管理校验

- [x] 3.1 改造 `RbacDictService` 的新增、修改、列表、分页：`storageEncrypted` 改名并保持不可变；校验 `displayEncrypted` 仅 `type=USER` 且 `valueType` 为 `TEXT`/`NUMBER` 可开启、开启时 `maskConfig` 必填合法、关闭时归一化为 `null`、允许建档后修改；默认值加解密仍只按 `storageEncrypted`；更新 `RbacDictServiceTest` 覆盖规格中的展示加密配置、拒绝、切换与不可变场景，运行测试通过。
- [x] 3.2 更新 `RbacDictEndpointsTest` 覆盖请求/响应新字段与非法配置业务错误返回，确认 `/rbac/dict` 端点序列化正确；同步更新 `auth/auth-rbac/README.md` 与 `auth/auth-rbac-spring-boot-starter/README.md` 中数据字典字段、改名影响与展示加密说明，运行接口测试通过。

## 4. 读取脱敏、本人明文通道与回写保护

- [x] 4.1 改造 `DictValueService` 通用读取：对 `type=USER` 且 `displayEncrypted=true` 的生效值（解密后已存值或默认值）应用脱敏策略，覆盖 `mapValuesByTargets`/`mapValuesByTarget`；新增显式明文读取入口供 `RbacCurrentUserEndpoint` 的 `/currentUser/dicts` 使用，确保该端点不脱敏；更新 `DictValueServiceTest` 与 `RbacCurrentUserEndpointTest` 覆盖已存值/默认值脱敏、存储与展示叠加、本人通道明文，运行测试通过；在 `auth/docs/rbac-and-extension.md` 与 `auth/auth-rbac-security-spring-boot-starter/README.md` 记录明文唯一出口约定。
- [x] 4.2 更新 `RbacOrganizationDictionaryTest` 覆盖 `/rbac/user/detail/list|page`、`/rbac/dept/user/list`、`/rbac/role/user/list` 的展示加密响应脱敏，验证管理员与目标本人看到的均为脱敏形态、定义管理默认值仍为明文，运行该测试通过。
- [x] 4.3 改造 `DictValueService.replaceValues`：将已有值查询提前（不增加查询次数），增加仅修改路径启用的脱敏回写保护参数/重载，在值校验前比较提交值与当前生效值脱敏形态，命中则保留原值并从删除差集中排除，空白清除与新增路径语义保持不变；`RbacOrganizationService.updateUser` 开启保护、新增与部门/角色调用不开启；补充 `DictValueServiceTest`、`RbacOrganizationDictionaryTest` 覆盖已存值回写、默认值回写、NUMBER 掩码回写、新明文保存、空白清除与新增路径场景，运行测试通过并在 `auth/docs/rbac-and-extension.md` 记录回写保护规则。

## 5. 集成验证

- [x] 5.1 检索源码、测试、文档与 SQL 中残留的旧 `encrypted` 字典字段引用并清理（保留 `TextCipher`/密码等无关用法）；逐条核对 `openspec/changes/add-dictionary-display-mask/specs/auth/rbac-data-dictionary/spec.md` 场景均有实现或测试支撑；执行 `mvn -pl auth/auth-rbac,auth/auth-rbac-spring-boot-starter,auth/auth-rbac-security-spring-boot-starter -am test` 确认全部通过。

## 6. 评审调整（通用 JSON 工具与类型策略）

- [x] 6.1 在 `basic` 新增 `JsonException` 与基于 Jackson 的 `JsonUtil`（失败不抛业务异常），将 `tools.jackson.core:jackson-databind` 提升为 compile 依赖；新增 `JsonUtilTest` 并更新 `basic/README.md`，运行 `mvn -pl basic -am test -Dtest=JsonUtilTest` 通过。
- [x] 6.2 `DictValueRules` 移除内嵌 `ObjectMapper` 与脱敏规则 JSON 助手，`list_options` 与脱敏配置读写改用 `JsonUtil`，脱敏配置存储解析收口到 `DictMaskService.parseStored`。
- [x] 6.3 新增 `DictTypeStrategy`/`DictTypeService` 与内置 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy`、`DefaultDictTypeStrategy`，`RbacDictService` 与 `DictValueService` 委托类型策略并移除硬编码类型判断；`AuthRbacConfig` 注册 Bean；新增 `DictTypeStrategyTest`，更新相关测试与 `auth`/README 文档，运行受影响模块测试通过。
- [x] 6.4 新建 `com.cu.framework.auth.rbac.dict` 包，将字典服务、规则与策略实现从 `extension` 迁入，更新控制器、配置、安全 starter、测试引用与文档，运行受影响模块完整测试通过。

## Workflow follow-up

- 完成实现与验证后按项目评审要求归档该变更并同步主规格 `openspec/specs/auth/rbac-data-dictionary/spec.md`。
- 前端模板 `kewen-web-admin` 数据字典页需将 `encrypted` 改为 `storageEncrypted`，并按需接入 `displayEncrypted`/`maskConfig`（仓库外，后续联调）。
