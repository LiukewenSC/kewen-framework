# Design

## Context

- 当前数据字典定义只有 `type`、`code`、`name`、`value_type`（仅 `TEXT`）与 `remark`；字典值存 `sys_dict_value.target_value varchar(512)`，读写删经 `DictValueService` 按 `type` 选择 `DictValueStrategy`，业务详情返回 `dicts` 映射。
- `auth-rbac` 是纯库模块，`auth-rbac-spring-boot-starter` 负责 Bean 装配；仓储策略、扩展接口与 `@Order` 优先的自定义策略模式已经存在，可沿用为加密扩展点的接入方式。
- 现有 `PasswordEncoder` 是单向哈希，不能用于可逆加密；项目中没有可复用的对称加密服务。
- 没有存量字典数据，不需要迁移、回填或重加密旧值；直接更新基线建表脚本与示例种子数据。
- 需求与验收语义见 `proposal.md` 与 `specs/auth/rbac-data-dictionary/spec.md`，本文只说明实现决策。

## Goals / Non-Goals

**Goals:**

- 在 `DictValueService` 边界统一完成类型校验、明文大小限制、规范化、默认值兜底与加解密，保持 `DictValueStrategy` 只负责原始字符串存储。
- 提供独立、可替换的 `TextCipher`，默认实现为 AES-256-GCM。
- 用共享规则组件统一“定义配置校验”和“值保存校验”，避免 `RbacDictService` 与 `DictValueService` 规则漂移。
- 保持值类型与接口字段统一为字符串，不改业务详情响应结构（仍只有 `dicts`，不加伴生字段）。

**Non-Goals:**

- 不做密钥轮换、KMS 接入、多密钥版本管理或通用字段加密框架，后续替换 `TextCipher` 实现即可。
- 不做旧数据迁移、存量值重加密，也不支持已有定义改 `type` 或 `encrypted`。
- 不做前端改动、字段级查看权限或界面打码。
- 不支持多选列表、按值范围查询或对旧值做回溯校验。

## Decisions

### 1. 定义模型与接口字段

在 `SysDictDefine` 与 `sys_dict_define` 增加：

| 字段 | 数据库列 | 类型 | 说明 |
| --- | --- | --- | --- |
| `maxLength` | `max_length` | `int NULL` | `TEXT` 必填，正整数 |
| `maxValue` | `max_value` | `varchar(128) NULL` | `NUMBER` 必填，规范化十进制字符串 |
| `options` | `list_options` | `text NULL` | `LIST` 的 `[{value,label}]` JSON，保持顺序 |
| `encrypted` | `encrypted` | `tinyint(1) NOT NULL DEFAULT 0` | 是否落库加密 |
| `defaultValue` | `default_value` | `mediumtext NULL` | 可为空；加密定义存密文，查询时解密 |

- `sys_dict_value.target_value` 改为 `mediumtext NULL`，值列不再用 512 作为业务上限，并为密文膨胀留出空间。
- 新增 `DictOption` 模型承载 `value` / `label`；请求与响应复用该结构，`options` 序列化为 JSON 存 `list_options`，使用项目已有的 Jackson 依赖。
- `DictDefineAddReq` 增加 `maxLength`、`maxValue`、`options`、`encrypted`、`defaultValue`；`DictDefineResp` 返回对应字段，`defaultValue` 返回解密后的可读值。`maxValue` 在接口层保持字符串，避免前端精度和大数问题。
- `DictDefineUpdateReq` 仅包含 `id`、`name`、`remark`、`maxLength`、`maxValue`、`options`、`defaultValue`；`type`、`code`、`encrypted` 不在修改模型中，即使调用方传入也不会改变持久化值。
- 更新字段采用现有“`null` 保持不变、空字符串清除”的风格：`remark`/`defaultValue` 传空字符串清除，`name` 非空校验；`maxLength`/`maxValue`/`options` 为 `null` 时保持旧值，非 `null` 时按最终配置校验。

### 2. 共享规则组件

新增纯逻辑规则组件（如 `DictValueRules`），由 `RbacDictService` 与 `DictValueService` 共用，负责：

