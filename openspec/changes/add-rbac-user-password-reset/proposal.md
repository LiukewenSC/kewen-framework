# Proposal

## Why

`auth-rbac` 已提供用户新增、修改、删除、部门归属与当前用户自助改密端点，但缺少管理员重置任意用户密码的能力。使用方（如 `kewen-own-usage`）通过 `/rbac/user/add` 新增用户时不会创建 `sys_user_credential` 凭证，导致账号无法登录；管理侧也需要在用户忘记密码时指定新密码或由后台生成密码。

## What Changes

- 在 `auth-rbac` 的 `RbacUserController` 新增 `POST /rbac/user/resetPassword`，标注 `@AuthMenu` / `@AuthMenuDoc`，启动时自动登记为 `/rbac/user` 子节点并继承父权限。
- 新增请求模型 `UserResetPasswordReq`（`userId` 必填、`password` 可选）与响应模型 `UserResetPasswordResp`（`generated`、`password`）；不直接接收或返回数据库实体。
- 在 `RbacOrganizationService` 新增重置密码服务方法：校验用户存在、指定密码长度 6–64 位、密码为空时用 `SecureRandom` 生成 12 位无易混字符密码、使用 `PasswordEncoder` 编码后 upsert `sys_user_credential`（不存在则插入并 `enabled=1`，存在则只更新密码）。
- `AuthRbacConfig` 为 `RbacOrganizationService` 注入 `PasswordEncoder`（该 Bean 已由登录安全 starter 提供，也是 `RbacCurrentUserService` 的既有依赖）。
- 第一版不改动 `enabled`、锁定截止时间，也不强制失效目标用户已有会话。
- 更新 `auth-rbac` README 管理端点说明，并补充服务层与端点测试。

## Capabilities

### New Capabilities

- `auth/rbac-user-password-reset`: RBAC 管理员重置用户密码端点契约：路径与权限继承、请求/响应模型、指定密码规则、后台生成密码、凭证 upsert 与状态保留语义。

### Modified Capabilities

（无）

## Impact

- 代码：`auth/auth-rbac` 的 `RbacUserController`、`RbacOrganizationService`、新增请求/响应模型与测试；`auth/auth-rbac-spring-boot-starter` 的 `AuthRbacConfig` Bean 装配。
- 接口：新增 `POST /rbac/user/resetPassword`；既有 `/rbac/user/*` 接口行为不变。
- 依赖：`RbacOrganizationService` 构造器新增 `PasswordEncoder` 参数，需同步更新 `AuthRbacConfig` 与测试中的构造调用。
- 数据：复用现有 `sys_user_credential` 表，无 DDL 变更。
- 文档：`auth/auth-rbac/README.md` 端点表增补新路径。
