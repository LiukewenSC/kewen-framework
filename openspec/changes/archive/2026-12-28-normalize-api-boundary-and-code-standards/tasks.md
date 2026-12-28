# Tasks

## 1. auth-rbac 接口模型边界

- [x] 1.1 为用户相关接口新增/改造扁平模型（轻量 `UserBasicResp`、详情 `UserResp`、`UserAddReq`、`UserUpdateReq`，角色摘要使用非实体模型），调整 `RbacUserController` 与 `RbacOrganizationService` 装配逻辑，并用 `mvn -pl auth/auth-rbac -am test` 验证 Users 相关测试通过、`UserResp` 不再继承 `SysUser` 且 `roles` 不再使用 `SysRole`。
- [x] 1.2 为角色/部门接口新增/改造扁平模型（`RoleBasicResp`、`RoleResp`、`DeptBasicResp`、`DeptResp`、`RoleAddReq`、`RoleUpdateReq`、`DeptAddReq`、`DeptUpdateReq`）并调整 Controller/Service，验证 `RbacOrganizationServiceTest` 与 `RbacOrganizationEndpointsTest` 通过且 `/role/list`、`/dept/page` 等字段仍为轻量结构。
- [x] 1.3 将 `MenuRouteResp`、`MenuApiResp`、`MenuApiAndAuthResp`、`MenuApiSaveReq` 改为扁平模型，保留 `children`、`authObject` 及 `id` 字符串序列化注解，验证 `RbacMenuApiControllerTest` 通过且 `MenuApiSaveReq` 仍保留现有 setter 调用方式。
- [x] 1.4 为 `auth-rbac` 增加 Controller 边界扫描测试（递归检查参数/返回类型/DTO 字段，禁止 `.entity`、`.mp.entity`、`@TableName`、MyBatis-Plus `Model` 类型）与关键 JSON 契约测试（用户/角色/部门轻量列表、详情摘要、菜单树），验证 `mvn -pl auth/auth-rbac -am test` 通过。
- [x] 1.5 同步更新 `auth/auth-rbac/README.md` 与相关接口注释，移除“实体响应”表述并描述独立接口模型，验证文档中的端点与响应契约与测试一致。

## 2. 两个 RBAC sample 接口模型边界

- [x] 2.1 在 `sample/auth-rbac-boot-sample` 与 `sample/auth-rbac-security-boot-sample` 中将 `MeetingRoomResult`、`MeetingRoomUpdateReq`、`MeetingRoomAddReq`、`MeetingRoomUpdatePrimaryAuth` 扁平化或删除确认无引用的模型，调整 `MeetingRoomController` / `MeetingRoomApproveController`，验证 `Result` 泛型显式、Controller 无实体出入参且对应 sample 测试通过。
- [x] 2.2 将两个 sample 的 `TestAuthAnnotationController` 中实体返回改为非实体响应模型，保持探针端点原有响应形状（无信封的仍无信封），验证两个模块的 `TestAuthAnnotationControllerTest` 等既有测试通过。
- [x] 2.3 为两个 RBAC sample 增加/更新边界扫描与关键 JSON 字段测试，验证 `mvn -pl sample/auth-rbac-boot-sample,sample/auth-rbac-security-boot-sample -am test` 通过。

## 3. auth-core sample 接口模型边界

- [x] 3.1 为示例中的 `Asset`、`WorkOrder`、`MenuApiPO` 增加独立响应模型，改造 `AssetController`、`WorkOrderController`、`DemoMetaController` 的列表/查询接口返回类型，验证不再出现 `Result<List<Asset>>`、`Result<List<WorkOrder>>`、`Result<List<MenuApiPO>>` 且既有 sample 测试通过。
- [x] 3.2 清理 `DemoMetaController` 等示例控制器中 raw `Result` / `Object` / `Result<Object>` 返回类型，改为显式载荷类型或 `Result<Void>`，保持端点路径与 JSON 形状不变，验证 `mvn -pl sample/auth-core-boot-sample -am test` 通过。
- [x] 3.3 为 `auth-core-boot-sample` 增加边界扫描测试并验证 `mvn -pl sample/auth-core-boot-sample -am test` 通过。

