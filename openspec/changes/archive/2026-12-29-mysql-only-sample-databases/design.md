# Design

## Context

见 `proposal.md` 与 `specs/sample/demo-database-profiles/spec.md`。当前约束与出发点：

- 7 个示例均默认 `h2`，其中 `auth-core-boot-sample` 用 H2 文件库，其余用 H2 内存库；MySQL 只是占位 profile，启动期靠 `spring.sql.init` 自动执行 DDL/种子。
- 框架 DDL（`relation/auth-rbac/auth-rbac.sql`、`relation/basic-support/basic-support.sql`）为兼容 H2 不写 MySQL 专属子句，且使用 `DROP TABLE IF EXISTS`；`relation/login-security/spring-session-mysql.sql` 已使用 `CREATE TABLE IF NOT EXISTS`。
- 示例种子形态不一：`auth-rbac` 是裸 `INSERT VALUES`；`auth-core` 与 `auth-rbac-security` 用逐行 `WHERE NOT EXISTS`，仍会把人工删掉的种子重新插入。
- 仓库内存在 H2 校验器 `scripts/CheckCompat.java` + `scripts/check-sql-compat.sh`，以及若干直接构造 H2 DataSource / 使用 `@ActiveProfiles("h2")` 的测试。
- 参考工程 `identity-hub` 的固定模式：`sample/config.properties` + `scripts/lib/common.sh` + `db-init.sh` + `sample-run.sh` + `sample-stop.sh` + `.cmd` 包装；应用启动不执行 SQL；测试在固定 MySQL 上按测试类建临时库并执行中央脚本。

## Goals / Non-Goals

**Goals:**

- MySQL 8 成为唯一数据库；H2 相关依赖、配置、脚本、测试和现行文档全部移除。
- 7 个示例各自使用独立 MySQL 数据库：6 个有表/种子示例（含 `basic` 的请求日志落库），`tenant` 只建空库不建表；统一初始化与快速启动脚本覆盖全部 7 个示例。
- 种子在真实 MySQL 上可重复执行、不重复、不复活已删除行、不覆盖人工修改。
- 测试与 SQL 校验在真实 MySQL 上执行，能证明幂等语义而非依赖兼容模式。
- 行为契约全部落入 `sample/demo-database-profiles` 与 `sample/rbac-security-verification-demo` 的规格变更。

**Non-Goals:**

- 不改变任何框架业务语义、接口契约、权限判定逻辑或对象存储（七牛）行为。
- 不引入 Flyway/Liquibase 等迁移工具；沿用“开发期改表直接 `--reset` 重建”的方式。
- 不为 `tenant-boot-sample` 建表或写种子；它只需要 MySQL 空库，并纳入快速启动脚本。
- 不把 H2 保留为 test scope；不提供 H2 回退。
- 不改写 `openspec/changes/archive/**` 与历史决策/升级记录中的 H2 记述。

## Decisions

### 1. 示例、数据库与脚本职责

按独立示例划分数据库、短名与初始化脚本：

| `--sample` 短名 | 示例模块 | 默认数据库名 | 初始化 SQL（按顺序） | 种子 |
| --- | --- | --- | --- | --- |
| `auth-core` | `auth-core-boot-sample` | `kf_sample_auth_core` | 示例 `sql/schema.sql` → `sql/sample.sql` | 有 |
| `auth-rbac` | `auth-rbac-boot-sample` | `kf_sample_auth_rbac` | `relation/auth-rbac/auth-rbac.sql` → 示例 `sql/schema.sql` → `sql/sample.sql` | 有 |
| `auth-rbac-security` | `auth-rbac-security-boot-sample` | `kf_sample_auth_rbac_security` | `relation/auth-rbac/auth-rbac.sql` → `relation/login-security/spring-session-mysql.sql` → 示例 `sql/schema.sql` → `sql/sample.sql` | 有 |
| `basic` | `basic-boot-sample` | `kf_sample_basic` | `relation/basic-support/basic-support.sql` | 无 |
| `login` | `login-boot-sample` | `kf_sample_login` | `relation/login-security/spring-session-mysql.sql` | 无 |
| `storage` | `storage-boot-sample` | `kf_sample_storage` | `relation/basic-support/basic-support.sql` | 无 |
| `tenant` | `tenant-boot-sample` | `kf_sample_tenant` | 无（仅创建空库） | 无 |

