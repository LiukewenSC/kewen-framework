# Tasks

## 1. SQL 改为 MySQL 8 并重写幂等种子

- [x] 1.1 重写 `relation/auth-rbac/auth-rbac.sql` 与 `relation/basic-support/basic-support.sql`：使用 `CREATE TABLE IF NOT EXISTS`、`CREATE OR REPLACE VIEW`，删除所有 `DROP TABLE` / `DROP VIEW` 与 H2 兼容说明，保留现有列与索引语义；验证：`rg -n "DROP TABLE|DROP VIEW|H2" relation/auth-rbac/auth-rbac.sql relation/basic-support/basic-support.sql` 无命中，并在本机 MySQL 临时库连续执行两遍成功。
- [x] 1.2 更新 `sample/auth-core-boot-sample/sql/schema.sql`（追加 `seed_state` 表）并把 `seed-data.sql` 重命名为 `sample.sql`，改为单种子组 `seed_state` 守卫 + 固定主键 + `INSERT IGNORE`；验证：在临时 MySQL 库执行 `schema.sql` 与 `sample.sql` 两遍不报错、行数不变，删除一条种子后重跑该行不复活且其余数据不变。
- [x] 1.3 更新 `sample/auth-rbac-boot-sample/sql/schema.sql`（去 `DROP`、改 `IF NOT EXISTS`、加 `seed_state`）与 `sql/sample.sql`（由裸 `INSERT VALUES` 改为组守卫 + 显式列名 + 固定主键）；验证：临时库按 `auth-rbac.sql → schema.sql → sample.sql` 连续执行两遍无重复，删一条种子后重跑不复活。
- [x] 1.4 更新 `sample/auth-rbac-security-boot-sample/sql/schema.sql`（去 `DROP`、改 `IF NOT EXISTS`、加 `seed_state`）与 `sql/sample.sql`（逐行守卫改为单组 `seed_state` 守卫，种子用户固定主键 `1..4`）；验证：临时库按 `auth-rbac.sql → spring-session-mysql.sql → schema.sql → sample.sql` 连续执行两遍无重复，`admin2.id=2` 仍成立，删一条种子后重跑不复活。
- [x] 1.5 更新 `relation/README.md` 与 3 个含种子示例 README 的“数据与种子”章节：说明独立库、`schema.sql` + `sample.sql`、`seed_state` 幂等与不复活语义、MySQL 8 专用；验证：文档中引用的 SQL 路径存在，且不出现 H2 兼容性描述。

## 2. 新增配置、初始化脚本与 MySQL 校验脚本

- [x] 2.1 新增 `sample/config.properties`（`db.host/port/user/password`、`mysql.exe`、`java.bin`、`health.timeout`、全部 7 个示例的 `sample.<name>.db/port/jar`，其中 `tenant` 只需空库），更新 `.gitignore` 增加 `sample/config-dev.properties`、`sample/run/`、`sample/logs/` 并移除 H2 数据文件规则；验证：配置键与 design.md 一致，`git check-ignore` 命中本地覆盖/运行/日志路径。
- [x] 2.2 新增 `scripts/lib/common.sh`：配置读取与本地覆盖、Git Bash/Windows 路径转换、临时 MySQL defaults 文件与清理、`mysql_exec`、建库/删库/库存在检查、SQL 文件执行、端口检查、`start_java`、`wait_http`、PID 停止；验证：`bash -n scripts/lib/common.sh` 通过，并写一个临时冒烟脚本 source 后验证 `to_win_path`/`load_config` 正常。
- [x] 2.3 新增 `scripts/db-init.sh` 与 `.cmd`：支持 `--sample <7 个短名之一>`、`--reset`、`--yes`、`--db-*`/`--mysql-exe` 覆盖，按 design.md 的 SQL 清单幂等初始化（`tenant` 只创建空库），`--reset` 需确认；验证：`bash -n`、`scripts\db-init.cmd --help` 可用，对临时配置的测试库连续执行两次成功、加 `--reset --yes` 可重建，未知 `--sample` 明确报错。
- [x] 2.4 删除 `scripts/CheckCompat.java` 与 `scripts/check-sql-compat.sh`，新增 `scripts/check-sql-mysql.sh`：在 `kf_check_<sample>_<pid>` 临时库对 6 个带 SQL 示例（含 `basic`，不含只有空库的 `tenant`）执行 manifest 两遍、核对行数不变，再删除含种子示例的一条种子行后重跑核对不复活，最终删临时库；验证：`bash -n` 通过、脚本在本机 3306 全绿，故意放入错误 SQL 时非零退出。
- [x] 2.5 新增 `scripts/sample-run.sh/.cmd` 与 `scripts/sample-stop.sh/.cmd`：`sample-run` 支持全部 7 个示例的 `--sample`、`--reset`、`--yes`、`--init-only`、`--detach`、连接覆盖，先调用 `db-init` 再检查 jar/端口、启动并等待健康检查；`sample-stop` 按 `sample/run/<sample>.pid` 停进程，不提供 `--start-only`；验证：`bash -n` 通过，`sample-run --help`/`sample-stop --help` 正常，`sample-run --sample auth-core --init-only` 在无 jar 情况下可完成初始化。
- [x] 2.6 重写 `scripts/README.md`：记录脚本用途、前置条件、`config.properties` 键、重复执行/`--reset` 语义、日志与 PID 位置、失败与清理方法；验证：文档中的每条命令与参数在当前脚本 `--help` 输出一致。
- [x] 2.7 将 `tenant-boot-sample` 纳入 `db-init` / `sample-run` / `sample-stop`：`db-init --sample tenant` 只创建空库 `kf_sample_tenant`（不建表、不执行 SQL），`sample-run --sample tenant` 通过 `/hello` 健康检查完成启动与停止；验证：`db-init --sample tenant` 连续执行两次成功、`sample-run --sample tenant --reset --yes --detach` 与 `sample-stop --sample tenant` 正常。

