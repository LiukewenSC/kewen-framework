# Spec Delta

## REMOVED Requirements

### Requirement: H2 配置的作用域限定在示例工程的 profile 内

**Reason**: H2 被彻底移除，示例不再提供 H2 profile 或任何 H2 配置。

**Migration**: 所有示例统一使用 MySQL 数据源；原 H2 profile 段、H2 依赖与 H2 console 配置直接删除，不再保留 profile 切换。

### Requirement: 示例工程默认启动不依赖本地 MySQL

**Reason**: 示例改为 MySQL 8 单数据库，默认启动必须以本机 MySQL 示例库为前提。

**Migration**: 先按示例执行 `scripts/db-init.sh --sample <name>` 完成独立示例库初始化，再启动示例。

### Requirement: 切回 MySQL 不破坏使用者已有数据

**Reason**: 不再存在 H2 与 MySQL 两个 profile 之间的切换；幂等初始化与数据保留改由独立库、`seed_state` 与 `--reset` 规则约束。

**Migration**: 使用 `db-init --sample <name>` 重复执行保留现有数据；仅显式 `--reset --yes` 会删除并重建该示例数据库。

### Requirement: 框架建表脚本保持单一来源

**Reason**: 单一来源原则保留并扩展为外部 MySQL 初始化脚本体系，原条目与新的初始化顺序、独立库规则合并表达。

**Migration**: 框架表仍只来自 `relation/` 下的唯一脚本，由 `db-init` 按示例数据库执行。

### Requirement: 示例专属结构与种子数据分文件且按序加载

**Reason**: 加载方式由应用启动期改为外部初始化脚本，文件名与执行职责重新定义。

**Migration**: 示例业务表保留在 `sample/<module>/sql/schema.sql`，种子统一为同目录 `sample.sql`，由 `db-init` 按“框架 DDL → 示例 schema → sample.sql”顺序执行。

### Requirement: 会话表由会话存储机制独占创建

**Reason**: Spring Session 的自动建表被移除，会话表改由外部脚本统一创建，应用启动期不再执行任何 SQL。

**Migration**: 执行 `relation/login-security/spring-session-mysql.sql`（由 `db-init` 纳入对应示例初始化），并在应用配置中保持 `spring.session.jdbc.initialize-schema: never`。

### Requirement: 示例 SQL 变更须经双向兼容校验

**Reason**: H2 校验已删除，SQL 只面向 MySQL 8，不再要求 H2(MySQL 兼容模式) 可执行。

**Migration**: 改为在真实 MySQL 测试库上校验初始化脚本可执行、可重复执行且种子不重复、不复活。

### Requirement: 以文件库承载数据的示例在重启后保留数据

**Reason**: 不再存在以 H2 文件库承载数据的示例；持久化由 MySQL 独立示例库承担。

**Migration**: 所有示例数据存入各自的 MySQL 示例库，重启与重复初始化保留既有数据，重置通过 `--reset --yes` 完成。

## ADDED Requirements

### Requirement: MySQL 是唯一支持的示例数据库

示例工程的运行时、测试、初始化与校验脚本 MUST 只使用 MySQL 8；MUST NOT 声明或配置 H2 依赖、H2 profile、H2 连接串、H2 console 或面向 H2 的 SQL 校验。示例使用的分页等数据库方言 MUST 指向 MySQL。不访问数据表的示例同样 MUST 以可连接的 MySQL 数据源启动。

#### Scenario: 仓库中不存在 H2 残留

- **WHEN** 检查示例与框架测试的依赖、配置、脚本和现行文档
- **THEN** 不存在 H2 依赖、H2 profile、`jdbc:h2:` 连接串、H2 console 或 H2 SQL 校验脚本
- **AND** 示例的数据源驱动与分页方言均为 MySQL

#### Scenario: 不建表的示例只要求 MySQL 数据源

- **WHEN** 启动 `tenant-boot-sample`
- **THEN** 示例只依赖一个可连接的 MySQL 数据源
- **AND** 启动过程不执行任何建表或种子脚本

### Requirement: 每个需要数据库的示例拥有独立数据库

需要数据表的 6 个示例（`auth-core`、`auth-rbac`、`auth-rbac-security`、`basic`、`login`、`storage`）MUST 各自使用独立数据库，MUST NOT 在同一数据库中共享种子或依赖其它示例先写入的数据；`basic` MUST 继续将其请求日志写入本示例库的 `sys_request_log`。`tenant` 不建表，但也 MUST 使用独立空库并纳入初始化与快速启动脚本。每个示例的数据库名称 MUST 可在统一配置中调整。

#### Scenario: 初始化一个示例不影响其它示例

- **WHEN** 执行 `db-init --sample auth-rbac --reset --yes`
- **THEN** 只删除并重建 `auth-rbac` 对应的数据库
- **AND** 其它示例的数据库与数据保持不变

#### Scenario: 共享框架表的示例仍互相隔离