- 示例种子统一命名 `sample/<module>/sql/sample.sql`，替代 `seed-data.sql`。无种子示例不创建空的 `sample.sql`。
- 框架 DDL 保持唯一来源：示例模块不复制 `sys_*` 或 `basic-support` 表定义。
- `basic-boot-sample` 继续使用 MySQL：开启 `cu.request.persistent.database=true` 将请求日志写入 `sys_request_log`，由 `relation/basic-support/basic-support.sql` 建表；测试使用独立 MySQL 测试库。
- `tenant-boot-sample` 的 `application.yml` 使用 MySQL 数据源，默认库名 `kf_sample_tenant`，不建表；`db-init --sample tenant` 只创建空库，`sample-run --sample tenant` 将其纳入统一启动与停止流程。
- 选择“每示例独立库”而非共享演示库：两个 RBAC 示例共享同名 `sys_*` 表但种子语义不同；独立库让“每示例一份 `sample.sql`”和单独 `--reset` 互不影响，也契合 7 个示例无法同时占用同一端口的事实。

### 2. SQL：MySQL 8 专用、无删除语句

- `relation/auth-rbac/auth-rbac.sql`：
  - 删除“MySQL 与 H2 通用”注释与 H2 相关说明；使用 MySQL 8 语法（保持现有列定义与索引，不强行改列类型）。
  - 10 张表使用 `CREATE TABLE IF NOT EXISTS`，视图使用 `CREATE OR REPLACE VIEW`（MySQL 8 无 `CREATE VIEW IF NOT EXISTS`），删除所有 `DROP TABLE` / `DROP VIEW`。
  - `sys_menu_route.meta` 继续保留 `varchar(512)`，因为实体用 Fastjson 映射 `Map`，不改为 JSON 列。
- `relation/basic-support/basic-support.sql`：4 张表改为 `CREATE TABLE IF NOT EXISTS`，删除 `DROP TABLE`。
- `relation/login-security/spring-session-mysql.sql`：已满足幂等与 MySQL 专用要求，仅核对字符集与当前 Spring Session 版本一致。
- 示例 `schema.sql`：
  - `auth-core` 已有 8 张表均为 `IF NOT EXISTS`，追加 `seed_state`。
  - `auth-rbac` 2 张表、`auth-rbac-security` 2 张表：去掉 `DROP TABLE IF EXISTS`，改 `CREATE TABLE IF NOT EXISTS`，各自追加 `seed_state`。
  - `seed_state` 结构：`id BIGINT PRIMARY KEY`、`seed_key VARCHAR(128) NOT NULL UNIQUE`、`create_time DATETIME`、`update_time DATETIME`；只出现在有种子示例的 schema 中，由示例自有的 `schema.sql` 拥有。
- 只有 `db-init --reset --yes` 会执行 `DROP DATABASE`；SQL 文件本身永不删表。

### 3. 幂等种子：`seed_state` 组守卫

采用与 `identity-hub` 相同的“种子组开关”，但适配本仓库种子表的现有形态：

```sql
-- 组：<sample>-demo-v1
INSERT IGNORE INTO `target_table` (`id`, ...)
SELECT <固定行>, ...
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = '<sample>-demo-v1');
-- ... 同组其余 INSERT ...

INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT <固定组ID>, '<sample>-demo-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = '<sample>-demo-v1');
```

规则：

