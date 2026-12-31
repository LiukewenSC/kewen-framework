# auth-rbac

`auth-rbac` 是权限框架的默认 RBAC 实现：用户、部门、角色、菜单 API、菜单路由与权限数据的持久层、组合服务和管理端点都在这里。它是库模块，不负责自动装配；实际接入用 [auth-rbac-spring-boot-starter](../auth-rbac-spring-boot-starter/README.md)。

## 包结构

| 包 | 职责 |
| --- | --- |
| `composite` | 用户权限与菜单权限的组合服务接口：`SysUserComposite`、`SysAuthMenuComposite`、`AuthMenuStore` |
| `composite.impl` | 默认实现：`SysUserCompositeImpl`、`DefaultSysAuthMenuComposite`、`MemoryExpiredAuthMenuStore` |
| `composite.mapper` | 用户-角色-部门联合查询 `SysUserUnionCompositeMapper` |
| `composite.model` | 权限实体与权限体：`User`、`Role`、`Dept`、`ParentDept`、`DeptRole`、`SimpleAuthObject`、`UserAuthInfo` |
| `mp` | MyBatis-Plus 的实体、Mapper、Service：`sys_user*`、`sys_role`、`sys_dept`、`sys_auth_data`、`sys_auth_menu`、`sys_menu_api`、`sys_menu_route`（字典表在独立 `dict` 模块） |
| `controller` | RBAC 管理端点：用户、角色、部门、数据字典定义适配、菜单 API、菜单路由、当前用户路由与改密 |
| `extension` | `RbacCurrentUserService`、`RbacMenuApiService`、`RbacOrganizationService` 等接缝实现 |
| `dict` | RBAC 字典集成：`DictTypeConstant`（`USER`/`DEPT`/`ROLE`）与 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy`；通用定义/值与策略服务由 [dict-core](../../dict/dict-core/README.md) 提供 |
| `model` | 请求/响应模型、菜单类型常量、`UserAuthObject` |
| `RbacAnnotationAuthHandler` | 菜单权限的默认处理器，只实现 `AuthMenuHandler` |

## 默认 Bean

| Bean | 实现 | 说明 |
| --- | --- | --- |
| `SysUserComposite` | `SysUserCompositeImpl` | 按用户名装载用户、凭证与权限体；`listAncestorDepts` 展开严格上级链 |
| `SysAuthMenuComposite` | `DefaultSysAuthMenuComposite` | 菜单鉴权、菜单树、路由树、菜单权限编辑 |
| `AuthMenuStore` | `MemoryExpiredAuthMenuStore` | `cu.auth.cache-auth=true` 时的内存缓存，10 分钟过期 |
| `AuthMenuHandler` | `RbacAnnotationAuthHandler` | 菜单鉴权；使用方声明同类型 Bean 时让位 |
| `AuthDataAdaptor` | `auth-core` 的 `AuthDataAdaptor` | 由 `auth-rbac-spring-boot-starter` 用 `AuthDataHandler` 组装 |
| `RbacCurrentUserService` | `auth-rbac` 自带 | 当前用户、改密等扩展服务 |
| `RbacMenuApiService` | `auth-rbac` 自带 | 菜单 API 的持久化实现 |
| `RbacOrganizationService` | `auth-rbac` 自带 | 用户-部门、角色-用户关联维护，列表关联摘要，部门层级与删除守卫，业务字典值联动 |
| `DictDefineService`、`DictValueService` | `dict-core` 提供 | 通用字典定义/值服务，由 `dict-spring-boot-starter` 自动装配；RBAC 控制器与组织服务调用它们 |
| `DictTypeStrategy` | `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy` | RBAC 注册的字典类型展示策略：USER 仅 TEXT/NUMBER 可展示加密，DEPT/ROLE 拒绝展示加密；宿主自定义 Bean 可扩展 |

`auth-rbac` 不提供 `AuthCurrentUserContextHolder`，也不提供 `PasswordEncoder`。只用本模块时这两个 Bean 需要使用方自己声明；接 Spring Security 登录态时由 [auth-rbac-security-spring-boot-starter](../auth-rbac-security-spring-boot-starter/README.md) 提供默认实现。

## 管理端点

| 路径 | 用途 |
| --- | --- |
| `/rbac/user/list`、`/rbac/user/page` | 用户列表与分页（保持原始轻量响应字段，由独立接口响应模型输出，不查询关联摘要） |
| `/rbac/user/detail/list`、`/rbac/user/detail/page` | 用户详情列表与分页（附带所属部门、角色摘要与 `dicts` 扩展字典值） |
| `/rbac/user/add`、`update`、`delete` | 新增（必须携带主要部门与可选兼任部门，可带 `dicts`）、修改基础资料与 `dicts`、删除（清理关联与字典值） |
| `/rbac/user/dept/list` | 查询用户所属部门（主要部门排在首位） |
| `/rbac/user/dept/save` | 全量保存用户部门归属：一个主要部门 + 可选兼任部门 |
| `/rbac/user/resetPassword` | 管理员重置用户密码：可指定 6–64 位密码，留空由后台生成 12 位随机密码并仅本次回传明文 |
| `/rbac/role/list`、`/rbac/role/page` | 角色列表与分页（保持原始轻量响应字段，由独立接口响应模型输出，不查询关联用户数） |
| `/rbac/role/detail/list`、`/rbac/role/detail/page` | 角色详情列表与分页（附带关联用户数与 `dicts` 扩展字典值） |
| `/rbac/role/add`、`update`、`delete` | 新增、修改（可带 `dicts`）、删除（清理用户关联与字典值） |
| `/rbac/role/user/list` | 查询角色关联用户（含部门摘要） |
| `/rbac/role/user/save` | 全量保存角色关联用户 |
| `/rbac/dept/list`、`/rbac/dept/page` | 部门列表与分页（保持原始轻量响应字段，由独立接口响应模型输出，不查询直属成员数） |
| `/rbac/dept/detail/list`、`/rbac/dept/detail/page` | 部门详情列表与分页（附带直属成员数与 `dicts` 扩展字典值） |
| `/rbac/dept/add`、`update`、`delete` | 新增、修改（上级校验、禁止成环、仅允许一个根部门，可带 `dicts`）、删除（有子部门或成员时拒绝；成功时清理字典值） |
| `/rbac/dept/user/list` | 查询部门直属成员（含部门摘要） |
| `/rbac/dict/list`、`/rbac/dict/page` | 数据字典定义列表与分页（可按 `type` 过滤，不返回字典值） |
| `/rbac/dict/add`、`update`、`delete` | 新增、修改（可改 `name`/`remark`/大小限制/`options`/`displayEncrypted`/`maskConfig`/`defaultValue`，`type`/`code`/`storageEncrypted` 不可改）、删除（清理该定义的全部值）；`type` 为任意非空业务类型码（`USER`/`DEPT`/`ROLE` 预置展示策略），值类型为 `TEXT`/`NUMBER`/`LIST`/`BOOLEAN`；`displayEncrypted` 仅 `USER` 的 `TEXT`/`NUMBER` 支持 |
| `/menu/api/tree` | API 菜单树（含权限） |
| `/menu/api/update` | 更新菜单名称、备注、权限类型、父节点与权限；请求路径不可改 |
| `/menu/route/tree` | 前端路由树 |
| `/currentUser/routeMenus` | 当前用户可见的路由树 |
| `/currentUser/updatePassword` | 修改当前用户密码 |

`GET /currentUser` 由 `auth-rbac-security-spring-boot-starter` 的 `RbacCurrentUserEndpoint` 提供，不在本模块。

管理端点的请求体与响应体均使用 `model.req` / `model.resp` 下的独立接口模型，不直接接收或返回 MyBatis-Plus 实体，也不通过继承实体透传持久化字段；列表/分页接口的既有响应字段保持不变。

## 数据表

RBAC 表依赖 [relation/auth-rbac/auth-rbac.sql](../../relation/auth-rbac/auth-rbac.sql) 的 10 张表及视图；数据字典表依赖独立模块的 [relation/dict/dict.sql](../../relation/dict/dict.sql) 的 2 张表。接入时先执行 `relation/dict/dict.sql`，再执行 `relation/auth-rbac/auth-rbac.sql`；表关系、权限串编码与部门继承语义见 [auth/docs/rbac-and-extension.md](../docs/rbac-and-extension.md)。

用户-部门与角色-用户关联通过 `RbacOrganizationService` 维护：如果用户有部门归属，则必须至少关联一个部门，且有且只有一个主要部门（`is_primary=1`）；两类关联保存均为事务内去重全量替换。删除用户或角色会清理对应关联行；删除部门前校验子部门与直属成员，修改部门上级时禁止自引用与成环。

重置密码同样由 `RbacOrganizationService` 处理：`POST /rbac/user/resetPassword` 请求体为 `{ userId, password? }`，`password` 为空或空白时由后台生成 12 位无易混字符随机密码；指定密码要求 6–64 位。密码经 `PasswordEncoder` 编码后按 `userId` upsert `sys_user_credential`（无凭证则新建并 `enabled=1`，已有凭证仅更新密码，不修改 `enabled` 与锁定截止时间）。响应 `data.generated` 标识是否后台生成，`data.password` 仅在后台生成时回传一次性明文，指定密码时不回传明文或哈希。该端点启动后自动登记为 `/rbac/user` 的子节点并继承父菜单权限；重置密码不强制失效目标用户已有会话，旧 token 在自然过期前仍可使用。

数据字典用于保存用户、部门、角色的额外扩展信息：定义存 `sys_dict_define`（`(type, code)` 唯一，值类型为 `TEXT`/`NUMBER`/`LIST`/`BOOLEAN`），值存 `sys_dict_value`（`(dict_id, target_id)` 唯一，一个对象在一个定义下至多一个字符串值）。定义与接口的值始终以字符串表达，长度限制按保存前明文计算。字典值不提供独立 Controller，随各业务接口进出：

- 定义类型与配置：`TEXT` 必填正整数 `maxLength`（明文字符数）；`NUMBER` 必填十进制 `maxValue`，允许负数和小数并规范化（去除多余前导零/末尾小数零，如 `0010.50 -> 10.5`）；`LIST` 必填有序 `options`（`[{value,label}]`，`value` 唯一），保存选项 `value`、展示 `label`；`BOOLEAN` 仅接受 `true`/`false`。`LIST`/`BOOLEAN` 无大小限制。`defaultValue` 可为空，非空时必须符合当前类型、大小限制和选项。
- 编辑规则：`type`、`code` 与 `storageEncrypted` 建档后不可修改；`name`、`remark`、大小限制、`options`、`displayEncrypted`、`maskConfig` 与 `defaultValue` 可修改，更新只影响后续保存或读取、不回查已存值，但默认值必须始终满足更新后的约束。展示加密配置切换不要求改写已存值。
- 新增与修改用户/部门/角色请求可携带可选 `dicts`（key 为字典 `code`，value 为字符串值）。新增时与主对象同事务写入；修改时 `dicts` 缺失或为 `null` 保持原值不变，传入映射则按该类型全量替换（未出现的已存 `code` 删除，值为 `null` 或空白视为清除）；值会按定义类型、大小限制和选项校验并规范化，未知 `code`、类型不匹配或值非法抛业务异常并回滚。规范化后等于当前默认值的值按未覆盖处理，不写入显式值记录。用户修改路径对展示加密定义启用脱敏回写保护：提交值等于当前生效值脱敏形态时视为未修改，保留原值且不被删除差集清理；新增路径不启用该保护。
- 详情响应（`UserResp` / `DeptResp` / `RoleResp`）携带 `dicts` 映射，返回有效值：存在已保存值时优先返回已保存值，否则返回非空默认值；既无已保存值也无非空默认值的定义不出现。修改默认值不会回写值表，只影响未覆盖对象。轻量列表/分页响应不含 `dicts`。`UserResp` 被部门成员列表与角色用户列表复用，这两个接口同样返回 `dicts`。
- 删除用户/部门/角色时在同一事务内清除其对应类型的字典值；删除字典定义时先清除该定义的全部值再删定义。
- 值读写删经 `DictValueStrategy` 按 `type` 分发：默认实现读写 `sys_dict_value`，自定义策略 Bean 优先接管某类型，业务接口无需改动即可切换到独立值表（详见 [RBAC 模型与扩展](../docs/rbac-and-extension.md#数据字典值存储策略)）。
- 存储加密（`storageEncrypted=true`）的字典值与默认值经独立 `TextCipher` 落库加密、读取解密；默认实现为 `basic` 模块的 `AesGcmCipher`（AES-256-GCM），由 `basic-spring-boot-starter` 注册 Bean，密钥配置项为 `cu.crypto.text-cipher-key`（Base64 编码的 32 字节）。存储加密只保护落库数据，响应是否脱敏由展示加密独立控制；密钥缺失或解密失败直接报错，不回退明文。
- 展示加密（`displayEncrypted=true`）仅 `USER` 类型且值类型为 `TEXT`/`NUMBER` 的定义可开启，开启时必填 `maskConfig`（`{type,prefix?,suffix?}`）。内置规则 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM(prefix,suffix)` 与 `PASSWORD`，宿主可通过 `DictMaskStrategy` Bean 扩展规则类型；未注册规则类型在定义新增/修改时被拒绝。通用用户详情响应返回生效值（已存值或默认值）的脱敏形态，定义管理查询仍返回可读默认值。`/currentUser/dicts` 为本人的明文通道，不脱敏。