- **WHEN** `auth-rbac` 与 `auth-rbac-security` 各自初始化并写入同名的 `sys_*` 种子数据
- **THEN** 两个示例分别在自己的数据库中执行同一份 `auth-rbac` 框架 DDL
- **AND** 一方的种子增删改不影响另一方

### Requirement: 应用启动期不执行任何数据库初始化

示例应用 MUST NOT 在启动期执行任何 DDL 或种子 DML；MUST NOT 使用 `spring.sql.init` 自动执行脚本。使用 JDBC 会话的示例 MUST 将 `spring.session.jdbc.initialize-schema` 保持为 `never`，会话表由外部初始化脚本创建。

#### Scenario: 连接未初始化的空库启动

- **WHEN** 示例连接一个尚未执行初始化脚本的 MySQL 库启动
- **THEN** 应用不自行建表或写入种子
- **AND** 缺少表时启动或首次访问失败，并可由文档指引先执行初始化脚本

#### Scenario: 会话表只由外部脚本创建

- **WHEN** 使用 JDBC 会话的示例完成初始化并启动
- **THEN** 会话表只由 `relation/login-security/spring-session-mysql.sql` 在初始化阶段创建
- **AND** 应用启动期不重复创建或重建会话表

### Requirement: 外部幂等脚本独占初始化并可重复执行

仓库 MUST 提供 `scripts/db-init.sh` 与 `.cmd` 包装脚本，按 `sample/config.properties`（可被本地覆盖与命令行参数覆盖）执行 `--sample <name>` 对应的独立库初始化：建库、执行框架 DDL、示例 schema 与示例 `sample.sql`；对 `tenant` 只创建独立空库，不执行任何 SQL。目标库已存在时 MUST 仍可安全重复执行，不重复插入种子、不重建已有表、不清空已有数据；仅显式 `--reset --yes` 才删除并重建该示例数据库。

#### Scenario: 首次初始化独立示例库

- **WHEN** 对一个不存在的目标库执行 `db-init --sample auth-rbac`
- **THEN** 脚本创建该示例独立数据库
- **AND** 按框架 DDL、示例 schema、`sample.sql` 的顺序执行且全部成功

#### Scenario: 重复执行不清库

- **WHEN** 在已初始化且已有使用数据的示例库上再次执行 `db-init --sample auth-rbac`（不带 `--reset`）
- **THEN** 表结构与使用中新增或修改的数据保持不变
- **AND** 种子行数不增加、不出现主键或唯一键错误

#### Scenario: 显式重置

- **WHEN** 执行 `db-init --sample auth-rbac --reset --yes`
- **THEN** 脚本删除该示例数据库并重建，再执行完整建表与种子
- **AND** 不触碰其它示例数据库

#### Scenario: tenant 只创建空库

- **WHEN** 执行 `db-init --sample tenant`
- **THEN** 脚本创建独立的 `tenant` 示例空数据库
- **AND** 不执行任何建表或种子 SQL，重复执行不改变空库状态

### Requirement: 建表脚本只创建或更新对象，不包含删除语句

框架与示例的 `schema.sql` / 初始化 SQL MUST 使用 `CREATE TABLE IF NOT EXISTS`，视图 MUST 使用 `CREATE OR REPLACE VIEW`。初始化 SQL MUST NOT 包含 `DROP TABLE`、`DROP VIEW` 或清空业务表的语句；删除数据库只能由 `db-init --reset --yes` 执行。

#### Scenario: 重复执行建表脚本

- **WHEN** 对已建表的示例库再次执行框架 DDL 与示例 `schema.sql`
- **THEN** 所有语句成功且不改变已有表结构与其中数据
- **AND** 不出现删除表或视图的语句

#### Scenario: 视图重建不删除数据对象

- **WHEN** 再次执行包含 `view_menu_api_auth` 的 `auth-rbac` 脚本
- **THEN** 视图通过 `CREATE OR REPLACE VIEW` 更新
- **AND** 依赖该视图的表与数据保持不变

### Requirement: 种子按 seed_state 组守卫保持幂等

含种子的示例（`auth-core`、`auth-rbac`、`auth-rbac-security`）MUST 在自身库的 schema 中拥有 `seed_state` 表；`sample.sql` MUST 以种子组为单位，仅在 `seed_state` 不存在对应 `seed_key` 时执行组内 `INSERT IGNORE` / `WHERE NOT EXISTS` 插入，并在组末写入该 `seed_key`。种子 MUST 使用固定主键，重复执行不产生重复行，且中途失败后重跑能补齐缺失行。

#### Scenario: 重复执行种子不翻倍

- **WHEN** 连续两次执行同一示例的 `sample.sql`
- **THEN** 第二次执行时已记录 `seed_key` 的种子组全部跳过
- **AND** 各表行数与主键集合保持不变

#### Scenario: 追加新种子组只写新组

- **WHEN** 在已初始化的库中为 `sample.sql` 追加使用新 `seed_key` 的种子组并重新执行初始化
- **THEN** 新组数据被写入且 `seed_state` 新增对应键
- **AND** 已存在的旧种子组保持不变

