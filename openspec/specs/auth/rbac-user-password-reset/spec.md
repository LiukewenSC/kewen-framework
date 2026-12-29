# auth/rbac-user-password-reset Specification

## Purpose

定义 RBAC 默认实现对管理员重置用户密码的能力边界：端点路径与请求响应契约、明文密码规则与后台生成语义、用户凭证的 upsert 写入以及菜单权限继承。它让使用方在不直接操作凭证表的前提下安全地为任意用户设置或生成登录密码。

## Requirements

### Requirement: RBAC 管理端点提供管理员重置用户密码接口

`auth-rbac` SHALL 提供 `POST /rbac/user/resetPassword`，请求体携带必填 `userId` 与可选 `password`。`password` 缺失、`null` 或空白时 MUST 由服务端生成新密码；响应 MUST 返回 `generated` 布尔值与仅后台生成时非空的 `password` 明文，指定密码时 MUST NOT 回传明文，响应 MUST NOT 包含密码哈希。接口 MUST 使用固定路径，MUST NOT 使用路径变量传递用户标识。

#### Scenario: 指定密码重置

- **WHEN** 调用方提交存在的 `userId` 与非空 `password`
- **THEN** 响应成功
- **AND** `generated` 为 `false` 且 `password` 为空或不存在
- **AND** 响应中不含密码哈希

#### Scenario: 未指定密码时后台生成

- **WHEN** 调用方提交存在的 `userId` 且不提供 `password` 或提供空白字符串
- **THEN** 响应成功
- **AND** `generated` 为 `true`
- **AND** `password` 为非空字符串且可直接用作登录密码

#### Scenario: 用户不存在时拒绝

- **WHEN** 调用方提交不存在的 `userId`
- **THEN** 返回业务错误
- **AND** 不创建或修改凭证记录

### Requirement: 重置密码按规则编码并 upsert 用户凭证

指定密码时服务端 SHALL 要求长度 6–64 个字符，不满足时 MUST 拒绝且原凭证不变。后台生成密码 MUST 使用密码学安全随机源生成 12 位且不含易混淆字符的密码。成功时 MUST 使用框架 `PasswordEncoder` 编码后按 `userId` upsert `sys_user_credential`：不存在时插入并置 `enabled=1`，存在时仅更新密码；MUST NOT 修改 `enabled` 与账号锁定截止时间，MUST NOT 改动用户基础资料、部门或角色关联。

#### Scenario: 指定密码长度非法被拒绝

- **WHEN** 调用方提交长度小于 6 或大于 64 的密码
- **THEN** 返回业务错误
- **AND** 目标用户原密码哈希保持不变

#### Scenario: 无凭证用户重置时新建凭证

- **WHEN** 目标用户在 `sys_user_credential` 中没有记录且被重置密码
- **THEN** 系统新建该用户的凭证记录
- **AND** 记录中的密码为编码后的哈希且 `enabled` 为 1

#### Scenario: 已有凭证用户重置时更新密码

- **WHEN** 目标用户已有凭证记录且被重置密码
- **THEN** 该凭证的密码哈希被替换为新编码值
- **AND** 凭证的 `enabled` 与锁定截止时间保持原值

### Requirement: 重置密码端点自动登记并继承用户管理菜单权限

该端点 MUST 通过 `@AuthMenu` 在启动登记时生成 `/rbac/user/resetPassword` 的 API 菜单记录，其父节点 MUST 为现有 `/rbac/user` 菜单且权限模式 MUST 为以父权限为准。拥有 `/rbac/user` 父权限的用户 MUST 无需重新配置即可调用，缺少该权限的用户 MUST 被拒绝且不修改凭证。

#### Scenario: 启动后自动登记为子节点

- **WHEN** 使用该端点的应用启动完成
- **THEN** API 菜单中存在路径 `/rbac/user/resetPassword`
- **AND** 其父节点为 `/rbac/user` 且权限模式以父权限为准

#### Scenario: 继承父权限调用

- **WHEN** 拥有 `/rbac/user` 授权的用户调用重置密码端点
- **THEN** 请求通过权限校验并执行重置

#### Scenario: 无父权限被拒绝

- **WHEN** 已登录但没有 `/rbac/user` 授权的用户调用重置密码端点
- **THEN** 请求返回权限拒绝
- **AND** 目标用户凭证保持不变

### Requirement: 重置密码不强制失效目标用户已有会话

重置密码成功 MUST 使新密码立即生效；本能力不要求立即失效目标用户已经建立的会话，旧会话在自然过期前仍可继续访问受保护接口。响应与端点语义 MUST NOT 承诺已强制目标用户下线。

#### Scenario: 重置后旧会话仍可继续使用

- **WHEN** 目标用户已拥有有效会话时管理员重置了其密码
- **THEN** 在会话过期前该用户用原会话令牌访问受保护接口仍被识别为已登录
- **AND** 该用户使用新密码可重新登录
