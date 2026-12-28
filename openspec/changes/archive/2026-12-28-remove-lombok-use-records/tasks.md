# Tasks

## 1. 基础与共享能力（basic / basic-support）

- [x] 1.1 在 JDK 21 下运行 `mvn -pl basic test`、`mvn -pl basic-support -am test` 记录改造前基线；验证：基线测试全部通过并记录结果，作为后续对比依据。
- [x] 1.2 去除 `basic` 核心公共模型的 Lombok：`Result`、`TraceResult`、`PageResult`、`PageReq`、`IdReq`、`IdsReq` 手写与原 Lombok 生成签名一致的 getter/setter、构造器与静态工厂，保留 `errorType` 的 `@JsonInclude(NON_NULL)`、`PageReq.getOffset()` 与 `TraceResult extends Result`；验证：`mvn -pl basic test` 通过且公开方法签名无删除或改名。
- [x] 1.3 去除 `basic` 其余 Lombok 使用：`TraceRequestFilter`、`RequestLoggerFilter` 改手写 SLF4J logger；`RequestLogger` 手写 getter/setter 与链式 setter；`RegUtil.MarkdownImage` 改为 record；清理未使用 import；验证：`mvn -pl basic test` 通过且 `rg -n "import lombok" basic/src` 无输出。
- [x] 1.4 在 `basic` 补充 record 转换与响应契约回归测试：覆盖 `BeanUtil.toBean`/`toList` 以 record 为目标的字段转换、`Result`/`TraceResult` 成功与失败 JSON 形状（`errorType` 省略、`data:null` 保留）；验证：新增测试随 `mvn -pl basic test` 通过。
- [x] 1.5 去除 `basic-support` 的 Lombok：`FangTangMessageDTO`、`TodayStatisticResp` 改为 record；`MybatisPageExecutor.Query` 手写链式访问器；`PageUtil`、`MybatisPageExecutor` 清理无用 import；`SysRequestLog` 手写 getter/链式 setter/toString；`RequestLogService`、`BasicSupportEndpoint` 改显式构造器；同步更新调用方与 `MdKillerTest`；验证：`mvn -pl basic-support -am test` 通过且 `rg -n "import lombok" basic-support/src` 无输出。

## 2. 认证与权限模块（auth-core / auth-rbac / auth-rbac-security starter）

- [x] 2.1 去除 `auth-core` 的 Lombok：`AbstractIdNameFlagAuthEntity` 手写 getter/setter（保留已有按 ID 的 equals/hashCode）；`AuthDataDO`、`CurrentUser`、`AuthDataTable`、`AuthRange`、`MenuApiEntity` 手写访问器与链式 setter；`MybatisDataRangeInterceptor` 改 SLF4J logger；验证：`mvn -pl auth/auth-core -am test` 通过（含 `AuthRangeStatementScopeTest` 等）。
- [x] 2.2 将 `auth-rbac` 的 `model/req`、`model/resp` 与 `UserAuthObject` 迁移为 record，调整 `from`/`toEntity` 与服务层组装逻辑（含 `UserResp` 的 `depts`/`roles` 完整构造），更新 `RbacOrganizationService`、`DefaultSysAuthMenuComposite` 等调用点；验证：`mvn -pl auth/auth-rbac -DskipTests compile` 通过。
- [x] 2.3 去除 `auth-rbac` 其余 Lombok：`composite/model` 权限对象手写 getter/setter 与 `equals`/`hashCode`（保持 `callSuper` 语义）；`auth-rbac` 下的 MyBatis-Plus 实体手写 getter/链式 setter/toString（`SysUserCredential` 排除 `password`）；`Rbac*Controller`、`RbacOrganizationService`、`SysUserCompositeImpl` 等改为显式构造器与手写 logger；验证：`mvn -pl auth/auth-rbac -DskipTests compile` 通过。
- [x] 2.4 更新并补充 `auth-rbac` 测试：`ApiJsonContractTest` 改用 record component 检查响应字段并与实体字段比对；更新使用无参构造/setter 构造请求的 controller/service 测试；补充 record 的 `BeanUtil` 转换与校验消息断言；验证：`mvn -pl auth/auth-rbac -am test` 通过。
- [x] 2.5 去除 `auth-rbac-security-spring-boot-starter` 的 Lombok：`RbacSecurityUserDetailsService` 手写 setter 并保持现有配置注入方式；`RbacCurrentUserResp` 改为 record 并调整 `of` 工厂与端点；更新 `RbacCurrentUserEndpointTest` 等访问器调用；验证：`mvn -pl auth/auth-rbac-security-spring-boot-starter -am test` 通过。

## 3. 登录与存储启动器（boot 模块）

