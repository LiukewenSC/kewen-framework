# Tasks

## 1. PASSWORD 脱敏策略与装配

- [x] 1.1 新增 `dict/dict-core/src/main/java/com/cu/framework/dict/strategy/mask/PasswordMaskStrategy.java`：实现 `DictMaskStrategy`，`type()` 返回 `PASSWORD`，`normalize` 拒绝非空 `prefix`/`suffix` 并返回 `(PASSWORD, null, null)`，`mask` 对 `null` 返回 `null`、否则返回与输入等长的 `*`；验证类与 `MaskText` 同包且编译通过，行为测试在 2.1 覆盖
- [x] 1.2 在 `dict/dict-spring-boot-starter/src/main/java/com/cu/framework/boot/dict/config/DictAutoConfiguration.java` 注册 `passwordMaskStrategy()` Bean；验证自动装配测试中 `DictMaskService` 能规范化并脱敏 `PASSWORD` 规则

## 2. 测试与文档

- [x] 2.1 更新 `dict/dict-core/src/test/java/com/cu/framework/dict/DictMaskStrategyTest.java`：在策略列表注册 `PasswordMaskStrategy`，补充 `abc123 -> ******`、单字符、空串、`null` 与携带 `prefix`/`suffix` 抛业务错误的用例；验证 `mvn -q -pl dict/dict-core -am test` 通过
- [x] 2.2 更新 `dict/dict-spring-boot-starter/src/test/java/com/cu/framework/boot/dict/config/DictAutoConfigurationTest.java` 覆盖默认上下文中的 `PASSWORD` 规则规范化/脱敏；验证 `mvn -q -pl dict/dict-spring-boot-starter -am test` 通过
- [x] 2.3 同步文档与规格：`dict/dict-core/README.md`、`dict/dict-spring-boot-starter/README.md`、`auth/docs/rbac-and-extension.md` 将内置规则改为六种并说明 `PASSWORD`；核对 `openspec/changes/add-password-mask-rule/specs/dict/data-dictionary/spec.md` 与实际行为一致
- [x] 2.4 执行 `mvn install` 安装 `0.3.1` 到本机 m2并验证 `dict-core-0.3.1.jar` 含 `PasswordMaskStrategy`、`dict-spring-boot-starter-0.3.1.jar` 含更新后的 `DictAutoConfiguration`；验证下游可解析到新产物

## Workflow follow-up

- 在验收通过后归档本体变更并同步主规格 `openspec/specs/dict/data-dictionary/spec.md`。
