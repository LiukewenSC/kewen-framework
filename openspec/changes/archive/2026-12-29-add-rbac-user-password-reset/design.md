# Design

## Context

- 需求范围见 `proposal.md`；行为契约见 `specs/auth/rbac-user-password-reset/spec.md`。
- `auth-rbac` 的用户管理端点在 `RbacUserController`（`@RequestMapping("/rbac/user")` + `@AuthMenu`）；服务层 `RbacOrganizationService` 已持有 `SysUserCredentialMpService` 并负责删除用户时清理凭证，由 `AuthRbacConfig` 以 `@Bean` 手工装配。
- 密码编码由登录安全 starter 提供 `PasswordEncoder` Bean（`DelegatingPasswordEncoder`，当前存量值为 `{bcrypt}$2a$...`），`RbacCurrentUserService` 已依赖该 Bean。
- `SysUserComposite.updatePassword(username, encodedPassword)` 只做 `UPDATE`，不会为无凭证用户插入记录；而 `/rbac/user/add` 当前只写 `sys_user` 与 `sys_user_dept`，所以重置密码必须直接对 `sys_user_credential` 做 upsert。
- `MenuApiGeneratorProcessor` 会收集带 `@AuthMenu` 的端点并自动登记 `sys_menu_api`；`RbacMenuApiService.fillAuthType` 对非根节点自动填「以父权限为准」，`/rbac/user/resetPassword` 会挂到现有 `/rbac/user` 节点下。
- `auth-rbac` 本身不依赖 spring-session；登录安全 starter 的 `SessionRepositoryWrapperPostProcessor` 把 `JdbcIndexedSessionRepository` 包装成仅实现 `SessionRepository` 的 `SessionRepositoryEventWrapper`，容器中无法直接注入 `FindByIndexNameSessionRepository`，因此强制失效目标会话需要跨模块改动，本期不做。

## Goals / Non-Goals

**Goals:**

- 在 `auth-rbac` 内提供可复用的管理员重置密码端点与服务，保持既有端点、模型边界和代码风格约束（构造器注入、专用 Req/Resp、无实体跨越 Controller 边界）。
- 正确处理无凭证用户（新增用户）与已有凭证用户，生成安全随机密码并只回传一次明文。
- 自动继承用户管理菜单权限，无需迁移授权数据。

**Non-Goals:**

- 不增加 `findByPrincipalName` 会话驱逐能力；不修改 `login-security-spring-boot-starter` 的会话包装器或 `SessionRepositoryEventWrapper`。
- 不改变 `/rbac/user/add` 是否创建初始凭证的既有语义；不增加用户自助改密逻辑。
- 不新增数据库表或字段，不修改既有凭证校验、锁定策略。
- 不调整前端展示或只读个人中心。

## Decisions

1. **端点层**：在 `RbacUserController` 新增 `@PostMapping("/resetPassword")`、`@AuthMenu`、`@AuthMenuDoc(name = "重置用户密码")`，入参 `@RequestBody UserResetPasswordReq`，出参 `Result<UserResetPasswordResp>`。新增 `model/req/UserResetPasswordReq`（`Long userId`、`String password`）与 `model/resp/UserResetPasswordResp`（`Boolean generated`、`String password`），不接 `SysUserCredential` 实体。
   - 备选：在 `kewen-own-usage` 自建 Controller——但重置密码属于通用 RBAC 用户管理能力，放框架可复用且权限继承机制自动生效。
2. **服务归属**：在 `RbacOrganizationService` 新增 `resetPassword(Long userId, String password)`，利用已有 `SysUserCredentialMpService` 与 `requireUser` 校验，方法加 `@Transactional(rollbackFor = Exception.class)`。不新建独立服务类，避免重复装配凭证依赖与分散用户删除/凭证维护职责。
   - `AuthRbacConfig` 为 `rbacOrganizationService` Bean 增加 `PasswordEncoder` 参数并传给构造器；同步更新直接 `new RbacOrganizationService(...)` 的测试（或其构造辅助）。
