# Proposal

## Why

数据字典展示加密已支持 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM` 五种脱敏规则，但没有一种能对密码类字段做完全遮蔽：`CUSTOM` 要求保留首尾字符之和大于 0，其余内置规则也会保留部分字符。下游（如 `kewen-own-usage` 的 `synologyPassword` 字典）开启展示加密时仍会暴露密码片段，需要新增内置 `PASSWORD` 规则。

## What Changes

- `dict-core` 新增内置脱敏策略 `PasswordMaskStrategy`：规则类型 `PASSWORD`，将整个值按原字符数替换为 `*`；`null` 返回 `null`、空白/空串返回等长空串；不配置 `prefix`/`suffix`，携带非空值时在规范化阶段报业务错误。
- `dict-spring-boot-starter` 的 `DictAutoConfiguration` 注册 `PASSWORD` 策略 Bean，使其自动参与定义校验、读取脱敏与脱敏回写保护。
- 同步更新 `dict-core` / `dict-spring-boot-starter` / RBAC 文档与框架主规格 `dict/data-dictionary` 的内置规则列表与场景；补充 `DictMaskStrategyTest` 等测试。
- 不改变已有规则行为，不新增配置项，不需要数据库结构变更；版本号保持 `0.3.1`，完成后重新 `mvn install` 供下游使用。

## Capabilities

### New Capabilities

（无）

### Modified Capabilities

- `dict/data-dictionary`: 内置脱敏规则集合由五种扩展为六种，新增 `PASSWORD` 全字符掩码规则及其配置约束与场景。

## Impact

- 代码：`dict/dict-core/src/main/java/com/cu/framework/dict/strategy/mask/PasswordMaskStrategy.java`、`dict/dict-spring-boot-starter/src/main/java/com/cu/framework/boot/dict/config/DictAutoConfiguration.java`。
- 测试与文档：`DictMaskStrategyTest`、自动装配测试、`dict-core/README.md`、`dict-spring-boot-starter/README.md`、`auth/docs/rbac-and-extension.md`。
- 规格：`openspec/specs/dict/data-dictionary/spec.md`。
- 下游：`kewen-own-usage` 的群晖密码字典配置使用 `maskConfig={"type":"PASSWORD"}`；部署前需以 `0.3.1` 重新安装本机 m2。
