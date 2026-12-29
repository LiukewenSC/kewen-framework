# Tasks

## 1. 表结构与实体模型

- [x] 1.1 更新 `relation/auth-rbac/auth-rbac.sql` 的 `sys_dict_define`（新增 `max_length`、`max_value`、`list_options`、`encrypted`、`default_value`）与 `sys_dict_value.target_value`（扩为 `mediumtext`），同步更新 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 种子定义与值；核对两份 SQL 字段、默认值和种子数据可直接执行。
- [x] 1.2 扩展 `DictTypeConstant` 与 `SysDictDefine` 实体字段（遵循无 Lombok 风格补齐 getter/setter/toString），运行 `mvn -pl auth/auth-rbac -am test-compile` 确认实体与映射编译通过。

## 2. 独立文本加解密

- [x] 2.1 在 `basic` 模块新增 `com.cu.framework.basic.crypto` 包与独立 `TextCipher` 接口、默认 `AesGcmCipher` 实现（AES-256-GCM、12 字节随机 IV、版本前缀、Base64 32 字节密钥外部配置、缺失/非法密钥和损坏密文失败且不回退明文）；新增 `AesGcmCipherTest` 覆盖往返、随机 IV、版本前缀、缺密钥、非法密钥与密文篡改失败，运行该单测通过。
- [x] 2.2 在 `basic-spring-boot-starter` 新增 `CryptoConfig` 注册默认 `TextCipher` Bean 并标注 `@ConditionalOnMissingBean(TextCipher.class)`，让 `auth-rbac-spring-boot-starter` 直接依赖 `basic-spring-boot-starter`；新增 starter 装配测试验证默认 Bean 存在且宿主自定义 Bean 可替换；在 `basic-spring-boot-starter` 与 `auth-rbac-spring-boot-starter` 的 README 记录 `cu.crypto.text-cipher-key` 配置项与替换方式，运行 starter 相关测试通过。

## 3. 值规则与定义管理

- [x] 3.1 新增共享 `DictValueRules`（四种值类型校验、TEXT 明文长度、NUMBER 格式与 BigDecimal 规范化、BOOLEAN 严格字面量、LIST 选项与默认值校验及选项 JSON 解析）；新增 `DictValueRulesTest` 覆盖规格中的合法、边界、非法与规范化场景，运行该单测通过。
- [x] 3.2 新增 `DictOption` 模型并扩展 `DictDefineAddReq`、`DictDefineUpdateReq`、`DictDefineResp`，改造 `RbacDictService` 的新增/修改/列表/分页：类型专属配置校验、选项 JSON 持久化、默认值加解密、`type`/`code`/`encrypted` 不可变、修改只影响后续保存；更新/新增 `RbacDictServiceTest`（使用假 `TextCipher`）覆盖定义新增、修改、默认值失效拒绝与加密默认值流程，运行测试通过。
- [x] 3.3 更新 `auth/auth-rbac/README.md` 与 `auth/docs/rbac-and-extension.md` 中定义字段、四类值类型、编辑规则和默认值配置说明；对照 `specs/auth/rbac-data-dictionary/spec.md` 核对文档与规格一致。

## 4. 值保存、默认值读取与策略集成

- [x] 4.1 改造 `DictValueService` 注入 `TextCipher` 与 `DictValueRules`：`replaceValues` 按定义校验/规范化、规范化后等于默认值不落显式值、加密后交给策略保存；`mapValuesByTargets` 解密已存值并按“已存值优先否则非空默认值”组装，空白/无默认不出现且策略返回空时仍生成默认映射；补充 `DictValueServiceTest` 覆盖四种类型、默认值兜底、清空回退、加密存储、默认值相等归一化与自定义策略读写密文，运行测试通过。
- [x] 4.2 在 `AuthRbacConfig` 中把 `TextCipher` 注入 `DictValueService` 与 `RbacDictService` 的 Bean 工厂；更新 `AuthRbacConfigTest` 及依赖构造签名的测试，验证宿主自定义加密服务与自定义策略场景，运行 starter 测试通过。
- [x] 4.3 更新 `DefaultDictValueStrategy` 及相关组织字典测试（`RbacOrganizationDictionaryTest`、`RbacDictEndpointsTest` 等）以匹配新字段与默认值语义；在 `auth/docs/rbac-and-extension.md` 补充“策略只存取原始字符串、加解密与默认值由服务层处理”的约定，运行 `mvn -pl auth/auth-rbac,auth/auth-rbac-spring-boot-starter -am test` 全部通过。

## 5. 集成验证

- [x] 5.1 检索源码、测试、文档和 SQL 中残留的“仅 TEXT”与 512 业务上限引用并清理（保留必要的示例/种子最大值配置）；逐条核对 `specs/auth/rbac-data-dictionary/spec.md` 场景有测试或实现支撑，执行受影响模块完整测试并确认通过。

## Workflow follow-up

- 完成实现与验证后按项目评审要求归档该变更并同步主规格。