#### Scenario: 种子组中途失败后可补齐

- **WHEN** 首次写入某一种子组时中途失败且 `seed_key` 尚未写入 `seed_state`
- **THEN** 修正原因后重新执行初始化可补齐该组缺失行
- **AND** 已成功写入的行不产生重复

### Requirement: 已写入种子不被覆写或复活

对 `seed_state` 已记录的种子组，重复执行初始化 MUST 跳过整组。使用方删除或修改该组的种子行后，再次执行 `db-init` MUST NOT 将删除的种子重新插入，MUST NOT 覆盖已被修改的种子字段；后续新增种子 MUST 使用新的 `seed_key`。

#### Scenario: 删除的种子不复活

- **WHEN** 使用方删除某条已写入的种子行后重新执行 `db-init`
- **THEN** 该种子行保持删除状态
- **AND** 其它示例数据与使用方数据保持不变

#### Scenario: 修改的种子不被覆盖

- **WHEN** 使用方修改某条已写入种子的字段后重新执行 `db-init`
- **THEN** 该行保持修改后的值
- **AND** 不因重新初始化恢复为种子原值

### Requirement: 快速启动与停止脚本统一编排示例进程

仓库 MUST 提供 `scripts/sample-run.sh/.cmd`、`scripts/sample-stop.sh/.cmd` 与共享库 `scripts/lib/common.sh`。`sample-run` MUST 支持全部 7 个示例，先调用 `db-init` 完成所选示例的初始化（`tenant` 只创建空库），再校验端口与 jar、启动对应示例并等待健康检查通过；MUST 支持 `--sample <name>`、`--reset --yes`、`--init-only`、`--detach`。`sample-stop` MUST 仅按本次记录的 PID 停止进程，MUST NOT 依赖端口扫描。

#### Scenario: 一键初始化并启动

- **WHEN** 执行 `sample-run --sample auth-rbac`
- **THEN** 脚本先调用对应示例的 `db-init`，再启动 `auth-rbac` 示例并等待健康检查通过
- **AND** 目标库已初始化时不清库、不重复写入种子

#### Scenario: 只初始化不启动

- **WHEN** 执行 `sample-run --sample login --init-only`
- **THEN** 脚本只完成 `login` 示例库初始化并退出
- **AND** 不要求示例 jar 已构建，不启动 Java 进程

#### Scenario: 后台启动后按 PID 停止

- **WHEN** 以 `--detach` 启动示例后执行 `sample-stop --sample <name>`
- **THEN** 脚本按本次启动记录的 PID 停止该示例进程
- **AND** 不停止其它示例或其它 Java 进程

#### Scenario: tenant 也由启动脚本启动

- **WHEN** 执行 `sample-run --sample tenant`
- **THEN** 脚本先创建空库再启动 `tenant` 示例并等待健康检查通过
- **AND** 不执行任何建表或种子 SQL

### Requirement: 测试与 SQL 校验使用真实 MySQL 测试库

仓库 MUST NOT 保留面向 H2 的 SQL 兼容性校验。数据库相关测试与初始化校验 MUST 连接本机 MySQL（默认 `127.0.0.1:3306`、`root/root`，允许被配置覆盖），按测试场景或测试类创建名称可区分的独立数据库，执行该场景所需 DDL 与种子，测试或校验结束后删除；MUST NOT 回退到 H2 或静默跳过。初始化校验 MUST 在真实 MySQL 上覆盖重复执行幂等与“已删除种子不复活”。

#### Scenario: 按场景创建隔离测试库

- **WHEN** 数据库相关测试类开始执行
- **THEN** 测试使用按模块/场景命名并带唯一后缀的独立 MySQL 数据库
- **AND** 执行该场景所需 DDL 与种子后再运行测试，结束后删除该测试库

#### Scenario: 真实 MySQL 幂等校验

- **WHEN** 执行 SQL 校验脚本
- **THEN** 在临时 MySQL 测试库中重复执行示例初始化并删除种子后再执行
- **AND** 验证可重复执行、不重复插入、删除的种子不复活，校验完成后删除临时库

### Requirement: 文档以 MySQL 脚本为唯一操作入口

示例 README、脚本说明、starter 文档与接入技能说明 MUST 以 MySQL 初始化脚本和快速启动脚本作为默认启动路径，并说明独立数据库、`sample.sql`、重复执行规则与 `--reset --yes` 的重置影响；MUST NOT 指导使用 H2 profile、H2 console、H2 文件库或旧的 SQL 兼容性脚本。

#### Scenario: 按文档可完成首次启动与重置

- **WHEN** 阅读任一纳入快速启动的示例 README 并按其命令执行
- **THEN** 文档给出的初始化、启动、验证与重置命令与仓库脚本和配置一致
- **AND** 不包含 H2 控制台、H2 数据文件或 H2 profile 的操作指引
