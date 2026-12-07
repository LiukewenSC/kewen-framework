# 集成推演记录（任务 4.1）

- 日期：2026-12-01
- 输入：默认 RBAC + 框架登录 + MySQL + 不选附加项；接入方 parent 自备（非 `spring-boot-starter-parent`）

## 采纳路径（模拟采访结果）

- 权限形态：默认 RBAC
- 登录方式：框架账密（不接单点登录）
- 数据源：MySQL
- 附加能力：无

## 构件组合（由 mapping.md 推导）

- `com.cu.framework.boot:basic-spring-boot-starter`
- `com.cu.framework.auth:auth-rbac-security-spring-boot-starter`
  - 传递 `auth-rbac-spring-boot-starter` 与 `login-security-spring-boot-starter`
- 版本：使用时从 `dependencies/pom.xml` 现读；本推演不写具体值

## 必填清单核对（由 required.md 推导）

### ① 依赖形状

- 出现：先在本仓库执行 `mvn clean install`
- 出现：import `com.cu.framework:cu-dependencies`
- 出现：Shibboleth 仓库声明（经 rbac-security 传递登录 starter，依赖树含 OpenSAML，账密登录同样需要）— 核对通过
- 出现：`settings.xml` 的 `mirrorOf` 覆盖提示
- 出现：`-parameters`（接入方 parent 非 boot parent）— 核对通过

### ② 配置

- 出现：数据源三项（默认权限实现的硬前提）
- 出现：`spring.session.jdbc.initialize-schema: never` — 核对通过
- 出现：`cu.security.current-user-url` 默认值说明
- 未出现：七牛配置（未选文件存储）— 核对通过
- 未出现：方糖 key（未开启通知）— 核对通过

### ③ 代码 Bean

- 无自定义 Bean 即可启动（登录态由 starter 接管）
- 不生成 Bean 骨架

### ④ 数据

- 出现：`relation/auth-rbac/auth-rbac.sql`
- 出现：`relation/login-security/spring-session-mysql.sql` 与 `initialize-schema: never`
- 出现：用户数据准备与密码编码前缀提示

## 生成物核对（由 generate.md 推导）

- `pom.xml`：parent 自备 + import BOM + Shibboleth 仓库 + 两个入口构件
- 应用启动类
- `application.yml`：数据源、会话、`cu.security.current-user-url`；未知值 `# TODO(cu-create)`
- `static/login.html`：走框架登录，作为生成物给出 — 核对通过
- SQL 执行顺序说明
- 未生成多模块结构；未搬运演示控制器与演示数据

## 结论

四项核对（Shibboleth 仓库、`-parameters`、会话 SQL 与 `initialize-schema: never`、`login.html`）全部通过；七牛与方糖未出现在清单与生成物中。`SKILL.md`、`mapping.md`、`required.md`、`generate.md` 四份文档在本次推演中无相互矛盾。