- 校验值类型为 `TEXT`/`NUMBER`/`LIST`/`BOOLEAN`，空值类型默认 `TEXT`。
- 校验并规范化定义配置：`TEXT` 必须有正整数 `maxLength`；`NUMBER` 必须有合法十进制 `maxValue`；`LIST` 选项至少一项且 `value`/`label` 去空白后非空、`value` 不重复；非适用类型的大小限制与选项归一化为 `null`；`encrypted` 缺省 `false`。
- 校验并规范化值：按类型返回规范化字符串；`TEXT` 用 `String.length()` 计明文字符数并与前端 `maxlength` 对齐；`NUMBER` 用 `BigDecimal` 解析、比较并规范化；`LIST` 必须严格等于某个选项 `value`；`BOOLEAN` 仅接受 `true`/`false`。
- 默认值复用值规则，空/空白默认值归一化为无默认值；`LIST` 默认值要求匹配选项 `value`。
- `NUMBER`/`maxValue` 采用正则 `^-?\d+(\.\d+)?$` 拒绝空白、正号、千分位、科学计数法；通过 `BigDecimal.stripTrailingZeros().toPlainString()` 规范化，零统一为 `"0"`。

`RbacDictService.add` 在持久化前完成全部定义配置校验。`update` 先以旧定义为基础叠加本次提交的可编辑字段，解密旧默认值后与最终配置一起重新校验，校验通过后才写入；更新不查询任何字典值。移除 `LIST` 选项或收紧限制不会改写已存值。

### 3. 值保存管线

`DictValueService.replaceValues` 保持“全量替换”入口与事务语义，内部顺序调整为：

1. 加载当前类型定义，解密默认值，构建 `code -> 定义` 与 `code -> 默认值`。
2. 遍历提交映射：空编码报错；未知/跨类型编码报错；空值跳过（随后删除旧显式值）；非空值用 `DictValueRules` 校验并规范化。
3. 规范化后的明文等于当前默认值时，不加入 upsert 集合（随后删除旧显式值），实现“值等于默认值即未覆盖”。
4. 对需要保存的明文，若定义 `encrypted=true`，调用 `TextCipher.encrypt` 转成密文，再交给 `DictValueStrategy.save`。
5. 按现有全量替换逻辑删除本次未出现的旧显式值。

`DictValueStrategy` 接口不变，但契约明确为“存取原始字符串”：未加密定义为明文，加密定义为密文。校验、默认值比较与加解密全部在 `DictValueService` 完成，自定义策略无需也无法接触解密逻辑。

### 4. 默认值读取与覆盖语义

`DictValueService.mapValuesByTargets` 调整为“定义 + 已存值合并”：

1. 加载定义并解密默认值，得到每个定义的有效默认值（空白视为无默认值）。
2. 从策略批量读取原始存储值，加密定义先用 `TextCipher.decrypt` 解密；空白存储值视同缺失。
3. 对每个请求目标，按 `code -> 已存明文优先，否则非空默认值` 组装映射；仅保留非空白值，映射为空时不放入结果。即使策略返回空，只要存在默认值也必须为目标生成映射。
4. 默认值只在读取时合并，绝不回写值表；不改变详情响应模型，不加伴生字段。

默认值修改不扫描或清理值表。前端会把“有效值等于当前默认值”视作未覆盖；后端在下一次保存该对象时按当前默认值归一化（等于默认值的显式值被删除）。

### 5. 独立加密服务

- 在 `basic` 模块新增 `com.cu.framework.basic.crypto` 包，提供扩展接口 `TextCipher`（签名只处理字符串：`encrypt(String plaintext)`、`decrypt(String ciphertext)`，不绑定字典或业务模型），方便后续扩展为 KMS、密钥轮换或更通用的文本加解密实现。
- 默认实现 `AesGcmCipher`：
  - 使用 AES-256-GCM，每次加密生成 12 字节随机 IV，128 位认证标签。
  - 密文包格式带版本前缀，例如 `v1:` + Base64(IV || ciphertext || tag)，为未来更换算法或密钥轮换保留识别位；`decrypt` 只接受支持版本，损坏或未知版本直接失败。
  - 密钥为 Base64 编码的 32 字节值，从外部配置读取（`cu.crypto.text-cipher-key`，支持环境变量覆盖）。只在首次加解密时解析校验，缺失或长度非法时抛出业务异常；非加密定义不依赖密钥。