## 替换点

- 接自己的用户中心：实现 `SysUserComposite` 并声明为 Bean。
- 换菜单实现或缓存：实现 `SysAuthMenuComposite` 或 `AuthMenuStore`。
- 换菜单鉴权：实现 `AuthMenuHandler`；`RbacAnnotationAuthHandler` 会在使用方已提供时让位。
- 换数据权限存储：实现 `AuthDataHandler`；默认 `JdbcAuthDataHandler` 会在使用方已提供时让位。
- 换某类型字典值存储：在 [dict 模块](../../dict/dict-core/README.md) 实现 `com.cu.framework.dict.strategy.value.DictValueStrategy` 并声明为 Bean，按 `supports(type)` 接管，默认实现让位。
- 换数据字典加密实现：实现 `TextCipher` 并声明为 Bean，替换默认 `AesGcmCipher`。
- 扩展脱敏规则类型：在 [dict 模块](../../dict/dict-core/README.md) 实现 `DictMaskStrategy` 并声明为 Bean，按 `type()` 提供新的规则码，`normalize`/`mask` 自行校验配置与转换结果。
- 扩展字典类型策略：实现 `com.cu.framework.dict.strategy.type.DictTypeStrategy` 并声明为 Bean，按 `type()` 对应字典类型封装类型专属规则（展示加密支持范围、配置校验、读取脱敏与回写保护）；宿主自定义字典类型未注册策略时使用兜底策略，不允许开启展示加密。
- 自定义权限维度（岗位等）：见 [auth/docs/rbac-and-extension.md](../docs/rbac-and-extension.md#新增一个权限维度以岗位为例)。

## 相关文档

- [auth 总览](../README.md)
- [dict-core 通用数据字典](../../dict/dict-core/README.md)
- [dict-spring-boot-starter](../../dict/dict-spring-boot-starter/README.md)
- [RBAC 模型与扩展](../docs/rbac-and-extension.md)
- [权限注解与权限编辑](../docs/annotations.md)
- [auth-rbac-spring-boot-starter](../auth-rbac-spring-boot-starter/README.md)
- [auth-rbac-security-spring-boot-starter](../auth-rbac-security-spring-boot-starter/README.md)
- [auth-rbac 会议室示例](../../sample/auth-rbac-boot-sample/README.md)