- 每个种子组的第一行语句都带 `WHERE NOT EXISTS (SELECT 1 FROM seed_state WHERE seed_key = '<key>')`；组末写 `seed_state`。
- 所有种子行使用**固定主键**（或已有唯一键），使组执行中途失败、`seed_state` 未写入时，重跑依靠 `INSERT IGNORE` 跳过已成功行、补齐缺失行；不使用数据库自增生成种子主键。
- 因为每个示例独立库，可以安全使用各示例原先自己的固定 ID（例如 `auth-rbac-security` 的 4 个用户固定为 `1..4`，满足测试对 `admin2.id=2` 的断言），不存在跨示例主键冲突。
- 已写入组在重跑时整组跳过：人工删除的行不会复活，人工修改的字段不会被覆盖；新增演示数据时追加新 `seed_key` 组，不改旧组内容。
- 组可保持在示例级别（一个示例一个 key），也可按互不依赖的数据域拆多个 key；拆分时必须保证组间不依赖同组外的自动生成 ID。初始实现采用**每个示例一个主种子组**，后续追加块使用后缀版本 key。
- 兼容风险：`auth-core` 与 `auth-rbac-security` 现有逐行 `WHERE NOT EXISTS` 必须改为组守卫 + 固定 ID；`auth-rbac` 的裸 INSERT 要补齐列名（避免依赖列顺序）和固定 ID。

### 4. 配置与脚本（对齐 `identity-hub`，合并 `--sample`）

新增目录与文件：

```text
sample/config.properties
sample/config-dev.properties          # gitignore，可选本地覆盖
scripts/lib/common.sh
scripts/db-init.sh / db-init.cmd
scripts/sample-run.sh / sample-run.cmd
scripts/sample-stop.sh / sample-stop.cmd
sample/run/<sample>.pid               # gitignore
sample/logs/<sample>.log              # gitignore
```

`sample/config.properties` 默认键：

```properties
db.host=127.0.0.1
db.port=3306
db.user=root
db.password=root
mysql.exe=C:/Java/Middleware/mysql/bin/mysql.exe
java.bin=java
health.timeout=180

sample.auth-core.db=kf_sample_auth_core
sample.auth-core.port=8082
sample.auth-core.jar=sample/auth-core-boot-sample/target/auth-core-boot-sample-0.2.1-exec.jar

sample.auth-rbac.db=kf_sample_auth_rbac
sample.auth-rbac.port=8081
sample.auth-rbac.jar=sample/auth-rbac-boot-sample/target/auth-rbac-boot-sample-0.2.1-exec.jar

sample.auth-rbac-security.db=kf_sample_auth_rbac_security
sample.auth-rbac-security.port=8083
sample.auth-rbac-security.jar=sample/auth-rbac-security-boot-sample/target/auth-rbac-security-boot-sample-0.2.1-exec.jar

sample.basic.db=kf_sample_basic
sample.basic.port=8080
sample.basic.jar=sample/basic-boot-sample/target/basic-boot-sample-0.2.1-exec.jar

sample.login.db=kf_sample_login
sample.login.port=8080
sample.login.jar=sample/login-boot-sample/target/login-boot-sample-0.2.1-exec.jar

sample.storage.db=kf_sample_storage
sample.storage.port=8080
sample.storage.jar=sample/storage-boot-sample/target/storage-boot-sample-0.2.1-exec.jar

sample.tenant.db=kf_sample_tenant
sample.tenant.port=8080
sample.tenant.jar=sample/tenant-boot-sample/target/tenant-boot-sample-0.2.1-exec.jar
```

- 加载顺序沿用 `identity-hub`：`config.properties` < `sample/config-dev.properties`（或 `KEWEN_CONFIG_DEV`，存在时）< 命令行覆盖。
- 认证参数写入临时 MySQL defaults 文件，避免 `-p密码` 暴露在进程列表；支持 `--db-host/--db-port/--db-user/--db-password/--mysql-exe` 临时覆盖；`.cmd` 包装脚本复用 `identity-hub` 的 Git Bash 定位与参数转发。
- `db-init.sh`：
  - 必填 `--sample <short-name>`，未知名称列出 7 个合法值；支持 `--reset`、`--yes`、`--db-host` 等连接覆盖。
  - 无 `--reset`：库不存在则 `CREATE DATABASE ... utf8mb4`，存在则复用；依次执行 manifest 中 SQL（`mysql --defaults-extra-file=... <db> < file`）；`tenant` 的 manifest 为空，只创建空库。
  - 有 `--reset`：未传 `--yes` 时交互确认；确认后 `DROP DATABASE IF EXISTS` 再建库执行 SQL。
  - 任何 SQL 失败立即非零退出，不吞错误；失败后库可能保留已完成部分，修复后可直接重跑（幂等补齐）或 `--reset --yes`。