## 3. 示例应用改为 MySQL 并彻底移除 H2

- [x] 3.1 7 个示例 pom 移除 H2 并显式加入 `com.mysql:mysql-connector-j`；3 处 `PaginationInnerInterceptor(DbType.H2)` 改 `DbType.MYSQL`；`basic`/`auth-rbac` 的 `spy.properties` 移除 `org.h2.Driver` 示例，示例默认数据源不再使用 `jdbc:p6spy:mysql://`；验证：`rg` 在示例 pom/Java/spy 配置中无 H2 依赖与 `DbType.H2`，`mvn -q -DskipTests package` 通过。
- [x] 3.2 重写 7 个示例的 `application.yml`：删除 `h2` profile、H2 console、`spring.sql.init`、H2 注释与占位 mysql profile；改为单一 MySQL 数据源（环境变量默认本机 3306 root/root + 各示例库名），`login`/`auth-rbac-security`/`auth-rbac` 会话 `initialize-schema: never`，`basic` 保留 `cu.request.persistent.database=true` 请求日志落库，`tenant` 只保留 MySQL 数据源，`auth-rbac-security` 端口统一为 8083；验证：`rg "jdbc:h2|org.h2.Driver|on-profile: h2|h2-console|spring.sql.init|initialize-schema: embedded" sample/*/src/main/resources` 无命中，全部 7 个示例能通过 `sample-run --reset --yes --detach` 完成启动冒烟（build 后执行）。
- [x] 3.3 调整示例代码与验证脚本：删除/改写 `auth-core-boot-sample` 的 `DemoStartupReporter` H2 工作目录提示、`static/index.html` 的 H2 控制台/数据文件核对项与 `verify.sh` 的重启验证说明；核对 `auth-rbac-security-boot-sample/verify.sh` 的默认端口/README 与 8083 一致；验证：`mvn -q -DskipTests package` 通过，`sample-run --sample auth-core --reset --yes --detach` 后 `verify.sh` 全部通过、`--stage=restart` 通过，`sample-run --sample auth-rbac-security --reset --yes --detach` 后其 `verify.sh` 通过。
- [x] 3.4 更新全部现行示例/框架文档：根 `README.md`/`README.en.md` 的快速开始改为 MySQL 脚本路径；7 个示例 README 的启动/配置/数据/重置/覆盖边界章节；`boot/*` 与 `auth/*` README 中的 H2 示例配置改为 MySQL；`docs/application.yml` 注释；`skills/cu-create` 中移除 H2 profile 相关表述；验证：现行文档（排除归档、决策记录与升级历史）`rg -n "(?i)h2"` 无命中，README 中的命令按新脚本可执行。
- [x] 3.5 清理工作区遗留 H2 数据：删除未跟踪的 `data/`、`sample/auth-core-boot-sample/data/` 及任何 `*.mv.db`/`*.trace.db` 残留，确认 `.gitignore` 不再包含 H2 数据规则；验证：`git status --ignored` 不再列出 H2 数据文件，`git ls-files` 不含 H2 数据文件。

## 4. 测试改用本机 MySQL 独立场景库