## 4. storage、basic-support 与 basic/tenant sample 返回类型

- [x] 4.1 在 `boot/storage-spring-boot-starter` 新增扁平 `FileInfoResp`，改造 `FileStorageEndpoint` 与 `FileStorageCallbackEndpoint` 返回显式 `Result<...>` 泛型并保持 `fileId/fileName/url/size` 字段兼容，验证 `mvn -pl boot/storage-spring-boot-starter -am test` 通过。
- [x] 4.2 将 `BasicSupportEndpoint` 的 raw `Result` 补齐泛型，并清理 `sample/basic-boot-sample`（`JacksonSerializerController`、`FilterOrderTestController`）与 `sample/tenant-boot-sample`（`TenantController`）的 raw `Result` / `Object` 返回类型，保持响应形状不变，验证相关模块测试通过。
- [x] 4.3 为 `storage`、`basic-support` 增加/更新边界扫描测试并验证相关模块测试通过。

## 5. 日志与 POJO 规约清理

- [x] 5.1 将主代码全部 `System.out` 替换为 SLF4J，`AsyncConfig` 异步异常处理器记录完整异常，log 字符串拼接改为占位符，避免在 INFO 日志强制序列化请求载荷；验证主代码 `Select-String 'System\.out|System\.err'` 无命中且相关模块测试通过。
- [x] 5.2 为缺少 `toString` 的实体补充 `@ToString`/显式 `toString`，同时对 `SysUserCredential.password`、`SecurityUser.password`/`token` 等敏感字段使用 `@ToString.Exclude`，验证编译及相关测试通过且敏感字段不会出现在 `toString` 输出。
- [x] 5.3 移除 DTO/VO 属性默认值并在装配/工厂中显式初始化（确保 `UserResp.depts/roles`、`LoginOptions.sso` 等仍输出原空集合形状），验证相关序列化/单元测试通过。
- [x] 5.4 修正 `is` 前缀布尔字段与 `MenuTypeConstant.MenuType/AUTH_TYPE` 等命名；`StorageProperties.isPublic` 通过兼容配置键 `cu.storage.is-public` 的绑定方式处理，验证配置绑定测试与 sample 启动配置仍生效。

## 6. 其他规约清理

- [x] 6.1 将 `MarkdownUtil` 中字符串 `==` / `!= ""` 比较改为 `StringUtils`/`Objects` 用法，验证 `mvn -pl basic-support -am test` 通过。
- [x] 6.2 将 sample Mapper 中 `select *` 改为显式列清单并保持映射结果一致，验证 `mvn -pl sample/auth-rbac-boot-sample,sample/auth-rbac-security-boot-sample -am test` 通过且主代码无 `@Select("select *` 命中。
- [x] 6.3 处理 `TokenSessionRequestFilter` 的静态 `ThreadLocal` 残留（保留公开类兼容二进制调用方），将日期格式收敛为 `DateTimeFormatter` 常量并替换 `SimpleDateFormat`，提取 `DeptRole` 等位置魔法值，验证相关模块测试通过。
- [x] 6.4 展开主代码通配符 import，为无 method 限定的 `@RequestMapping` 明确 HTTP 方法，并为需要声明式校验的请求 DTO 补齐校验注解（不改变既有错误响应契约），验证相关模块测试通过。
- [x] 6.5 分批将 `@Autowired` 字段注入改为构造函数注入（与接口边界改动分开提交），验证受影响模块测试通过且不影响现有自动装配顺序。
- [x] 6.6 更新受影响的 README、`auth/docs/annotations.md` 及其他示例文档中的实体请求/响应示例，验证文档中的示例代码与当前类型签名一致。

## 7. 集成验证

- [x] 7.1 运行受影响模块及全仓库测试/构建（按项目现有 Maven 方式），验证无回归，且所有新增边界扫描与 JSON 契约测试通过。
- [x] 7.2 检查 `git diff` 确认未改动无关的未提交密码重置代码，确认接口路径与 JSON 字段兼容目标达成。

## Workflow follow-up

- 实现并验证完成后运行 `openspec validate normalize-api-boundary-and-code-standards`，再按项目流程归档变更并同步主规格。