- `sample-run.sh`：
  - 必填 `--sample`，选项 `--reset`、`--yes`、`--init-only`、`--detach`、连接覆盖、`--java`/`--java-bin` 可选。
  - `--init-only`：先校验 MySQL 客户端，调用 `db-init.sh` 后退出；不检查 jar/端口、不启动进程。
  - 正常模式：先校验 jar 存在、端口空闲，再调用 `db-init.sh`（透传 `--sample`/`--reset`/`--yes`/连接参数），随后以 `java -jar <jar> --server.port=<port> --spring.datasource.url=... --spring.datasource.username=... --spring.datasource.password=...` 启动单个示例；日志重定向到 `sample/logs/<sample>.log`，PID 与 Windows PID 写入 `sample/run/<sample>.pid`。
  - 健康检查：每个示例提供一个 2xx 就绪 URL（如 `login` 用 `/login.html`，`auth-core` 用 `/coredemo/`，`auth-rbac-security` 用 `/login.html`，`basic` 用 `/filter/hello`，`tenant` 用 `/hello`，`auth-rbac` 用鉴权后端点的固定演示身份可达 URL，`storage` 用可返回统一 JSON 的只读端点）；具体 URL 写入 `common.sh` 的示例元数据，健康检查失败输出日志尾部并杀死本次启动进程。
  - 前台模式监控 PID，任一退出则停止其余并返回非零；Ctrl+C 停止本次启动进程。`--detach` 启动成功后立即返回。
- `sample-stop.sh`：必填或可选 `--sample`，按 `sample/run/<sample>.pid` 校验命令行/进程后停止（Git Bash PID + Windows `winpid`，`taskkill` 兜底）；不扫描端口；无 PID 文件时视为未运行。
- 与 `identity-hub` 一致，**不提供 `--start-only`**：重复执行 `sample-run` 就是重跑幂等的 `db-init` 后启动，不清库、不重复种子；`--reset --yes` 才重建。
- `application.yml` 中配置默认 MySQL URL/账号（本地 `root/root`、各自默认库名），也允许环境变量/命令行覆盖；`sample-run` 用命令行覆盖与 `config.properties` 对齐。

### 5. 应用配置与 H2 清理

- 7 个示例 `application.yml`：删除 `spring.profiles.active: h2`、所有 `---` H2/mysql 分段、H2 console、H2 相关注释、`spring.sql.init` 配置；公共段保留非数据库配置；单段 MySQL 数据源（driver `com.mysql.cj.jdbc.Driver`，URL 使用 `jdbc:mysql://` + `useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false`）。
- 统一使用普通 MySQL 驱动，不再在示例默认配置里使用 `jdbc:p6spy:mysql://` / `P6SpyDriver`（p6spy 依赖可保留供使用方自行启用，`spy.properties` 删除 `org.h2.Driver` 示例；如保留 p6spy 日志功能由用户自行覆盖数据源配置）。
- 登录/会话相关示例（`login`、`auth-rbac-security`、`auth-rbac`）配置 `spring.session.jdbc.initialize-schema: never`，会话表由外部脚本创建。
- 所有 7 个示例 pom 移除 H2，显式声明 `com.mysql:mysql-connector-j`（runtime 或默认 compile，与已有风格一致；避免依赖 starter 传递）；`auth-core-spring-boot-starter` 移除 test 作用域 H2，增加 test 作用域 MySQL 驱动与测试支持依赖。
- 3 处 `PaginationInnerInterceptor(DbType.H2)` 改为 `DbType.MYSQL`：`basic-boot-sample` 的 `BasicBootSampleConfig`、`auth-rbac-boot-sample` 的 `AuthBootSampleConfig`、`auth-rbac-security-boot-sample` 的 `AuthRbacSecurityBootSampleConfig`。
- `auth-core-boot-sample` 的 `DemoStartupReporter` 删除 H2 图像/工作目录告警（MySQL 连接串不依赖工作目录）；`static/index.html` 的覆盖核对与页面提示去掉 H2 控制台/数据文件描述，改为 MySQL 示例库与重启数据保留；`verify.sh --stage=restart` 改为验证 MySQL 库上人工数据跨重启保留（`--reset` 才会清）。
- 端口不一致修正：`auth-rbac-security-boot-sample/application.yml` 的 `server.port` 从 8080 改为文档/配置一致的 8083，并同步相关 README、验证脚本/页面回调说明。
- 删除 `scripts/CheckCompat.java`、`scripts/check-sql-compat.sh`；新增 `scripts/check-sql-mysql.sh`（见下）。
- `.gitignore` 去掉 H2 数据文件规则，增加 `sample/run/`、`sample/logs/`、`sample/config-dev.properties`；清理工作区遗留的 `data/`、`sample/auth-core-boot-sample/data/` H2 文件（未跟踪）。
- 文档：更新根 README（中/英）、`relation/README.md`、`scripts/README.md`、7 个示例 README、相关 starter README 的 H2 示例与配置片段、`docs/application.yml` 注释、`skills/cu-create` 的生成/映射说明；`openspec/changes/archive/**`、`docs/decisions/**`、`docs/upgrade-jdk21-boot4.md` 作为历史记录不改。

