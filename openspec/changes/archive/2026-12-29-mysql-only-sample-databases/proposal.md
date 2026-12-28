# Proposal

## Why

当前 7 个示例默认依赖 H2（内存库或文件库），MySQL 只是占位配置和手工脚本兜底；建表脚本为兼容 H2 而受限，种子脚本幂等性不一致，且没有统一的数据库初始化与快速启动入口。这与项目只面向 MySQL 8 的定位不一致，也导致 MySQL 侧长期缺少可重复的真实执行验证。

## What Changes

- **BREAKING**：彻底移除 H2。删除所有示例与测试中的 H2 依赖、`h2` profile、H2 console、H2 连接串、H2 文件数据及面向 H2 的 SQL 校验脚本；`DbType.H2` 改为 MySQL；测试全部改用真实 MySQL。
- 所有 SQL 改为 MySQL 8 专用语法：表使用 `CREATE TABLE IF NOT EXISTS`，视图使用 `CREATE OR REPLACE VIEW`，脚本内不再包含 `DROP TABLE` / `DROP VIEW`；只有显式 `--reset --yes` 才删除并重建数据库。
- 每个示例使用独立 MySQL 数据库；统一初始化与快速启动脚本覆盖全部 7 个示例：`auth-core`、`auth-rbac`、`auth-rbac-security`、`basic`、`login`、`storage` 需要建表/种子（`basic` 保留请求日志落库 `sys_request_log`）；`tenant` 只创建空库、不建表、不执行 SQL，同样纳入脚本启动。
- 种子迁移为 `seed_state` 组守卫 + `INSERT IGNORE` / `WHERE NOT EXISTS`：重复执行不重复插入，人工删除或修改的种子不会被恢复或覆盖，新种子通过新的 `seed_key` 组追加。各示例种子统一命名为 `sample.sql`。
- 新增仓库级脚本与配置：`sample/config.properties`（支持可选本地覆盖与命令行覆盖）、`scripts/db-init.sh/.cmd`、`scripts/sample-run.sh/.cmd`、`scripts/sample-stop.sh/.cmd`、`scripts/lib/common.sh`。应用启动期不再执行任何建表或种子 SQL，JDBC 会话初始化交由外部脚本完成（`initialize-schema: never`）。
- 测试数据库固定使用本机 MySQL（默认 `127.0.0.1:3306`、`root/root`），按场景/测试类创建带随机后缀的独立测试库、执行对应脚本并在结束后清理；用真实 MySQL 校验替代 H2 SQL 兼容性检查。
- 同步更新受影响的现行规格、README、starter 文档、示例验证脚本与 `cu-create` 技能说明；归档的历史变更文档保持原样。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `sample/demo-database-profiles`：用“MySQL 8 唯一数据库、每示例独立库、外部幂等初始化、快速启动与停止脚本、种子 `seed_state` 守卫、MySQL 测试库隔离”替换原有 H2 profile、无 MySQL 默认启动、H2 双向兼容与文件库持久化要求。
- `sample/rbac-security-verification-demo`：默认启动不再以“不依赖外部数据库”为前提，改为依赖本机 MySQL 示例库；种子要求改为独立数据库内 `seed_state` 守卫的幂等种子，不再要求跨示例共库不冲突及进入 H2 兼容性检查。

## Impact

- SQL 与配置：`relation/auth-rbac/auth-rbac.sql`、`relation/basic-support/basic-support.sql`、`relation/login-security/spring-session-mysql.sql`、`sample/*/sql/{schema.sql,seed-data.sql}`（种子改名为 `sample.sql`）、7 个示例的 `application.yml` 及 pom。
- 运行与示例代码：3 处 `DbType.H2`、`DemoStartupReporter` 的 H2 路径提示、`spy.properties`、`auth-core` 示例页面/验证脚本中的 H2 文件与控制台说明。
- 脚本与配置：新增 `sample/config.properties`、`scripts/lib/common.sh` 及 `db-init` / `sample-run` / `sample-stop` 的 `.sh` / `.cmd` 版本；删除 `scripts/check-sql-compat.sh` 与 `CheckCompat.java`，替换为真实 MySQL 校验。
- 测试：`sample/auth-core-boot-sample`、`sample/auth-rbac-boot-sample`、`sample/basic-boot-sample` 与 `auth/auth-core-spring-boot-starter` 中的 H2 测试数据源改为按场景创建的 MySQL 测试库；补齐受测模块的 MySQL 驱动依赖。
- 文档与规格：根 README（中/英文）、`relation/README.md`、`scripts/README.md`、各 starter 与示例 README、`docs/application.yml` 注释、`skills/cu-create` 说明与现行 OpenSpec 规格；不改归档历史。
- 示例分层：`basic` 依赖 MySQL 持久化请求日志，`tenant` 只需空库不建表，两者都进入启动脚本；七牛对象存储逻辑不变；不引入自动迁移工具。
