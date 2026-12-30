# scripts

维护脚本与初始化/快速启动脚本。初始化脚本在仓库根目录通过 Git Bash 运行，Windows 可用同名 `.cmd` 包装脚本。

## 数据库脚本（MySQL 8）

全部 8 个示例都需要可连接的 MySQL 8：其中 7 个需要建表/种子（`auth-core`、`auth-rbac`、`auth-rbac-security`、`dict`、`basic`、`login`、`storage`），`tenant` 只需要一个空库（不建表、不执行任何 SQL）。

要求本机 MySQL 8 可用。默认连接 `127.0.0.1:3306`、`root/root`，可在 `sample/config.properties` 或命令行覆盖；`mysql` 客户端不在 PATH 时配置 `mysql.exe` / 传 `--mysql-exe`。详细配置见 [sample/config.properties](../sample/config.properties)。

### db-init

只初始化单个示例的独立数据库，不启动应用：

```bash
bash scripts/db-init.sh --sample auth-rbac
bash scripts/db-init.sh --sample auth-core --reset --yes
bash scripts/db-init.sh --sample tenant
scripts\db-init.cmd --sample login
```

- `--sample <name>`：必填，接受 `auth-core`、`auth-rbac`、`auth-rbac-security`、`dict`、`basic`、`login`、`storage`、`tenant`；`tenant` 只创建空库，不执行 SQL。
- 默认幂等：数据库已存在时复用，`CREATE TABLE IF NOT EXISTS` 与 `seed_state` 守卫种子保证不重复、不清库、不复活人工删除的种子；可反复执行。
- `--reset`：删除该示例数据库后重建并重新写入种子；不加 `--yes` 时会交互确认；只影响 `--sample` 指定的库。
- 连接临时覆盖：`--db-host`、`--db-port`、`--db-user`、`--db-password`、`--mysql-exe`。
- 可选本地覆盖：创建被 gitignore 的 `sample/config-dev.properties`，或设置 `KEWEN_SAMPLE_CONFIG_DEV` 指向仓库外文件；优先级 `config.properties` < 本地覆盖 < 命令行。

### sample-run

启动单个示例，**支持全部 8 个示例**：

```bash
bash scripts/sample-run.sh --sample auth-rbac
bash scripts/sample-run.sh --sample auth-rbac-security --reset --yes --detach
bash scripts/sample-run.sh --sample login --init-only
bash scripts/sample-run.sh --sample basic
bash scripts/sample-run.sh --sample tenant --detach
bash scripts/sample-run.sh --sample login --profile local-idp
bash scripts/sample-run.sh --sample auth-rbac-security --profile sso
scripts\sample-run.cmd --sample tenant
```

- 8 个示例每次都会先执行幂等的 `db-init`：`auth-rbac` / `auth-rbac-security` 会依次执行 `relation/dict/dict.sql`、`relation/auth-rbac/auth-rbac.sql`（以及登录示例的会话脚本）；`dict` 只执行 `relation/dict/dict.sql`；`basic` 使用 `kf_sample_basic` 并执行 `relation/basic-support/basic-support.sql`（请求日志落库 `sys_request_log`）；`tenant` 只创建空库 `kf_sample_tenant`、不执行 SQL。
- 不带 `--reset` 时重复执行不清库、不重复种子。
- `--init-only`：只初始化数据库并退出，不要求 jar 已构建，不启动进程。
- `--profile <name>`：把 Spring profile 透传为应用的 `--spring.profiles.active=<name>`；可重复指定或用逗号分隔（重复指定时按逗号拼接），不传时不追加该参数。例如 `--sample login --profile local-idp`（本地 IDP :9010）、`--sample login --profile identity-hub`（identity-hub :9001）、`--sample auth-rbac-security --profile sso`；`--init-only` 不启动应用，不校验 profile 或身份源。
- `--detach`：健康检查通过后立即返回，进程留在后台，PID 记录在 `sample/run/<sample>.pid`，日志在 `sample/logs/<sample>.log`。
- 前台运行时按 Ctrl+C 停止本次启动的进程。
- 连接覆盖参数同 `db-init`。
- 没有 `--start-only`：保留数据重启应用直接重复执行 `sample-run`（不带 `--reset`）即可。
- 启动前需要先在仓库根执行 `mvn -q -DskipTests package` 生成各示例可执行 jar；默认端口：`basic`/`login`/`storage`/`tenant` 8080、`auth-rbac` 8081、`auth-core` 8082、`auth-rbac-security` 8083、`dict` 8084，同时只能运行占用同一端口的示例（可在配置中改端口）。

