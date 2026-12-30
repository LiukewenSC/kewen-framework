# Kewen Framework

[English](README.en.md) | 简体中文

> 基于 Spring Boot 的企业级权限与登录安全框架：注解驱动的菜单 / 数据权限、默认 RBAC 实现、账号密码与 OAuth2 / OIDC / SAML2 单点登录，以及基础 Web、文件存储与多租户能力。

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-21+-green.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)]()
[![Maven](https://img.shields.io/badge/Maven-3.6+-red.svg)]()

## Overview (English)

Kewen Framework is a Java 21+ / Spring Boot 4.1 multi-module framework for authorization and login in enterprise applications. It is built around four composable capabilities:

- **Menu permission** — `@AuthMenu` / `@AuthMenuDoc` register menu entries at startup and match request paths.
- **Row-level data scope** — `@AuthDataRange` sits on MyBatis mapper methods and injects permission conditions at statement level; declarations are validated at startup.
- **Data operation** — `@AuthDataOperation` collects the IDs a request intends to modify and checks them one by one.
- **Login** — JSON username/password login, plus OAuth2 / OIDC / SAML2 single sign-on built on Spring Security.

A default user–department–role–menu RBAC implementation is included, along with Spring Boot starters for basic web utilities, file storage, multi-tenancy and an experimental magic-api integration. Every starter ships with a runnable sample application. You can adopt the whole stack, or use only the annotations and SPI seams and bring your own permission model.

Licensed under the MIT License.

## 这是什么

Kewen Framework 是一个 Java + Spring Boot 多模块框架，专注解决企业应用里的权限与登录问题。它把“菜单能不能进、列表能看哪些行、这条数据能不能改、权限怎么配”拆成四个可组合的能力，并提供一套默认的用户-部门-角色-菜单实现。你可以整套引入，也可以只用注解与接缝层，自建权限模型。

## 能力与状态

| 能力 | 说明 | 状态 |
| --- | --- | --- |
| 菜单权限 | `@AuthMenu` / `@AuthMenuDoc`；启动时注册菜单行，请求路径精确匹配 | 可用 |
| 数据范围 | `@AuthDataRange` 声明在 Mapper 查询方法上，按语句注入权限条件；启动期校验声明 | 可用 |
| 数据操作 | `@AuthDataOperation` 收集 `DataIdCarrier` 交出的 ID，逐个判定，全部命中才放行 | 可用 |
| 权限编辑 | `AuthDataAdaptor` 命令式编辑 / 读取 / 删除某条数据的权限 | 可用；旧 `@AuthDataAuthEdit` 已移除 |
| 默认 RBAC | 用户-部门-角色-菜单，`RELATIONDEPT` 只覆盖严格子孙部门 | 可用 |
| 数据字典 | 独立 `dict` 模块：定义驱动的对象扩展值，开放类型、存储/脱敏 SPI、可选加密；RBAC 集成保留 `/rbac/dict` 与 `dicts` 联动 | 可用 |
| 账号密码登录 | JSON 登录、会话并发控制、统一 `SecurityUser` | 可用；`remember-me` 当前未接线 |
| OAuth2 / OIDC | 授权码模式，OIDC 支持 discovery / JWKS / ID Token 校验 | 可用；OIDC 登出未接线 |
| SAML2 | SP 发起、metadata 解析、SP Metadata 端点、SLO | 可用；只文档化 SP 发起 |
| 基础 Web | 统一 `Result`、异常处理、traceId、请求日志、MyBatis-Plus 分页、方糖通知 | 可用 |
| 文件存储 | 七牛云上传 / 下载 / 回调 / 文件记录 | 可用；当前固定七牛，`cu.storage.type` 未接线 |
| 多租户 | `tenantId` 请求头上下文与 Feign 透传 | 可用；不做 SQL 级隔离 |
| 代码生成 | MyBatis-Plus 样板代码生成 | 可用；配置硬编码在 `Properties` |

## 技术栈

| 类别 | 技术 | 版本 |
| --- | --- | --- |
| 语言 / 构建 | Java / Maven | 21+ / 3.6+ |
| 核心框架 | Spring Boot / Spring Security | 4.1.2 / 7.1.x |
| 持久层 | MyBatis-Plus / MySQL | 3.5.18 / 8.0+ |
| SQL 解析 | JSQLParser | 4.9（由 MyBatis-Plus 管理） |
| JSON | FastJSON2 / Jackson | 2.0.66 / 3.x |
| 工具 | Hutool / Guava | 随项目 BOM |
| 会话 | spring-session-jdbc | 随 Spring Boot BOM |
| 单点登录 | spring-security-oauth2-client / spring-security-saml2-service-provider | 随 Spring Security BOM |

## 模块地图

| 模块 | 一句话 | 入口 |
| --- | --- | --- |
| `basic` | 统一响应、异常、trace、请求日志与工具类 | [basic/README.md](basic/README.md) |
| `basic-support` | 请求日志落库、方糖通知、MyBatis-Plus 分页工具 | [basic-support/README.md](basic-support/README.md) |
| `dict/dict-core` | 独立数据字典内核：定义/值服务、开放类型、策略 SPI、脱敏与加密 | [README](dict/dict-core/README.md) |
| `dict/dict-spring-boot-starter` | 数据字典自动装配（不注册管理 Controller） | [README](dict/dict-spring-boot-starter/README.md) |
| `boot/basic-spring-boot-starter` | 基础 Web 能力的自动装配 | [README](boot/basic-spring-boot-starter/README.md) |
| `boot/login-security-spring-boot-starter` | 账号密码、OAuth2 / OIDC / SAML2 登录 | [README](boot/login-security-spring-boot-starter/README.md) |
| `boot/storage-spring-boot-starter` | 七牛文件存储 | [README](boot/storage-spring-boot-starter/README.md) |
| `boot/tenant-spring-boot-starter` | 多租户上下文与 Feign 透传 | [README](boot/tenant-spring-boot-starter/README.md) |
| `auth/auth-core` | 注解、权限模型接口、数据范围注入、菜单拦截器 | [README](auth/auth-core/README.md) |
| `auth/auth-rbac` | 用户-部门-角色-菜单的默认 RBAC 实现 | [README](auth/auth-rbac/README.md) |
| `auth/auth-core-spring-boot-starter` | core 自动装配 | [README](auth/auth-core-spring-boot-starter/README.md) |
| `auth/auth-rbac-spring-boot-starter` | RBAC 自动装配 | [README](auth/auth-rbac-spring-boot-starter/README.md) |
| `auth/auth-rbac-security-spring-boot-starter` | RBAC 接入 Spring Security 登录态 | [README](auth/auth-rbac-security-spring-boot-starter/README.md) |
| `sample/auth-core-boot-sample` | core 接缝层的独立验证台 | [README](sample/auth-core-boot-sample/README.md) |
| `sample/auth-rbac-boot-sample` | RBAC + 会议室权限案例 | [README](sample/auth-rbac-boot-sample/README.md) |
| `sample/auth-rbac-security-boot-sample` | 登录态 + RBAC 融合验证台 | [README](sample/auth-rbac-security-boot-sample/README.md) |
| `sample/login-boot-sample` | 账密登录与三协议入口示例 | [README](sample/login-boot-sample/README.md) |
| `sample/basic-boot-sample` | 基础 Web 能力示例 | [README](sample/basic-boot-sample/README.md) |
| `sample/storage-boot-sample` | 七牛存储接入示例 | [README](sample/storage-boot-sample/README.md) |
| `sample/tenant-boot-sample` | 多租户上下文示例 | [README](sample/tenant-boot-sample/README.md) |
| `sample/dict-boot-sample` | 不依赖 auth 的独立数据字典示例 | [README](sample/dict-boot-sample/README.md) |
| `other/code-generator` | MyBatis-Plus 代码生成器 | [README](other/code-generator/README.md) |

```text
kewen-framework/
+-- basic/                 基础库
+-- basic-support/         持久化与通知扩展
+-- dict/                  独立数据字典内核与 starter
+-- boot/                  4 个 Spring Boot Starter
+-- auth/                  core、rbac 与 3 个 starter
+-- sample/                8 个可运行示例
+-- other/code-generator/  代码生成器
+-- relation/              框架 DDL（示例 DDL 仍在 sample/*/sql/）
+-- docs/                  全量配置参考与决策记录
+-- scripts/               SQL / 配置文档校验脚本
+-- openspec/              运行时规格与变更记录（维护者）
```

## 5 分钟跑起来

### 路径一：MySQL 示例与快速启动

前置：本机 MySQL 8 运行在 `127.0.0.1:3306`，可用 `root/root` 连接（不同环境修改 `sample/config.properties` 或传入命令行参数）。每个示例使用独立数据库，初始化与启停统一由脚本完成：

```bash
git clone https://gitee.com/LiuKewenSc/kewen-framework.git
cd kewen-framework
mvn -q -DskipTests package

# 初始化独立 MySQL 示例库并启动 RBAC / 会议室示例（端口 8081）
bash scripts/sample-run.sh --sample auth-rbac
# Windows: scripts\sample-run.cmd --sample auth-rbac
```

另开一个终端：

```bash
curl -H "X-Demo-User: admin" "http://localhost:8081/meetingRoom/page?page=1&size=10"
```

- 数据库默认库名 `kf_sample_auth_rbac`；`scripts/sample-run.sh` 每次先调用 `db-init.sh` 幂等初始化，不清库、不重复种子；`--reset --yes` 才删库重建；`scripts/sample-stop.sh --sample auth-rbac` 停止。
- 身份由 `X-Demo-User` 声明，不带时回落到 `admin`；换 `admin2` / `subordinate` / `outsider` 可以观察部门继承的差异。
- 启动脚本支持全部 8 个示例：`auth-core`(8082)、`auth-rbac`(8081)、`auth-rbac-security`(8083)、`dict`(8084)、`basic`/`login`/`storage`/`tenant`(8080)。前 7 个会初始化各自的独立 MySQL 库与所需 SQL（`auth-rbac` 系示例需要 `relation/dict/dict.sql` 与 `relation/auth-rbac/auth-rbac.sql`）；`tenant` 只创建空库、不建表，同样由脚本启动。
- 全部示例只使用 MySQL 8；应用启动期不执行任何建表或种子 SQL。详细命令与 `config.properties` 见 [scripts/README.md](scripts/README.md)。

登录示例：

```bash
bash scripts/sample-run.sh --sample login
```

打开 <http://localhost:8080/login.html>，账密账号 `admin/admin123`、`demo/demo123`。需要本地 IDP（9010）或 identity-hub（9001）的 OIDC / SAML 客户端默认已注释关闭，没有外部身份源也能启动。多数示例都用 8080，不要同时启动多个。

### 路径二：接入自己的 MySQL 项目

完整 RBAC + Spring Security 登录态的组合。版本由 `cu-dependencies` 这张 BOM 供给，`<parent>` 留给项目自己（不再需要继承框架的 `cu-parent`）：

```xml
<!-- 1) parent 用项目自己的；Spring Boot 项目的常规选择 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.2</version>
    <relativePath/>
</parent>

<!-- 2) import 框架版本表，之后引用框架模块与受管三方库都不用写版本 -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.cu.framework</groupId>
            <artifactId>cu-dependencies</artifactId>
            <version>0.3.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<!-- 3) login-security starter 传递 OpenSAML，它只发布在 Shibboleth 仓库；
       import 只带版本表，不带仓库声明，这段必须自己写 -->
<repositories>
    <repository>
        <id>shibboleth</id>
        <url>https://build.shibboleth.net/maven/releases</url>
        <releases>
            <enabled>true</enabled>
        </releases>
        <snapshots>
            <enabled>false</enabled>
        </snapshots>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.cu.framework.boot</groupId>
        <artifactId>basic-spring-boot-starter</artifactId>
    </dependency>
    <dependency>
        <groupId>com.cu.framework.auth</groupId>
        <artifactId>auth-rbac-security-spring-boot-starter</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
</dependencies>
```

用之前先在本仓库执行 `mvn clean install -DskipTests`：框架构件与 `cu-dependencies` 都只装进你的本地仓库，没有私服。三条使用方必读：

- **要改某个版本，把自定义条目排在 `cu-dependencies` 的 import 之前。** 同一个 `<dependencyManagement>` 里先声明者胜，排在 import 后面不生效。
- **parent 不是 `spring-boot-starter-parent` 时，自己开启 `-parameters` 编译参数**（`maven-compiler-plugin` 的 `<parameters>true</parameters>`）。不写名称的 `@RequestParam` 等注解在运行期才报参数名解析失败，编译期没有任何提示。
- **`cu-parent` 是框架自身构建用的聚合与约定父 POM，外部项目不需要继承它**；缺它不影响接入，版本表已由 BOM 提供。

1. 先执行 [relation/dict/dict.sql](relation/dict/dict.sql) 建通用数据字典表，再执行 [relation/auth-rbac/auth-rbac.sql](relation/auth-rbac/auth-rbac.sql) 建权限表。
2. 使用 MySQL 持久化会话时，执行 [relation/login-security/spring-session-mysql.sql](relation/login-security/spring-session-mysql.sql)，并设置 `spring.session.jdbc.initialize-schema: never`。
3. 配数据源与 `cu.security.current-user-url`（默认 `/currentUser`），准备 `sys_user` / `sys_user_credential` 等用户数据。
4. 启动后 `POST /login`（JSON）登录，`GET /currentUser` 取当前用户。

更细的依赖组合、必需 Bean 与验证方式见 [auth/README.md](auth/README.md) 的“5 分钟接入”。

## 文档导航

| 我想… | 读… |
| --- | --- |
| 先跑一个示例 | [auth-rbac 示例](sample/auth-rbac-boot-sample/README.md) / [login 示例](sample/login-boot-sample/README.md) |
| 看权限注解怎么用 | [权限注解与权限编辑](auth/docs/annotations.md) |
| 看 RBAC 表、权限串、部门继承与扩展 | [RBAC 模型与扩展](auth/docs/rbac-and-extension.md) |
| 接登录 / 单点登录 | [login starter](boot/login-security-spring-boot-starter/README.md) 与 [SSO 总览](boot/login-security-spring-boot-starter/docs/sso-overview.md) |
| 对 OAuth2 / OIDC / SAML2 细节 | [OAuth2](boot/login-security-spring-boot-starter/docs/oauth2.md) / [OIDC](boot/login-security-spring-boot-starter/docs/oidc.md) / [SAML2](boot/login-security-spring-boot-starter/docs/saml2.md) |
| 查全量配置键 | [docs/application.yml](docs/application.yml) 与各 starter README |
| 找 SQL 脚本 | [relation/README.md](relation/README.md) |
| 看代码生成器 | [other/code-generator](other/code-generator/README.md) |
| 让 AI 帮我把框架接入项目 | [skills/cu-create/SKILL.md](skills/cu-create/SKILL.md) |
| 跑维护脚本 | [scripts/README.md](scripts/README.md) |
| 看历史决策与废弃原因 | [docs/decisions](docs/decisions/已废弃实现与决策记录.md) |
| 看运行时规格（维护者） | [openspec/specs](openspec/specs) |

## 参与贡献

1. Fork 本仓库，创建特性分支。
2. 修改后至少跑一遍（构建需 JDK 21，与根 POM 的 `maven.compiler.release=21` 一致）：
   ```bash
   mvn clean install -DskipTests
   bash scripts/check-sql-mysql.sh    # 需要本机 MySQL 8（默认 127.0.0.1:3306 root/root）
   bash scripts/check-config-docs.sh   # 先 mvn -q -DskipTests compile
   bash scripts/check-pom-version-sync.sh
   ```
   命令行 Maven 不是 JDK 21 时加前缀：`JAVA_HOME=/path/to/jdk-21 mvn clean install -DskipTests`。
3. 提交信息沿用 `feat(scope): ...`、`fix(scope): ...`、`docs(scope): ...` 风格。
4. 提交 Pull Request，说明改动目的、影响面与验证方式。

Issue / PR 模板在 `.gitee/` 下。安全问题不要公开提交 Issue，先私下联系维护者。

## 许可证

本项目采用 MIT 许可证，见 [LICENSE](LICENSE)。

## 相关资源

- Gitee 仓库：<https://gitee.com/LiuKewenSc/kewen-framework>
- 前端模板：<https://gitee.com/LiuKewenSc/kewen-web-admin>
- 作者：kewen