3. **密码语义**：
   - `password == null || password.trim().isEmpty()` 视为未指定，进入后台生成；指定时按原始字符串（不 trim）校验 `6 <= length() <= 64`，非法抛 `BizException`（返回非 200 业务错误）。
   - 生成：`SecureRandom` + 12 位字母数字字符集，剔除 `0/O/o/1/l/I` 等易混字符，保证包含大小写字母与数字的可用性体验（不强制复杂度校验管理员指定密码）。生成结果与管理员指定密码共用同一 `PasswordEncoder.encode` 路径。
4. **凭证 upsert**：按 `userId` 查询 `sys_user_credential`：
   - 不存在：插入 `SysUserCredential(userId, encodedPassword, enabled=true)`；
   - 存在：仅用 `LambdaUpdateWrapper` 更新 `password` 字段，不改 `enabled`、`account_locked_deadline`、`password_expired_time`，也不触碰 `sys_user`、`sys_user_dept`、`sys_user_role`。
   - 返回：管理员指定时 `generated=false, password=null`；后台生成时 `generated=true, password=生成明文`。明确不把明文写入日志。
5. **权限登记**：依赖现有启动自动登记机制，只在端点标注 `@AuthMenu`，不新增 SQL 迁移或手工菜单记录；测试验证路径与父节点/权限模式继承逻辑（可复用现有后端端点权限测试方式）。
6. **会话**：明确不在本期实现强制会话失效；`RbacOrganizationService` 不注入会话仓库，避免把 `auth-rbac` 与 spring-session 绑死。旧会话自然过期前继续有效，这与 `platform-auth` 在 `kewen-own-usage` 中记录的行为一致。
7. **文档与测试**：
   - `auth/auth-rbac/README.md` 的「管理端点」表补充 `/rbac/user/resetPassword` 说明，并在校验/生成语义处补充一行。
   - 测试覆盖：指定密码成功、自动生成成功、非法长度拒绝、用户不存在拒绝、无凭证插入（`enabled=1`）、已有凭证更新且不改其它字段、响应不含哈希、明文仅生成时返回；模型边界测试可放在现有 `RbacOrganizationEndpointsTest` / `RbacOrganizationServiceTest` 风格下。

## Risks / Trade-offs

- **[旧会话仍有效]** → 已接受：会话默认 2 天且滑动续期，重置后管理员需自行通知用户尽快重新登录；未来若需强制下线，再单独扩展 `FindByIndexNameSessionRepository` 能力。
- **[构造器签名变更]** → `RbacOrganizationService` 为框架内部 Bean（由 `AuthRbacConfig` 创建），但可能有使用方直接实例化；本期同仓库同步更新 starter 与全部测试，不保留兼容构造器，版本升级时在 README 说明。`PasswordEncoder` 已由登录安全 starter 提供，且 `rbacCurrentUserService` 已强制依赖，不会给现有使用方新增 Bean 要求。
- **[并发生成/重置竞态]** → `sys_user_credential.user_id` 唯一索引兜底，并发首次插入可能触发唯一约束失败并整体回滚，不会产生脏数据；个人项目并发概率低，可接受。
- **[生成明文出现在响应体]** → 仅管理员当前请求可见且只回传一次；服务端不记录响应体/请求体日志，前端展示后即清空状态。
- **[管理员指定密码过弱]** → 规则只限制长度 6–64、不强制复杂度，属于产品取舍；后续如需强化可只收紧校验而不改接口。

## Migration Plan

1. 修改 `auth-rbac` 模型/服务/控制器、`AuthRbacConfig` 装配与 README，本地运行模块测试。
2. 执行框架 `mvn install` 安装 `0.2.1`（或按项目发布流程升版本），再构建/启动 `kewen-own-usage` 验证端点与权限继承。
3. 回滚：代码整体回退即可；`sys_menu_api` 中自动登记的 `/rbac/user/resetPassword` 记录可保留（无调用方）或手动清理，不影响既有接口。
