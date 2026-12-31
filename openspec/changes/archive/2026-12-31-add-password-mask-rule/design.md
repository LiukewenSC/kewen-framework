# Design

## Context

- 动机与范围见 `proposal.md`；行为契约见 `specs/dict/data-dictionary/spec.md`。
- `dict-core` 已内置 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM` 五种 `DictMaskStrategy` 实现，位于 `com.cu.framework.dict.strategy.mask`，共享包内 `MaskText.stars(int)` 生成 `*`；`DictMaskServiceImpl` 负责规则类型归一化与按注册策略分发；`DictAutoConfiguration` 用显式 `@Bean` 注册每种内置策略。
- `UserDictTypeStrategy` 只限制展示加密允许的类型/值类型，不枚举规则；新增内置规则会自然被 `/rbac/dict` 定义校验与读取脱敏使用。
- 框架当前版本 `0.3.1`；下游 `kewen-own-usage` 本机 m2 已安装该版本，本变更完成后需要再次 `mvn install` 刷新同版本产物。

## Goals / Non-Goals

**Goals:**

- 新增内置 `PASSWORD` 规则，对所有字符完全掩码且不接受 `prefix`/`suffix`。
- 保持现有五种规则行为、配置格式、SPI 与自动装配模式不变。
- 同步框架主线规格、README/接入文档与测试。

**Non-Goals:**

- 不新增配置项、不改变加密存储格式、不改数据库结构。
- 不引入固定长度掩码模式，不改变 `DictMaskStrategy` 接口。
- 不改下游应用代码与 `kewen-web-admin`。

## Decisions

### 1. 新增 `PasswordMaskStrategy`

- 类位于 `com.cu.framework.dict.strategy.mask.PasswordMaskStrategy`，实现 `DictMaskStrategy`，`TYPE = "PASSWORD"`。
- `normalize(DictMaskConfig config)`：若 `prefix` 或 `suffix` 非 `null` 抛 `BizException("PASSWORD规则不支持prefix或suffix")`（与 `NameMaskStrategy` 等非 CUSTOM 规则的错误风格一致），否则返回 `new DictMaskConfig(TYPE, null, null)`。
- `mask(DictMaskConfig config, String value)`：`value == null` 返回 `null`，否则返回 `MaskText.stars(value.length())`；空字符串自然返回空字符串。
- 复用包内 `MaskText` 而不重复实现打码工具，字符计数方式与现有规则（Java `String.length()`，UTF-16 码元）保持一致。
- 备选：`CUSTOM(prefix=0, suffix=1)` 等组合——会保留尾部/首部字符，不满足密码完全遮蔽；固定长度 `******`——与规格中“隐藏字符数与原字符数一致”的统一约定冲突，也会改变现有测试期望风格；新增通用 `ALL` 规则名——语义偏抽象且下游密码配置可读性差，`PASSWORD` 更直观。

### 2. 自动装配注册

- 在 `DictAutoConfiguration` 增加 `passwordMaskStrategy()` Bean，与现有五种内置策略并列；`DictMaskService` 通过收集 `List<DictMaskStrategy>` 自动纳入，无需改服务或类型策略。
- 备选：使用 `@Component` 扫描或 SPI 文件——现有内置策略统一走显式 `@Bean`，保持风格一致且避免独立应用/测试上下文扫描差异。

### 3. 规格、文档与测试同步

- 更新框架主规格 `dict/data-dictionary` 的两条内置规则要求（规则集合由五种扩展为六种，补充 `PASSWORD` 算法与配置非法场景）。
- 更新 `dict/dict-core/README.md`、`dict/dict-spring-boot-starter/README.md`、`auth/docs/rbac-and-extension.md` 中的内置规则清单与说明。
- `DictMaskStrategyTest` 注册 `PasswordMaskStrategy` 并覆盖正常值、单字符、空串、`null` 与携带 `prefix`/`suffix` 被拒绝；可在 `DictAutoConfigurationTest` 补充断言默认上下文能规范化 `PASSWORD` 规则。

## Risks / Trade-offs

- [等长 `*` 暴露原文长度] → 与现有脱敏规则统一约定一致，且密码本身已存储加密；如后续需要隐藏长度可再新增独立规则，不在本次范围。
- [版本号仍为 0.3.1 导致本机 m2 覆盖] → 完成实现后必须重新执行受影响模块测试并 `mvn install`，下游发布前确认 `dict-core-0.3.1.jar` 含 `PasswordMaskStrategy` 与更新后的 `DictAutoConfiguration`；在提交说明中注明。
- [下游定义使用 `PASSWORD` 后回退框架] → 移除该规则会导致含 `PASSWORD` 配置的定义读取脱敏时报未注册规则错误；回滚前先将这些定义的展示加密关闭或改用其它规则。
- [字符计数与多字节/代理对不同] → 与现有 `PHONE`/`NAME` 等规则一样按 `String.length()` 处理，保持一致行为，不单独引入码点计数。

## Migration Plan

1. 在 `dict-core` 新增策略与测试，在 `dict-spring-boot-starter` 注册 Bean 并补充装配测试，更新文档与规格。
2. 运行 `dict-core` 与 `dict-spring-boot-starter` 相关测试，然后 `mvn install` 安装 `0.3.1`。
3. 下游 `kewen-own-usage` 按 `migrate-dict-display-encryption` 使用 `maskConfig={"type":"PASSWORD"}`；回滚时先关闭相关定义的展示加密或改回其它规则，再回退代码并重新安装旧构建。
