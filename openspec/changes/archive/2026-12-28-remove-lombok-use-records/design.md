# Design

## Context

需求与范围见 `proposal.md`。当前技术前提：

- 编译基线 JDK 21（`maven.compiler.release=21` 且已开启 `-parameters`），Spring Boot 4.1.2 / Spring Framework 7 / Jackson 3。
- 160 个 Java 文件使用 Lombok：`@Data` 109、`@RequiredArgsConstructor` 32、`@Accessors` 31、`@Setter` 26、`@Getter` 25、`@ToString` 21、`@Slf4j` 12、`@EqualsAndHashCode` 8；无 `@Builder` / `@Value` / `@SneakyThrows` 等其他注解，也无 `lombok.config`。
- Lombok 只在 `basic`、`auth/auth-core`、`other/code-generator` 三处 POM 声明；`basic` 为 `compile` 作用域，因此所有框架模块和下游项目都通过传递依赖拿到 Lombok。版本由根 POM 导入的 Spring Boot BOM 管理，`cu-dependencies` 未显式声明 Lombok。
- 既有契约由 `basic/api-model-boundary`、`basic/request-response-contract`、各 sample 的 `ApiJsonContractTest` 以及 `LoginSuccessResultTest`、`SecurityUserToStringTest`、`EntityToStringTest` 等测试守卫。
- `other/code-generator` 的 `entity.java.vm` 已存在 `!entityLombokModel` 分支，会按 `chainModel` 生成 getter/setter、链式 setter 与 `toString`；当前只是 `CodeGenerator` 显式调用了 `.enableLombok()`。

## Goals / Non-Goals

**Goals:**

- 框架模块、示例模块、测试与代码生成器产物完全不再依赖 Lombok。
- 纯数据模型改用 record，同时保持既有 JSON 字段、校验与序列化行为。
- 持久化实体、权限/安全模型、配置属性、核心公共模型保持普通类，并维持既有公开方法签名与运行时语义（含链式 setter、敏感字段排除、`equals`/`hashCode`）。
- 提供可重复执行的校验，防止 Lombok 重新进入 POM、源码或生成模板。

**Non-Goals:**

- 不把 MyBatis-Plus/MyBatis 持久化实体、权限对象继承体系、`SecurityUser` 继承体系、配置属性类或核心公共信封/分页模型改造成 record。
- 不改变 HTTP 路由、统一响应信封、`traceId`、`errorType`、日期格式、校验消息格式或接口模型边界。
- 不替换 fastjson/`BeanUtil`，也不顺带修复代码生成器模板中既有的 Swagger 注解遗留。
- 不为 record 模型新增 Lombok 替代库（MapStruct、Immutables、AutoValue 等）。

## Decisions

### 1. Record 判定规则

只有同时满足以下条件的数据模型才改为 record：无继承层级、无 `newInstance()` 无参反射要求、无持久化结果映射要求、创建后不再被 setter 回填变更、仅作为 JSON/参数/内部值载体使用。

- **改为 record**：`auth-rbac` 的 `model/req`、`model/resp` 与 `UserAuthObject`；sample 的请求/响应/结果模型（`MeetingRoom*`、`SampleBusinessResp`、`TestauthAnnotationBusinessResp`、`WorkOrderResp`、`AssetResp`、`TableCountResp`、`MenuApiPOResp`、`ExecutionLogResp`、`AuthDataRowResp`、`DemoRequests` 内部请求类、`ValidatedReq`、`LocalDateParam` 等）；storage 的 `UploadBO`、`PreUploadTokenBO`、`PreUploadTokenResp`、`UploadCallbackReq`、`PreUploadTokenReq`、`FileInfo`、`FileInfoResp`；login 的 `LoginOptions`（含嵌套 `Password`/`Sso`）、`RbacCurrentUserResp`、`LoginSuccessResult`；`basic-support` 的 `TodayStatisticResp`、`FangTangMessageDTO`；`basic` 的 `RegUtil.MarkdownImage`；测试辅助 DTO（`SysMenuTemplate`、`TreeUtilTest.TTree` 等）按同样规则处理。
- 创建后被回填的纯响应模型做小型重构后 record 化：
  - `LoginSuccessResult` 把 `token`、`loginTime` 纳入构造/静态工厂，由成功处理器在拿到 session 与时间后一次构造。
  - `MeetingRoomResult.from` 在构造时生成 `authObject`，控制器后续填充的是 `authObject` 内部状态，不修改结果对象本身；未使用的可变回调重载同步移除或改为返回新对象。
  - `UserResp` 的 `depts`/`roles` 由服务层回填，改为带完整组件参数的构造/静态工厂（或返回副本的 `withDepts/withRoles`），不做可变 setter。