### 6. 测试：本机 MySQL + 按场景独立测试库

- 连接参数默认 `127.0.0.1:3306` / `root` / `root`，可选由环境变量 `KEWEN_TEST_MYSQL_HOST`、`KEWEN_TEST_MYSQL_PORT`、`KEWEN_TEST_MYSQL_USER`、`KEWEN_TEST_MYSQL_PASSWORD` 覆盖（默认值即可在本机直接跑）。
- 新增轻量测试支持（如 `test-support` 模块或各测试模块共用工具类，实现时选其一；优先抽成仓库内独立 test-support 模块避免复制）：
  - `MySqlTestDatabase.create(scenario, scripts...)`：连接 MySQL 服务器（不带库名），创建 `kf_test_<scenario>_<8位随机>` 数据库并执行提供的 classpath/文件 SQL 脚本；记录连接信息供 `@DynamicPropertySource` 与 `DriverManagerDataSource` 使用。
  - `close()` 删除数据库；注册 JVM shutdown hook 兜底清理。连接拒绝/建库失败时抛出明确异常，不静默跳过。
- 受影响测试与场景库：
  - `auth-core-spring-boot-starter`：`AuthExceptionHandlerAssemblyTest` 的 H2 DataSource 改为 MySQL 测试库（`kf_test_auth_core_starter_<rand>`），只需空库存在（不建表）；pom 加 MySQL 驱动 test 依赖。
  - `auth-core-boot-sample`：`StarterAssemblyTest`、`AuthRangeStartupFailureTest` 的 H2 DataSource 改为按测试方法/测试类创建 MySQL 测试库（`kf_test_auth_core_assembly_<rand>`、`kf_test_auth_core_startup_failure_<rand>` 等），按需执行 `sql/schema.sql`；不再需要 H2 驱动。
  - `basic-boot-sample`：`AbstractBasicSampleWebTest` 去掉 `@ActiveProfiles("h2")`，改用 `@DynamicPropertySource` 指向 `kf_test_basic_web_<rand>`，初始化执行 `sql/basic-support.sql`；多个测试子类共享同一 Spring 上下文与测试库。
  - `auth-rbac-boot-sample`：`AbstractRbacSampleWebTest` 去掉 `@ActiveProfiles("h2")`，指向 `kf_test_auth_rbac_web_<rand>`，初始化执行 `sql/auth-rbac.sql` + `sql/schema.sql` + `sql/sample.sql`；`DeptInheritanceSampleTest` 的运行时插删继续有效并自行清理。
  - 其它没有 DB 断言的测试保持纯单元测试；若新增 DB 测试按同一规则使用场景库名。