- [x] 3.1 去除 `login-security-spring-boot-starter` 的安全主体与配置类 Lombok：`SecurityUser` 手写 fluent 访问器与 `toString`（排除 `password`/`token`）；`SamlSecurityUser`、`Oauth2SecurityUser` 手写访问器与 `equals`/`hashCode(callSuper = true)`；`SecurityUserAuthority` 清理未使用 import；所有使用 Lombok 的配置属性类（含嵌套类与默认值）手写 getter/setter；验证：`mvn -pl boot/login-security-spring-boot-starter -DskipTests compile` 通过。
- [x] 3.2 将 login 模块纯数据模型迁移为 record：`LoginOptions`（含嵌套 `Password`/`Sso`）及 `LoginOptionsFactory`；`LoginSuccessResult` 调整工厂并修改 `JsonAuthenticationSuccessHandler` 构造时机；更新 `LoginOptionsFactoryTest`、`LoginSuccessResultTest` 等测试；验证：`mvn -pl boot/login-security-spring-boot-starter -am test` 通过。
- [x] 3.3 去除 login 模块其余 Lombok：`SecurityConfig`、`SessionConfig`、`PasswordSecurityConfig`、`Oauth2Config`、`SamlConfig` 等 `@RequiredArgsConstructor` 类改显式构造器；`PropertiesUrlSecurityCustomizer` 等 `@Slf4j` 类改 SLF4J logger；验证：`rg -n "import lombok" boot/login-security-spring-boot-starter/src` 无输出且模块测试通过。
- [x] 3.4 去除 `storage-spring-boot-starter` 的 Lombok：`UploadBO`、`PreUploadTokenBO`、`PreUploadTokenResp`、`UploadCallbackReq`、`PreUploadTokenReq`、`FileInfoResp`、`FileInfo` 改为 record 并更新 `DefaultFileStorageProcessor`、`QiNiuStorageTemplate` 等构造点；storage 持久化实体手写 fluent getter/setter/toString；`StorageAutoConfiguration`、`FileStorageEndpoint`、`FileStorageCallbackEndpoint`、`FileResponseBodyAdvance`、`DefaultFileStorageProcessor`、`QiNiuStorageTemplate` 改显式构造器/logger；更新 `QiNiuStorageTemplateTest`、`FileInfoRespContractTest`；验证：`mvn -pl boot/storage-spring-boot-starter -am test` 通过且模块源码无 `import lombok`。
- [x] 3.5 去除 `basic-spring-boot-starter` 的 Lombok：`AsyncConfig` 改显式构造器；`FangTangProperties` 手写 getter/setter；验证：`mvn -pl boot/basic-spring-boot-starter -am test` 通过且源码无 `import lombok`。

## 4. 示例模块（sample）

- [x] 4.1 更新 `basic-boot-sample`：`ValidatedReq`、`LocalDateParam` 改为 record；`AsyncService`、`SpringBootLifeCycleListener` 改 SLF4J logger；更新 `ValidatedTestControllerTest`、`JacksonSerializerControllerTest` 等测试，验证校验消息与日期对象属性绑定仍符合 `request-response-contract`；验证：`mvn -pl sample/basic-boot-sample -am test` 通过（若 `LocalDateParam` record 绑定不满足契约则回退为手写访问器普通类并在任务中记录原因）。
- [x] 4.2 更新 `auth-core-boot-sample`：`DemoRequests` 内部类迁移为 record 并实现 `DataIdCarrier`；响应模型（`WorkOrderResp`、`AssetResp`、`TableCountResp`、`MenuApiPOResp`、`ExecutionLogResp`、`AuthDataRowResp`）改 record；`WorkOrder` 等实体与 `DemoAuthObject`/`DeptRole` 等手写访问器；web/service 类改显式构造器；更新 `ApiJsonContractTest`、`DemoInheritAuthObjectTest`、`AuthRangeStartupFailureTest` 等测试及 `BeanUtil` 转换；验证：`mvn -pl sample/auth-core-boot-sample -am test` 通过。
- [x] 4.3 更新 `auth-rbac-boot-sample` 与 `auth-rbac-security-boot-sample`：模型（`MeetingRoom*`、`TestauthAnnotationBusinessResp`、`SampleBusinessResp`、`MeetingRoomResult`）改 record 并调整 `from` 工厂；MP 实体手写 fluent 访问器；controller/service/serviceImpl 改显式构造器；测试 DTO `SysMenuTemplate` 去除 Lombok；更新 `ApiJsonContractTest` 与 controller 测试；验证：`mvn -pl sample/auth-rbac-boot-sample,sample/auth-rbac-security-boot-sample -am test` 通过。

## 5. 代码生成器与文档

- [x] 5.1 修改 `other/code-generator`：删除 `CodeGenerator` 的 `.enableLombok()`；清理 `entity.java.vm` 中 Lombok import/注解/条件分支，固定生成手写 getter/setter、链式 setter、`toString`，保留 `@TableName`/`@TableId`/`@TableField`/`@Version`/`@TableLogic`；删除该模块 POM 的 Lombok 依赖；验证：`mvn -pl other/code-generator -am -DskipTests package` 通过，`rg -n "lombok" other/code-generator` 无输出，检查模板仍生成链式 setter 与 toString。
- [x] 5.2 更新文档：`README.md`、`README.en.md` 工具表移除 Lombok；新增变更/升级说明记录两处 **BREAKING**（`basic` 不再传递 Lombok；公共纯数据模型改用 record 访问器，JSON 契约不变）；验证：文档不再把 Lombok 列为框架工具项，且升级说明覆盖两处破坏点。

## 6. 依赖清理、防线与集成验证

- [x] 6.1 删除 `basic/pom.xml`、`auth/auth-core/pom.xml`、`other/code-generator/pom.xml` 中的 Lombok 依赖声明；验证：`rg -n "lombok" --glob "pom.xml"` 无输出且 JDK 21 下 `mvn -B -DskipTests compile` 通过。
- [x] 6.2 新增 `scripts/check-no-lombok.sh`，扫描全仓 POM、Java 源码、Velocity 模板与 README 中的 Lombok 依赖/import/注解/输出，失败时列出位置；验证：正常情况下脚本退出 0，并临时插入一行 `import lombok.Data;` 确认脚本报错（验证后移除）。
- [x] 6.3 完整集成验证：JDK 21 下执行 `mvn -B clean test`（全模块）、`bash scripts/check-no-lombok.sh`、`bash scripts/check-config-docs.sh`（确认配置元数据未受手写访问器影响），并执行 `mvn -B dependency:tree -Dincludes=org.projectlombok:lombok` 确认依赖树无 Lombok；验证：上述命令全部通过且无 Lombok 违规输出。

## Workflow follow-up

- 实现完成并通过评审后，归档本变更并将 `build/lombok-free-codebase` 规范同步到主规范。
