# Proposal

## Why

框架当前有 160 个 Java 文件依赖 Lombok，且 `basic` 以 `compile` 作用域声明 Lombok，会把注解处理器依赖传递给所有下游项目；编译器魔法还会隐藏实际生成的访问器、构造器与 `equals`/`toString` 行为。框架已完成 JDK 21 升级，纯数据载体可以直接使用语言级 record，不再需要以 Lombok 维持冗长的访问器代码。

## What Changes

- 移除框架内全部 Lombok 使用：删除 `basic`、`auth/auth-core`、`other/code-generator` 三处 POM 依赖，移除 160 个 Java 文件中的 Lombok import 与注解，改为手写构造器、SLF4J logger、访问器、`equals`/`hashCode`、`toString`。
- **BREAKING**：`basic` 不再把 Lombok 作为 compile 传递依赖暴露给下游；依赖此传递依赖的项目需要自行声明 Lombok。纯数据模型改为 record 后不再提供 `getX`/`setX`/无参构造器，下游若使用这些模型需改用 record 构造器与访问器。
- 纯数据模型改用 record：各模块的 DTO/VO/Req/Resp/BO、sample 的请求/响应/结果模型、`DemoRequests` 内部请求类、登录方式与当前用户响应、存储模型等；对创建后回填的纯响应模型做小型工厂/构造器重构后迁移，无法低成本改造的可变辅助类保留普通类。
- 保留普通类并手写与 Lombok 生成签名一致的访问器：MyBatis-Plus 持久化实体及示例 MyBatis XML 行实体、权限对象体系、`SecurityUser` 及其子类、配置属性类，以及核心公共模型 `Result`、`TraceResult`、`PageResult`、`PageReq`、`IdReq`、`IdsReq`。
- 保持既有行为：实体链式 setter、安全主体与凭证的敏感字段 `toString` 排除、权限对象的 `equals`/`hashCode` 语义、统一响应信封、日期格式、校验消息与 JSON 字段契约不变。
- 代码生成器不再启用 Lombok，实体模板不再输出 Lombok import/注解，改用现有的非 Lombok 分支生成链式 getter/setter 与 `toString`；同步清理 README 中的 Lombok 工具项，并补充回归校验防止重新引入。

## Capabilities

### New Capabilities

- `build/lombok-free-codebase`: 约束框架模块、代码生成器与纯数据模型不使用 Lombok，纯数据模型优先采用 record，同时保持持久化实体等不适用类型的普通类形态与既有对外契约兼容。

### Modified Capabilities

<!-- 无：既有 HTTP 契约、接口模型边界与 BOM 交付要求不变，本次不改动已有 spec 的要求。 -->

## Impact

- 代码：`basic`、`basic-support`、`auth/*`、`boot/*`、`sample/*`、`other/code-generator` 下约 160 个 Java 文件及 2 个测试辅助类。
- 依赖：移除 `basic`、`auth/auth-core`、`other/code-generator` 的 Lombok 声明；`cu-dependencies` 不显式管理 Lombok 版本，Spring Boot BOM 仍可为自行声明 Lombok 的下游提供版本管理。
- 代码生成：`CodeGenerator` 与 `entity.java.vm` 生成的实体不再依赖 Lombok。
- 文档与测试：README 工具表移除 Lombok；补充无反 Lombok 残留、record 迁移与既有 JSON/校验/敏感字段契约的验证；测试中大量 `new XxxReq()/new XxxResp()` 及 setter 构造需适配为 record 构造器。
- 行为：HTTP 路由、JSON 字段、统一信封、`traceId`、校验与错误分类均不改变。