- **保持普通类**：全部 19 个 MyBatis-Plus 实体及示例 MyBatis XML 行实体（`WorkOrder` 等）、`AbstractIdNameFlagAuthEntity`/`AbstractAuthObject` 及其子类（`User`、`Role`、`Dept`、`SimpleAuthObject`、`UserAuthInfo`、`DemoAuthObject` 等）、`SecurityUser`/`SamlSecurityUser`/`Oauth2SecurityUser`、`SecurityUserAuthority`（已有手写构造器）、9 个使用 Lombok 的配置属性类、`AuthDataDO`、`CurrentUser`、`AuthRange`、`AuthDataTable`、`MenuApiEntity`、`RequestLogger`、`MybatisPageExecutor.Query`、实现 `TreeUtil.TreeBase` 且由 `TreeUtil` 回填 `children` 的树形响应模型（`MenuApiResp`、`MenuApiAndAuthResp`、`MenuRouteResp`）及继承 `SysMenuRoute` 的测试 DTO `SysMenuTemplate`，以及核心公共模型 `Result`、`TraceResult`、`PageResult`、`PageReq`、`IdReq`、`IdsReq`。

备选方案：把 `AuthDataDO`/`UserAuthObject` 等也全部 record 化或把核心信封一起 record 化。实测 `Result`/`TraceResult` 存在继承与 `ResponseBodyAdvice` 类型判定耦合，`PageReq`/`IdReq` 等是下游公开 API；按用户确认的方案 A，这些类型保持普通类并手写同名访问器，以把破坏面限制在纯数据模型。

### 2. 去 Lombok 的等价代码生成策略

对保留为 class 的类型，手写与 Lombok 生成结果等价的公开成员：

- `@RequiredArgsConstructor` → 显式构造器；只接收原 `final` 字段，保持 Spring 构造注入。
- `@Slf4j` → `private static final Logger log = LoggerFactory.getLogger(X.class);`，与仓库现有手写 logger 风格一致。
- `@Data`/`@Getter`/`@Setter`/`@Accessors(chain = true)` → 手写 getter/setter；Lombok 生成链式 setter 的类继续返回当前类型 `this`（实体、`SecurityUser`、`CurrentUser`、`AuthRange`、`AuthDataTable`、`MenuApiEntity`、`RequestLogger`、`PreUploadToken*` 等），已有的 `new SysUser().setUsername(...).setName(...)` 调用点与测试无需改写。`SecurityUser` 仍保留 `@Override` 的 `UserDetails` 方法及 `Boolean isEnabled()` 语义。
- `@ToString` → 手写 `toString()`；`SysUserCredential` 排除 `password`，`SecurityUser` 排除 `password`、`token`，保持 `EntityToStringTest`、`SecurityUserToStringTest` 断言的 `field=value` 子串格式。
- `@EqualsAndHashCode` → 手写 `equals`/`hashCode`：`AbstractIdNameFlagAuthEntity` 已有的按 ID 比较逻辑不动；`callSuper = true` 的子类把父类字段纳入比较并保持对称性/子类判定语义，`DemoAuthObject` 保持 `callSuper = false`。
- 需要无参构造与反射实例化的权限实体（`AbstractAuthObject` 启动时通过 `newInstance()` 登记 `IFlagAuthEntity`）、MyBatis-Plus 实体与配置属性类保留无参构造器。
- 迁移时可借助 Lombok `delombok` 一次性展开作为对照，但提交物必须是纯 Java 源码且不引入 Lombok 构建配置。

备选方案：直接删除注解并手写/IDE 生成访问器；对复杂 `equals`/`hashCode` 与 `@Accessors` 语义以 `delombok` 输出做校验，避免语义漂移。

### 3. 序列化、绑定与转换兼容

