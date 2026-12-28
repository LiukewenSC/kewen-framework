# Design

## Context

见 `proposal.md` 的 Why。当前约束：

- `auth-rbac` 的列表/分页接口直接返回 MyBatis-Plus 实体，详情接口的 `Resp` 与请求 `Req` 通过继承实体携带字段；两个 RBAC sample 和 `auth-core-boot-sample` 同样把实体或持久化行模型暴露在 Controller 签名上。
- 现有接口的 JSON 字段形状已被 README、示例与测试依赖，例如 `auth/auth-rbac/README.md` 声明列表/分页保持“原始轻量实体响应”，`RbacOrganizationEndpointsTest` 断言既有端点路径必须保留，`RbacMenuApiControllerTest` 直接构造 `MenuApiSaveReq` 并调用其 setter。
- `SysMenuApi.id` 使用 `@JsonSerialize(using = ToStringSerializer.class)`，菜单树响应还包含 `children` 与 `authObject`。
- 工作区已有未提交的 `add-rbac-user-password-reset` 相关改动，改造时需避免覆盖或混入无关修改。
- 项目未引入 MapStruct 等对象映射依赖，现有转换主要使用 `BeanUtil.toBean` / `BeanUtil.toList` 或服务内装配方法。

## Goals / Non-Goals

**Goals:**

- 让所有 HTTP 接口使用扁平的接口请求/响应模型，与持久化实体完全解耦。
- 保持既有 HTTP 路径、方法、JSON 字段名/类型/嵌套结构及特殊序列化行为兼容。
- 逐步清理明确的阿里规约问题，不改变业务行为。
- 用自动化测试守住接口边界与关键 JSON 契约。

**Non-Goals:**

- 不改变数据库表结构、SQL 语义或业务权限判定逻辑。
- 不调整接口路径、HTTP 方法、错误码与统一响应信封语义。
- 不引入新的对象映射库或新框架依赖。
- 不新增静态检查插件/构建门禁；本次先通过测试守住边界，后续可单独引入 checkstyle/spotbugs。
- 不把接口响应字段“顺手精简”；如需裁剪字段，属于对外契约变更，另行讨论。

## Decisions

### 1. 使用扁平 DTO，而不是继承实体或 `@JsonUnwrapped`

选择为每类接口定义扁平的 `Req` / `Resp` 类：

- `auth-rbac` 继续放在 `model/req`、`model/resp` 下：
  - 轻量列表/分页响应新增 `UserBasicResp`、`DeptBasicResp`、`RoleBasicResp`，字段与当前实体响应一致，保证 `/list`、`/page` 不多出摘要字段。
  - 详情响应 `UserResp`、`DeptResp`、`RoleResp` 改为扁平类；`UserResp.roles` 改用角色摘要响应模型（字段与当前 `SysRole` 暴露的字段一致）。
  - 菜单响应 `MenuRouteResp`、`MenuApiResp`、`MenuApiAndAuthResp` 改为扁平类，保留 `children`、`authObject` 等结构与 `id` 的字符串序列化注解。
  - 请求模型扁平化：`UserAddReq`、`MenuApiSaveReq` 去掉实体继承；新增/补齐 `UserUpdateReq`、`DeptAddReq`、`DeptUpdateReq`、`RoleAddReq`、`RoleUpdateReq`，只声明接口接受的字段。更新类请求仍保留 `id` 字段并延续现有必填校验行为。
- 两个 RBAC sample：`MeetingRoomResult`、`MeetingRoomUpdateReq`、`MeetingRoomAddReq`、`MeetingRoomUpdatePrimaryAuth` 改为扁平模型或在确认无引用后删除；`MeetingRoomUpdateReq` 继续实现 `DataIdCarrier<Long>`。`TestauthAnnotationBusiness`、`SampleBusiness` 的查询接口改用独立响应模型。
- `auth-core-boot-sample`：`Asset`、`WorkOrder`、`MenuApiPO` 对应新增响应模型，Mapper 仍返回实体/行模型，转换在 Controller 或示例 Service 边界完成。
- `storage`：`FileInfo` 保留为内部模型，新增 `FileInfoResp` 作为接口响应模型，保留 `fileId/fileName/url/size` 字段；`FileStorageEndpoint`、`FileStorageCallbackEndpoint` 的 raw `Result` 补齐泛型，`uploadCallback` 仍回显请求模型。
- `basic-support` 与其他 sample：raw `Result` / `Object` 改为显式具体类型；`TestAuthAnnotationController` 中原本不入信封的探针端点保持直接返回形状，只把元素类型换成非实体响应模型。

理由：继承实体或 `@JsonUnwrapped` 仍把接口字段与持久化实体绑定，实体字段变化会穿透接口；扁平类虽然样本量增加，但契约显式、可测试、可长期演进。替代方案（继续继承但加 `@JsonIgnore`）无法解决字段漂移和请求体过绑定问题，不采用。

### 2. 转换策略：简单平铺复用现有 Bean 工具，嵌套摘要显式装配

- 单纯字段平铺的转换沿用 `BeanUtil.toBean` / `BeanUtil.toList`，减少重复样板。
- 带嵌套摘要、权限对象、需要额外排序/去重的转换沿用并扩展现有服务装配方法（如 `RbacOrganizationService.toUserResps` / `toRoleResps` / `toDeptResps`），显式构造嵌套摘要。
- 请求 DTO 转实体在 Service 中完成，继续使用现有 `BeanUtil.toBean` 或显式构造实体；敏感持久化字段不由请求 DTO 携带。
- 若 DTO 去掉属性默认值，装配方法必须显式设置空集合/空计数，保证 JSON 仍输出 `[]` 等原形状，而不是变成 `null`。