- `scripts/check-sql-mysql.sh`（bash，复用 `lib/common.sh` 与 `mysql` 客户端）：
  - 对 6 个带 SQL 的示例在临时库 `kf_check_<sample>_<pid>` 上按 manifest 执行一遍并记录表行数/对象数量（`tenant` 无 SQL，不参与）；
  - 第二次执行验证不重复、不报错、行数不变；
  - 对含种子示例删除一条种子行后第三次执行，验证被删行不复活、其它行数不变；
  - 每次结束 `DROP DATABASE IF EXISTS` 临时库；任一断言失败非零退出。

### 7. 规格与归档

- `sample/demo-database-profiles` 的 8 条旧要求全部移除，新增 MySQL-only 要求；`sample/rbac-security-verification-demo` 修改 2 条要求（默认启动只不依赖身份源、种子改为独立库幂等）。
- 主规格 `openspec/specs/sample/demo-database-profiles/spec.md` 的 `Purpose` 仍是 H2 描述；归档本变更时同步把 Purpose 改为“MySQL 8 唯一数据库、每示例独立库、外部幂等初始化与脚本化启动的约束”。

## Risks / Trade-offs

- **[本机 MySQL 成为测试硬前提]** → 默认本地 3306 root/root 并给出清晰失败信息；测试只在连接失败时失败，不跳过；支持环境变量覆盖便于换机。
- **[种子固定 ID 与现有测试/文档耦合]** → 各示例已独立库，沿用或收敛固定 ID；按示例逐条核对种子行与期望值（页面真值表、verify.sh、README）同步更新。
- **[组中途失败后部分行存在]** → 固定主键/唯一键 + `INSERT IGNORE` + 组末 `seed_state`，重跑补齐而不重复；实现时审计每张种子表是否都有主键或唯一键可用。
- **[多个示例共用 8080（basic/login/storage/tenant）]** → 一次只运行一个示例；`sample-run` 启动前检查端口并提示冲突；需要并行时改 `config.properties` 端口或 `--server.port`。
- **[`--reset` 误删数据]** → 不带 `--yes` 时交互确认；脚本只删除 `--sample` 对应的库，不触碰其它示例库。
- **[MySQL 校验/测试留下临时库]** → 正常路径 `close()` 删除，shutdown hook 兜底，命名统一 `kf_test_*` / `kf_check_*` 便于清理；文档说明异常中断后的清理命令。
- **[历史文档仍出现 H2 字样]** → 明确仅归档变更、决策记录、历史升级记录保留；现行代码/配置/脚本/README 不允许残留，由 grep 检查项验收。

## Migration Plan

1. 先改 SQL：重写 `relation/auth-rbac`、`relation/basic-support` 的 MySQL DDL，重写三个示例 `schema.sql`（加 `seed_state`）与 `sample.sql`（组守卫 + 固定 ID + `INSERT IGNORE`），完成 `scripts/check-sql-mysql.sh` 并在本机 MySQL 验证。
2. 新增 `sample/config.properties` 与 `scripts` 脚本族（`common.sh`、`db-init`、`sample-run`、`sample-stop` 及 `.cmd`），验证全部 7 个示例的首次初始化、重复初始化、`--reset --yes`、`--init-only`、`--detach` + stop（`tenant` 验证空库初始化）。
3. 改 7 个示例配置与 pom：移除 H2、切 MySQL、`DbType.MYSQL`、`initialize-schema: never`、删除启动期 SQL 初始化；同步 `DemoStartupReporter`、静态页与 `verify.sh`。
4. 引入 MySQL 测试支持，迁移受影响测试，删 H2 依赖与旧 H2 校验脚本；在本地 3306 上跑相关模块测试与 `mvn verify`。
5. 更新现行文档、`cu-create` 说明与主规格 Purpose；执行全仓 H2 残留检索（排除历史记录）与脚本冒烟；最后归档变更。
6. 回滚策略：全部为仓库内代码/配置/脚本/文档变更，无需数据迁移；回滚以 git revert 恢复上一版本，但不在新版本内保留 H2 开关。
