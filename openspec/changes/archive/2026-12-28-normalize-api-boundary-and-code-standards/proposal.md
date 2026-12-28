# Proposal

## Why

当前项目的 Controller / Endpoint 大量直接以 MyBatis-Plus 实体（如 `SysUser`、`SysDept`、`SysRole`、`MeetingRoom`、`WorkOrder`、`Asset`）作为请求体或响应体，且不少 `Req`/`Resp` 类通过继承实体或持有实体字段把持久化模型透传到接口层。持久化字段或实体关系一旦变化，接口 JSON 契约就会被动改变，也存在请求体暴露数据库字段的风险。

同时扫描发现日志、POJO、SQL、ThreadLocal、日期格式、魔法值等一批不符合阿里 Java 编码规范的问题，需要在不改变现有接口链路和响应字段的前提下统一收口。

## What Changes

- 建立接口模型边界：Controller / Endpoint 的入参与出参不再使用持久化实体、实体子类或持有实体字段的组合对象；统一使用扁平的 `Req` / `Resp` 模型，实体转换收口到 Service / Assembler。
  - 覆盖 `auth-rbac` 的用户、部门、角色、菜单 API / 路由接口，以及 `sample/auth-rbac-boot-sample`、`sample/auth-rbac-security-boot-sample`、`sample/auth-core-boot-sample` 中的示例端点。
  - 覆盖 `boot/storage-spring-boot-starter`、`basic-support` 中直接返回内部模型或 raw `Result` / `Object` 的接口；在保持原响应形状的前提下补齐显式类型。
  - 保持现有端点路径、JSON 字段名、字段嵌套关系及特殊序列化行为兼容（例如 `SysMenuApi.id` 的字符串序列化、列表/分页的轻量响应结构、README 中已声明的响应约定）。
  - **BREAKING**（仅限代码层类型）：Controller 方法签名、`Req` / `Resp` 基类关系以及依赖实体继承的测试/调用方需同步调整；对外 HTTP 路径与 JSON 形状保持不变。
- 增加边界回归测试：静态/反射检查确保 Controller 入出参不出现实体类型，并补充关键接口 JSON 字段兼容断言。
- 清理其他规范问题：
  - 主代码 `System.out` 改为 SLF4J；日志拼接改为参数化占位符。
  - 实体补 `toString`；移除 DTO / VO 属性默认值；修正布尔 `is` 前缀命名、枚举命名和字符串 `==` 比较。
  - sample Mapper 的 `select *` 改为显式字段列表。
  - 处理废弃 `TokenSessionRequestFilter` 的 `ThreadLocal` 未清理、`SimpleDateFormat` 重复创建、魔法值、通配符 import、无 method 限定的 `@RequestMapping` 等。
  - 梳理 `@Autowired` 字段注入、缺少声明式校验等偏风格问题，按任务分小批次处理。
- 同步更新受影响的 `README`、`auth/docs/annotations.md` 及示例说明。

## Capabilities

### New Capabilities

- `basic/api-model-boundary`: 约束 HTTP 接口的请求体与响应体不得直接或间接暴露持久化实体，同时要求既有对外 JSON 契约在模型收口后保持兼容。

### Modified Capabilities

（无：本变更不改变既有 capability 的行为要求，`basic/request-response-contract` 等既有契约保持有效。）

## Impact

- 代码模块：
  - `auth/auth-rbac`
  - `boot/storage-spring-boot-starter`
  - `basic-support`
  - `sample/auth-core-boot-sample`
  - `sample/auth-rbac-boot-sample`
  - `sample/auth-rbac-security-boot-sample`
  - `sample/basic-boot-sample`（raw `Result` / `Object` 返回类型）
  - `sample/tenant-boot-sample`（示例端点返回类型）
  - `auth/auth-rbac-spring-boot-starter`、`auth/auth-rbac-security-spring-boot-starter` 及基础模块中与新 DTO 相关的方法签名
- 接口：路径与 JSON 字段保持不变；Java 层方法签名、DTO 类型和部分响应泛型声明变化。
- 数据与依赖：不涉及数据库表结构、Maven 依赖或外部服务协议变更。
- 文档与测试：更新相关 README、示例文档与接口测试；新增边界静态检查测试。