- [x] 4.1 新增共享测试支持（优先独立 `test-support` 模块，按 `identity-hub` 的 `MySqlTestSchema` 模式实现 `MySqlTestDatabase`）：默认连接 `127.0.0.1:3306` / `root` / `root`（支持环境变量覆盖），按 `kf_test_<scenario>_<随机后缀>` 建库、执行传入 SQL 脚本、提供 DataSource/JDBC URL、`close()` 删库并注册 JVM shutdown hook；接入根 pom 模块列表与所需依赖；验证：测试支持模块 `mvn -q test-compile` 通过，并有一个最小自测创建/删除 `kf_test_*` 库成功。
- [x] 4.2 迁移 `auth/auth-core-spring-boot-starter`：`AuthExceptionHandlerAssemblyTest` 去除 H2 DataSource，改用 `MySqlTestDatabase` 的空场景库；pom 移除 H2、加 test 作用域 MySQL 驱动与测试支持依赖；验证：在本地 3306 MySQL 运行时 `mvn -q -pl auth/auth-core-spring-boot-starter test` 通过，依赖树无 `com.h2database:h2`。
- [x] 4.3 迁移 `sample/auth-core-boot-sample`：`StarterAssemblyTest`、`AuthRangeStartupFailureTest` 去除 H2 DataSource，改用按场景创建的 MySQL 测试库并执行必要的 `schema.sql`；pom 移除 H2；验证：`mvn -q -pl sample/auth-core-boot-sample test` 通过，覆盖所有原 A1-A3、D13-D14 断言，错误信息仍指向正确位置。
- [x] 4.4 迁移 `sample/basic-boot-sample`：`AbstractBasicSampleWebTest` 去掉 `@ActiveProfiles("h2")`，通过 `@DynamicPropertySource` 指向 `kf_test_basic_web_<rand>` 并执行 `sql/basic-support.sql`；pom 移除 H2；验证：`mvn -q -pl sample/basic-boot-sample test` 通过，测试期间请求日志写入 MySQL 测试库且结束后库被删除。
- [x] 4.5 迁移 `sample/auth-rbac-boot-sample`：`AbstractRbacSampleWebTest` 去掉 `@ActiveProfiles("h2")`，指向 `kf_test_auth_rbac_web_<rand>` 并执行 `sql/auth-rbac.sql` + `sql/schema.sql` + `sql/sample.sql`；pom 移除 H2；验证：`mvn -q -pl sample/auth-rbac-boot-sample test` 通过，`DeptInheritanceSampleTest` 全部断言通过且运行时插删自清理。
- [x] 4.6 在 `scripts/README.md` 或开发说明中补充测试 MySQL 约定：默认 `127.0.0.1:3306/root/root`、场景库命名 `kf_test_*`/`kf_check_*`、异常中断后的清理命令、`mvn test` 需要本机 MySQL 且不提供 H2 回退；验证：文档命令可复制执行，测试失败信息与文档约定一致。

## 5. 集成验证与收尾

- [x] 5.1 执行 `scripts/check-sql-mysql.sh` 验证 6 个带 SQL 示例（`auth-core`、`auth-rbac`、`auth-rbac-security`、`basic`、`login`、`storage`）的 manifest 幂等、重复执行不重复、删种子不复活，且临时库清理干净（`SHOW DATABASES LIKE 'kf_check_%'` 为空）。
- [x] 5.2 对全部 7 个示例逐一冒烟：`db-init --sample <name>` 连续执行两次确认幂等（`tenant` 只创建空库）；`sample-run --sample <name> --reset --yes --detach` 启动成功、健康检查通过、`sample-stop --sample <name>` 后进程与 PID 文件清理；不带 `--reset` 再次 `sample-run` 确认数据保留且日志中无重复种子；确认无 `--start-only` 参数。
- [x] 5.3 全量构建与测试：在本地 MySQL 3306 可用前提下执行 `mvn -q verify`（或按仓库约定全量测试命令）全部通过；确认所有受影响模块测试真实连到 MySQL（日志或连接配置可见），且无数据库测试被跳过。
- [x] 5.4 全仓 H2 残留核查：排除 `openspec/changes/archive/**`、`docs/decisions/**`、`docs/upgrade-jdk21-boot4.md` 后，`rg -n "(?i)h2|org\.h2|jdbc:h2|com\.h2database"` 在代码、配置、脚本、pom、现行文档中无命中；`mvn dependency:tree -Dincludes=com.h2database:h2` 无输出。
- [x] 5.5 规格与变更校验：运行 `openspec validate mysql-only-sample-databases --strict` 通过，核对 proposal/specs/design/tasks 与实现一致；归档前检查 `sample/demo-database-profiles` 主规格 Purpose 需按 design.md 第 7 节同步更新。

## Workflow follow-up

- 归档本变更（`openspec archive mysql-only-sample-databases` 或当前仓库使用的归档流程）时，同步更新 `openspec/specs/sample/demo-database-profiles/spec.md` 的 Purpose 为 MySQL 8 独立示例库与外部幂等初始化约束。
- 归档后确认 specs 目录中不再保留 H2 profile 相关要求，且 `sample/rbac-security-verification-demo` 的默认启动与种子条款已合并。
