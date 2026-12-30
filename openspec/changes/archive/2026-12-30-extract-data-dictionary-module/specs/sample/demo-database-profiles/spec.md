# Spec Delta

## MODIFIED Requirements

### Requirement: 每个需要数据库的示例拥有独立数据库

需要数据表的 7 个示例（`auth-core`、`auth-rbac`、`auth-rbac-security`、`dict`、`basic`、`login`、`storage`）MUST 各自使用独立数据库，MUST NOT 在同一数据库中共享种子或依赖其它示例先写入的数据；`basic` MUST 继续将其请求日志写入本示例库的 `sys_request_log`。`tenant` 不建表，但也 MUST 使用独立空库并纳入初始化与快速启动脚本。每个示例的数据库名称 MUST 可在统一配置中调整。

#### Scenario: 初始化一个示例不影响其它示例

- **WHEN** 执行 `db-init --sample auth-rbac --reset --yes`
- **THEN** 只删除并重建 `auth-rbac` 对应的数据库
- **AND** 其它示例的数据库与数据保持不变

#### Scenario: 共享框架表的示例仍互相隔离

- **WHEN** `auth-rbac` 与 `auth-rbac-security` 各自初始化并写入同名的 `sys_*` 种子数据
- **THEN** 两个示例分别在自己的数据库中执行同一份 `auth-rbac` 框架 DDL
- **AND** 一方的种子增删改不影响另一方

#### Scenario: 独立字典示例只初始化字典表

- **WHEN** 执行 `db-init --sample dict`
- **THEN** 只在 `dict` 独立数据库中执行 `relation/dict/dict.sql`，创建 `sys_dict_define` 与 `sys_dict_value`
- **AND** 不执行任何 `relation/auth-rbac` 或登录会话脚本，不共享其它示例的数据

### Requirement: 快速启动与停止脚本统一编排示例进程

仓库 MUST 提供 `scripts/sample-run.sh/.cmd`、`scripts/sample-stop.sh/.cmd` 与共享库 `scripts/lib/common.sh`。`sample-run` MUST 支持全部 8 个示例，先调用 `db-init` 完成所选示例的初始化（`tenant` 只创建空库），再校验端口与 jar、启动对应示例并等待健康检查通过；MUST 支持 `--sample <name>`、`--reset --yes`、`--init-only`、`--detach`。`sample-stop` MUST 仅按本次记录的 PID 停止进程，MUST NOT 依赖端口扫描。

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

#### Scenario: 独立字典示例纳入快速启动

- **WHEN** 执行 `sample-run --sample dict`
- **THEN** 脚本先初始化 `dict` 对应的独立数据库，再启动独立字典示例并等待健康检查通过
- **AND** 该示例使用 8084 端口且不启动或依赖任何 auth 模块

## ADDED Requirements

### Requirement: 独立字典示例不依赖认证模块

仓库 MUST 提供 `sample/dict-boot-sample`，其依赖 MUST 仅包含 `basic-spring-boot-starter`、`dict-spring-boot-starter` 与 MySQL 驱动，MUST NOT 依赖任何 `auth-*` 模块。示例 MUST 自行声明演示用 Controller 调用 `DictDefineService` 与 `DictValueService`，并 MUST 在 README 中说明独立数据库、`relation/dict/dict.sql` 初始化、`--reset --yes` 影响及 starter 不自动注册管理端点的行为。

#### Scenario: 独立字典示例依赖树不含 auth 模块

- **WHEN** 检查 `sample/dict-boot-sample` 的编译与运行时依赖树
- **THEN** 不存在任何 `com.cu.framework.auth` 坐标
- **AND** 示例只依赖 `basic`、`dict` 与 MySQL 驱动

#### Scenario: 独立字典示例通过自有接口完成读写

- **WHEN** 启动 `sample/dict-boot-sample` 后调用其 `/dict-demo/definitions` 与 `/dict-demo/values/{type}/{targetId}` 接口
- **THEN** 可新增开放类型定义、保存并读取字典值
- **AND** 不要求登录上下文、菜单权限或任何 RBAC 表
