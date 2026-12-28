# Tasks

## 1. 请求响应模型与端点

- [x] 1.1 在 `auth/auth-rbac` 新增 `model/req/UserResetPasswordReq`（`userId`、`password`）与 `model/resp/UserResetPasswordResp`（`generated`、`password`），遵循现有模型风格且不引用数据库实体；验证方式：模块编译通过且响应 JSON 不含密码哈希字段。
- [x] 1.2 在 `RbacUserController` 新增 `POST /resetPassword` 端点，标注 `@AuthMenu` / `@AuthMenuDoc(name = "重置用户密码")`，委托 `RbacOrganizationService.resetPassword` 并返回 `Result<UserResetPasswordResp>`；验证方式：端点测试确认路径为 `/rbac/user/resetPassword`、固定路径无占位符、登记后父节点为 `/rbac/user` 且权限模式以父权限为准。

## 2. 密码重置服务与凭证 upsert

- [x] 2.1 为 `RbacOrganizationService` 构造器增加 `PasswordEncoder` 参数，并同步更新 `AuthRbacConfig` 的 Bean 装配及所有直接构造该服务的测试；验证方式：`auth-rbac` 与 `auth-rbac-spring-boot-starter` 编译通过。
- [x] 2.2 在 `RbacOrganizationService` 实现 `resetPassword(Long userId, String password)`：校验用户存在、空白密码自动生成 12 位无易混字符随机密码、指定密码校验 6–64 位、`passwordEncoder.encode` 后按 `userId` upsert `sys_user_credential`（无则插入 `enabled=1`，有则只更新密码字段）；验证方式：新增单元测试覆盖指定密码成功、自动生成成功、长度非法拒绝且不改原密码、用户不存在拒绝、无凭证插入、已有凭证只更新密码且保留 `enabled`/锁定截止时间。
- [x] 2.3 补充测试断言响应契约：管理员指定密码时 `generated=false` 且 `password` 为空/不返回；后台生成时 `generated=true` 且 `password` 非空可直接用于登录；任何响应与日志均不含密码哈希或请求明文（如涉及日志）；验证方式：对应单元/端点测试通过。
- [x] 2.4 更新 `auth/auth-rbac/README.md` 的「管理端点」表与相关说明，加入 `/rbac/user/resetPassword` 及权限继承、密码规则、会话不强制失效说明；验证方式：文档内容与实际端点/行为一致。

## 3. 集成验证与交付

- [x] 3.1 运行 `auth-rbac` 及 `auth-rbac-spring-boot-starter` 模块测试，验证全部测试通过且既有 `/rbac/user/*` 端点测试无回归。
- [x] 3.2 本地执行框架安装（`mvn install` 或项目既定发布流程）使新 `0.2.1` 版本进入本地仓库，验证 `kewen-own-usage` 后端重新构建可解析新接口。