### 3. 兼容现有 JSON 契约作为硬约束

- 保留所有现有 Controller/Endpoint 路径、方法名及关键参数绑定方式；新增 DTO 时保持字段名一致，特别是：
  - `SysMenuApi.id` 的字符串序列化行为需要在扁平菜单响应模型上保留。
  - `UserResp` 的 `depts`、`roles` 嵌套结构与排序/去重语义不变。
  - `DeptResp` / `RoleResp` 的 `userCount` 字段不变。
  - 轻量 `/list`、`/page` 响应不追加详情摘要字段。
- 对原本直接返回 `Object` / `List` 的探针端点，不强行套上 `Result` 信封，保持响应形状不变，仅替换返回的模型类型。
- 关键接口增加字段集合/序列化测试，避免 DTO 漏字段或改变 `null`/空数组语义。

### 4. 边界回归测试采用模块内自包含扫描

在每个受影响模块（`auth-rbac`、`storage`、`basic-support`、各 sample）增加轻量 JUnit 测试：

- 扫描模块内 `@RestController` / 控制器类的方法签名，递归解析参数与返回值泛型，若发现持久化实体类型则失败。
- 实体识别依据：类型位于 `.entity` / `.mp.entity` 包、标注 `@TableName`、或继承 MyBatis-Plus `Model`；同时递归检查接口 DTO 的字段类型，防止“DTO 持有实体”绕过。
- 对关键接口补充序列化断言（字段名、`id` 为字符串、列表/分页形状）。

理由：跨模块共享 test-jar 会引入额外构建配置；模块内测试简单直接、随模块独立运行。

### 5. 其他规范清理按低风险批次推进

- 日志：`System.out` 全部替换为 SLF4J；拼接日志改为 `{}` 占位符，文件回调日志避免输出整段请求载荷；`AsyncConfig` 的异步异常处理器改为记录异常而非 stdout。
- POJO：实体补 `@ToString`，但对 `SysUserCredential.password`、`SecurityUser.password`/`token` 等敏感字段使用 `@ToString.Exclude`；DTO 属性默认值移除时同步在装配/工厂处显式初始化。
- 命名与比较：`MenuTypeConstant.MenuType`/`AUTH_TYPE` 改为 UpperCamelCase；布尔 `is` 前缀字段在无外部绑定契约处重命名；`StorageProperties.isPublic` 因 `cu.storage.is-public` 是已文档化配置键，需通过兼容别名/显式配置属性名保留原键绑定，不能静默改名破坏配置；`MarkdownUtil` 的 `==`/`!= ""` 改用字符串工具方法。
- SQL：sample Mapper 的 `select *` 改为明确列清单，确保列与现有实体字段映射一致。
- 并发/日期/魔法值：保留 `TenantContext`、`DemoUserContext` 现有 `finally remove()` 模式；`TokenSessionRequestFilter` 保留公开类以兼容二进制调用方，消除静态 `ThreadLocal` 残留（改为请求实例状态或在 `finally` 清理）；日期格式提取 `DateTimeFormatter` 常量并替换 `SimpleDateFormat`；`DeptRole` 等位置魔法值提取为有语义常量。
- 风格项：通配符 import 展开；`@RequestMapping` 补明确 method；请求 DTO 在保持现有校验行为的前提下补声明式校验；`@Autowired` 字段注入改造放在独立批次，避免与接口模型改造混淆。

## Risks / Trade-offs

- [DTO 漏字段导致 JSON 契约变化] → 为关键 DTO 增加字段集合/序列化测试，并以现有实体字段作为基线逐项核对。
- [移除 DTO 默认值导致空数组变 `null` 或嵌套对象缺失] → 装配与工厂方法显式初始化，测试断言空集合/空摘要仍按原形状输出。
- [菜单 `id` 序列化或摘要嵌套结构变化] → 扁平响应模型保留 `@JsonSerialize`，迁移前后对菜单树与详情接口做 JSON 断言。
- [实体 `toString` 泄漏密码/token] → 敏感字段标注 `@ToString.Exclude`，并补测试/审查确认。
- [`StorageProperties.isPublic` 改名破坏配置绑定] → 保留 `cu.storage.is-public` 兼容绑定并更新配置文档说明，必要时提供旧键兼容期。
- [未提交的密码重置改动被覆盖] → 分批修改、提交前用 `git diff` 核对，不触碰无关文件与无关行。
- [全仓库清理 diff 过大] → 按“接口边界 → POJO/日志/SQL/并发 → 风格与文档”分批，每批可独立测试和回滚。

## Migration Plan

1. `auth-rbac` 接口模型边界改造与边界/JSON 测试，同步更新其 README 与管理端点说明。
2. 两个 RBAC sample 与 `auth-core-boot-sample` 接口模型边界改造，保持端点与 JSON 形状。
3. `storage`、`basic-support` 及 basic/tenant sample 的显式返回类型改造。
4. 其他规范清理：日志 → POJO/命名/字符串比较 → SQL/ThreadLocal/日期/魔法值 → 风格项。
5. 运行相关模块测试与全量受影响模块构建；检查 `git diff` 确认无契约意外变化。
6. 若需回滚，按批次 revert；本变更无数据库迁移和持久化数据变更。