- Jackson 3 原生支持 record 序列化/反序列化与 record component 上的校验注解；字段名与 record component 同名，既有 JSON 字段集合保持不变。
- 已用本仓依赖的 `com.alibaba:fastjson:2.0.66`（fastjson2 兼容层）做最小验证：record 的 `JSON.toJSONString` / `JSON.parseObject` 均可用，`BeanUtil.toBean`/`toList` 仍可把实体转换为 record、把 record 转换为实体。保留 `BeanUtil` 实现，不切换到 Jackson；在相关模块补充 record 转换回归测试。
- 校验注解（`@NotNull`/`@NotBlank`/`@NotEmpty`/`@AssertTrue`）从字段移到 record component，保持提示文案与字段名；`GlobalExceptionHandlerAdvice` 的消息拼接逻辑不变。
- `PageReq`、`IdReq`、`IdsReq` 保持普通类，因此查询参数对象绑定（`@Validated PageReq`）不受影响。`LocalDateParam` 作为对象属性绑定的 record 依赖 Spring Framework 7 的构造器绑定；由既有 `request-response-contract`/`JacksonSerializerControllerTest` 覆盖，若验证不通过则保留该类为普通类（不影响其余 record 迁移）。
- `Result`、`TraceResult` 保持普通类且保留 `@JsonInclude(NON_NULL)` 于 `errorType`，`TraceResponseBodyAdvice`、`FileResponseBodyAdvance` 的类型判断与包装逻辑保持不变。

### 4. 代码生成器与依赖清理

- `CodeGenerator` 删除 `.enableLombok()`，保留 `.enableChainModel()`；`entity.java.vm` 删除 Lombok import/注解与条件分支，固定输出手写 getter/setter、链式 setter、`toString`，保留 `@TableName`/`@TableId`/`@TableField`/`@Version`/`@TableLogic` 等注解。
- 删除 `basic/pom.xml`、`auth/auth-core/pom.xml`、`other/code-generator/pom.xml` 的 Lombok 依赖；其余模块此前通过 `basic`/`auth-core` 传递获得 Lombok，源码清干净后无需逐个 POM 增删。
- `storage-spring-boot-starter` 的 `qiniu-java-sdk` 还通过 runtime 作用域传递了 Lombok，需要在该依赖上显式排除 `org.projectlombok:lombok`，确保框架对外依赖树不出现 Lombok。
- `cu-dependencies` 不新增或修改 Lombok 版本条目；Spring Boot BOM 仍可为下游自行声明 Lombok 提供版本管理。
- README 工具表移除 Lombok，并在变更说明/升级文档中注明两处 **BREAKING**：`basic` 不再传递导出 Lombok；纯数据模型改为 record 后访问器与构造方式改变（JSON 不变）。

### 5. 回归防线

新增 `scripts/check-no-lombok.sh`（沿用仓库现有 `scripts/check-*.sh` 模式）：扫描全仓 `pom.xml`、`*.java`、`src/main/resources/templates/*.vm` 以及 `README*.md`，发现 `org.projectlombok:lombok`、`import lombok.`、Lombok 注解引用或模板输出即失败并列出违规位置。该脚本与全仓 `mvn -B clean test`、现有契约测试共同作为验收门禁。

## Risks / Trade-offs

- [快照/泛型 record 在 fastjson 转换下的边界差异] → 已验证简单 record 与兼容层行为；对 `BeanUtil.toBean/toList` 的 record 目标补单测，复杂嵌套/泛型模型优先用显式构造器转换。
- [手写 `equals`/`hashCode` 与 Lombok 语义不一致] → 保持 `callSuper`、敏感字段排除与既有测试；迁移时以 `delombok` 输出核对，重点覆盖权限对象与安全主体。
- [record 化导致下游源码不兼容] → 在 proposal/README 明确标注 **BREAKING**；核心信封、分页、ID 请求与安全/配置类保持普通类及原签名，缩小影响面。
- [`LoginSuccessResult`、`MeetingRoomResult`、`UserResp` 等组装流程被重构] → 先改调用方与测试，再以现有接口/契约测试验证 JSON 字段集合与值不变。
- [`LocalDateParam` 等 `@ModelAttribute` 风格绑定的 record 兼容性] → 依赖 Spring 7 构造器绑定并由现有日期契约测试验证；若格式绑定/缺省语义不满足，退化为普通类，不影响本次目标。
- [160 个文件大范围改动易引入编译/行为回归] → 按 `basic` → `auth` → `boot` → `sample` → `code-generator` 的顺序分批转换并逐模块跑测试，最后移除三处 POM 依赖并跑全仓门禁。

## Migration Plan

1. 按模块把 Lombok 注解替换为手写代码，并把纯数据模型迁移为 record；同步更新对应模块单测与契约测试。
2. 更新代码生成器模板/配置与 README。
3. 删除三处 Lombok POM 依赖，添加 `scripts/check-no-lombok.sh`。
4. 执行 `mvn -B clean test`、各 sample 契约测试与 `scripts/check-no-lombok.sh`，并确认各模块依赖树中不再出现 `org.projectlombok:lombok`。

回滚策略：本变更不涉及数据库 schema 与 HTTP 契约；按模块回退提交即可恢复原 Lombok 实现，但需同步回退对应 record/访问器调用点。