- `basic-spring-boot-starter` 的 `CryptoConfig` 注册默认 `TextCipher` Bean，并标注 `@ConditionalOnMissingBean(TextCipher.class)`；宿主声明自定义 `TextCipher` Bean 即完全接管。`auth-rbac-spring-boot-starter` 直接依赖 `basic-spring-boot-starter` 以复用该 Bean。`DictValueService` 与 `RbacDictService` 的 Bean 工厂方法注入 `TextCipher` 接口，不出现具体 AES 实现。
- 加密失败或解密失败向上抛出不携带密文内容的异常，绝不回退为明文或返回密文；移除列宽限制后密文可完整保存。
- 默认值由 `RbacDictService` 在新增/修改时调用同一加密服务加密后写 `default_value`，在列表/分页/详情查询定义时解密；业务目标读取默认值时从已解密定义取值。

### 6. 建表脚本与示例数据

直接更新 `relation/auth-rbac/auth-rbac.sql` 的 `sys_dict_define` 与 `sys_dict_value` 定义，并更新 `sample/auth-rbac-security-boot-sample/sql/sample.sql` 的种子定义与值：种子 `TEXT` 定义补 `max_length=512`、`encrypted=0` 等合法配置，`value_type` 使用新语义。由于明确无旧数据，不提供升级脚本或迁移任务。

### 7. 测试和文档

- 更新现有 `RbacDictService`、`DictValueService`、策略与 starter 装配测试的构造签名，并新增：四种类型校验与规范化、定义新增/更新规则、默认值读取与覆盖归一化、加密存储与解密、独立加密服务替换、自定义策略读写密文等用例。
- 默认 AES 测试使用固定测试密钥验证往返、随机 IV、版本前缀、缺密钥与损坏密文失败；字典规则测试使用假 `TextCipher`，不依赖真实密钥。
- 更新 `auth/auth-rbac/README.md`、`auth/docs/rbac-and-extension.md` 中数据字典与扩展策略章节，说明新增字段、默认值语义、加密服务扩展方式与密钥配置。

## Risks / Trade-offs

- [默认值修改与显式值相等的历史状态] 不扫描值表，某些原本显式的值可能在新默认值下仍留在表中；读取值相同，下一次保存时按当前默认值归一化。→ 已在规格中约定，前端按“等于当前默认值即未覆盖”回填，避免静默固化。
- [TEXT 明文无硬编码上限，密文膨胀不可预测] 值列与默认值列使用 `mediumtext`，校验在明文上执行并先于加密。→ 极端超大配置仍受数据库列容量约束，属于部署配置边界，不作为业务 512 限制。
- [密钥丢失或配置错误会导致加密定义不可用] 解密/加密失败直接报错不回退明文；密钥来自外部配置，需在部署与测试中单独准备并备份。→ 非加密定义不受影响，测试使用替身加密服务。
- [移除 LIST 选项导致旧值无法再次保存] 旧值仍可读取并原样返回，前端对找不到选项的值回退显示原始 `value`。→ 符合“只做保存时校验、不回查旧值”的约定。
- [加密服务默认实现以后会被替换] 当前密文格式与密钥配置是最小实现，不做轮换。→ 通过独立接口、版本前缀与可替换 Bean 隔离变化，后续只替换实现。
- [破坏性升级] 新增定义字段校验要求调用方提供 `maxLength`/`maxValue`/`options` 等类型专属配置，旧前端直接调用新增接口会失败。→ 与 `kewen-web-admin` 的同名变更配套发布。

## Migration Plan

1. 没有旧字典数据，直接执行更新后的 `auth-rbac.sql` 建表脚本（或重建相关表），并同步示例种子 SQL。
2. 配置加密密钥（仅使用加密定义时需要），格式为 Base64 编码的 32 字节 AES-256 密钥。
3. 部署后端变更后配套部署 `kewen-web-admin` 的 `enhance-data-dictionary-ui` 前端变更，确保定义表单传递新字段。
4. 回滚时回退后端与前端版本；因无数据迁移与重加密步骤，无额外数据转换。若已产生加密数据，回滚前需先自行保存密钥与密文，避免不可解密。