### sample-stop

按 PID 文件停止 `sample-run` 启动的示例进程，不扫描端口、不误杀其它进程：

```bash
bash scripts/sample-stop.sh --sample auth-rbac
bash scripts/sample-stop.sh --all
scripts\sample-stop.cmd --sample basic
```

不传 `--sample` / `--all` 时停止全部 8 个示例中当前记录的进程；PID 文件位于 `sample/run/<sample>.pid`。

### check-sql-mysql.sh

在真实 MySQL 上校验 7 个带 SQL 资产的示例（`auth-core`、`auth-rbac`、`auth-rbac-security`、`dict`、`basic`、`login`、`storage`；`tenant` 没有 SQL，不参与），替代旧的 SQL 兼容性校验：

```bash
bash scripts/check-sql-mysql.sh
```

- 为每个示例创建临时库 `kf_check_<sample>_<pid>`，按 manifest 执行两遍，核对所有表行数不变；
- 含种子的 3 个示例删除一条种子行后再执行一遍，核对被删行不复活、其它表行数不变；
- 失败以非零状态退出；结束（含异常退出）删除临时库。

## 测试数据库约定

- 所有数据库相关测试连接本机 MySQL：默认 `127.0.0.1:3306`、`root/root`，可用环境变量 `KEWEN_TEST_MYSQL_HOST`、`KEWEN_TEST_MYSQL_PORT`、`KEWEN_TEST_MYSQL_USER`、`KEWEN_TEST_MYSQL_PASSWORD` 覆盖。
- 测试支持类按测试场景/测试类创建独立测试库 `kf_test_<scenario>_<随机后缀>`，执行场景所需 DDL 与种子，测试结束删除，JVM 退出钩子兜底清理。
- 数据库相关测试不提供任何嵌入式数据库回退，本机 MySQL 不可用时 `mvn test` 直接失败并提示连接原因；`basic-boot-sample` 的测试也连接本机 MySQL 并按 `sql/basic-support.sql` 初始化独立测试库。
- 异常中断后如残留测试库，可手工清理（示例）：

```bash
mysql --host=127.0.0.1 --port=3306 --user=root --password=root -e "SHOW DATABASES LIKE 'kf_test_%';"
mysql --host=127.0.0.1 --port=3306 --user=root --password=root -e "DROP DATABASE IF EXISTS \`kf_test_xxx\`;"
```

## 其它维护脚本

### check-config-docs.sh

校验 `docs/application.yml` 覆盖全部 `@ConfigurationProperties` 与 additional metadata 中的配置键：

```bash
mvn -q -DskipTests compile
bash scripts/check-config-docs.sh
# 需要时指定：
SNAKEYAML_JAR=/path/to/snakeyaml.jar JAVA_BIN=/path/to/java bash scripts/check-config-docs.sh
```

环境变量：`SNAKEYAML_JAR`、`JAVA_BIN`；检查器为 `CheckConfigDocs.java`，只依赖 SnakeYAML。

### check-pom-version-sync.sh

版本号从 `cu-dependencies` BOM 派生到 5 处位置，改版本时用该脚本检查遗漏：

```bash
bash scripts/check-pom-version-sync.sh
# 检查另一目录：
VERSION_SYNC_ROOT=/path/to/repo bash scripts/check-pom-version-sync.sh
```

### check-no-lombok.sh

确认仓库不引入 Lombok 依赖与注解：

```bash
bash scripts/check-no-lombok.sh
```

## 相关文档

- [SQL 脚本](../relation/README.md)
- [全量配置参考](../docs/application.yml)
- [项目根 README](../README.md)
