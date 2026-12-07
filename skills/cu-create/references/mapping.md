# 需求到构件的映射

本文件只写语义映射。构件坐标、传递依赖与版本每次从各模块 `pom.xml` 与 `dependencies/pom.xml` 现读；本文件不写版本号，也不替代 pom。

## 入口构件

| 需求 | 入口构件 | 传递带来 | 接入者自付 |
| --- | --- | --- | --- |
| 基础 Web 基建（统一响应、异常、trace、请求日志、MyBatis-Plus 分页） | `com.cu.framework.boot:basic-spring-boot-starter` | `basic`、`basic-support`、Spring Web、MyBatis-Plus、参数校验、MySQL 驱动（以 pom 为准） | 无 |
| 注解权限，已自建用户/角色模型 | `com.cu.framework.auth:auth-core-spring-boot-starter` | `auth-core`、Spring JDBC、Spring Web | `AuthCurrentUserContextHolder` 与 `AuthMenuHandler`（缺失启动失败）；`MenuApiService`、`AuthDataHandler` 按需 |
| 默认 RBAC，沿用已有登录态 | `com.cu.framework.auth:auth-rbac-spring-boot-starter` | `auth-core-spring-boot-starter`、`auth-rbac`、MyBatis-Plus | `AuthCurrentUserContextHolder` 与 `PasswordEncoder` |
| 默认 RBAC + 框架登录 | `com.cu.framework.auth:auth-rbac-security-spring-boot-starter` | `auth-rbac-spring-boot-starter`、`login-security-spring-boot-starter` | 无自定义 Bean 即可启动；需准备用户数据与密码编码 |
| 只要登录，不要权限 | `com.cu.framework.boot:login-security-spring-boot-starter` | Spring Security、Spring Session JDBC、SAML2 与 OAuth2 依赖、Spring Web | 登录页（starter 不自带，sample 中有） |
| 七牛文件存储 | `com.cu.framework.boot:storage-spring-boot-starter` | `basic`、MyBatis-Plus、七牛 SDK | 存储配置四项（见 required.md） |

## 附加能力

| 需求 | 构件或配置 |
| --- | --- |
| 多租户上下文与 Feign 透传 | `com.cu.framework.boot:tenant-spring-boot-starter`（默认关闭，开启时才生效） |
| 请求日志落库 / 方糖通知 | 已含于 `basic-spring-boot-starter`，只改配置，不新增构件 |

## 组合规则

- 选定入口构件后，不要再重复声明它传递的构件。
- 权限系列与 `basic-spring-boot-starter` 同用：Web 契约、异常处理与 MyBatis-Plus 由它提供。
- `auth-rbac-security-spring-boot-starter` 传递登录 starter：即使只用账密登录，依赖树也含 OpenSAML，必须声明 Shibboleth 仓库（见 required.md 的依赖形状）。
- 存储与多租户可以叠加在任意权限组合上。
- 版本表的唯一来源是 `dependencies/pom.xml`；坐标与传递关系以各模块 `pom.xml` 为准。映射与本文件不一致时，先读 pom，再按 pom 修正组合。
