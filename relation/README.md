# relation

本目录存放框架产品自身需要创建的表结构 SQL 资产，按所属模块分目录。示例业务表与示例种子不在这里，分别在 `sample/<module>/sql/schema.sql` 与 `sample/<module>/sql/sample.sql`。

## 脚本清单

| 脚本 | 归属模块 | 用途 |
| --- | --- | --- |
| [dict/dict.sql](dict/dict.sql) | `dict` | 数据字典 2 张表：`sys_dict_define`、`sys_dict_value` |
| [auth-rbac/auth-rbac.sql](auth-rbac/auth-rbac.sql) | `auth-rbac` | 权限体系 10 张表及 `view_menu_api_auth` 视图 |
| [basic-support/basic-support.sql](basic-support/basic-support.sql) | `basic-support` | 文件存储 3 张表与请求日志表 `sys_request_log` |
| [login-security/spring-session-mysql.sql](login-security/spring-session-mysql.sql) | `login-security` | Spring Session JDBC 的会话表 |

全部脚本只面向 MySQL 8，使用 `CREATE TABLE IF NOT EXISTS` 与 `CREATE OR REPLACE VIEW`，可以重复执行，不会删除已有表或数据。

## 执行顺序

SQL 由仓库根目录的 `scripts/db-init.sh --sample <name>` 按示例数据库自动执行，不需要手工拼接：

```text
auth-core:           示例 sql/schema.sql -> sql/sample.sql
auth-rbac:           relation/dict -> relation/auth-rbac -> 示例 sql/schema.sql -> sql/sample.sql
auth-rbac-security:  relation/dict -> relation/auth-rbac -> relation/login-security -> 示例 sql/schema.sql -> sql/sample.sql
dict:                relation/dict
basic:               relation/basic-support
storage:             relation/basic-support
login:               relation/login-security
```

- `tenant` 示例只需要一个空 MySQL 数据库（不建表、不执行任何 SQL 脚本），由 `db-init --sample tenant` 创建空库。
- 其余 7 个示例各自使用独立 MySQL 数据库，数据库名称配置在 `sample/config.properties`；`auth-rbac` 与 `auth-rbac-security` 同时需要 `relation/dict/dict.sql` 与 `relation/auth-rbac/auth-rbac.sql`。
- 应用启动期不执行任何 SQL。会话表的唯一创建者是 `relation/login-security/spring-session-mysql.sql`，使用 JDBC 会话的示例固定配置 `spring.session.jdbc.initialize-schema: never`。
- 要清空并重建某个示例库，执行 `scripts/db-init.sh --sample <name> --reset --yes`；脚本的 SQL 本身不包含 `DROP TABLE` / `DROP VIEW`。

## 幂等种子约定

含种子的示例（`auth-core`、`auth-rbac`、`auth-rbac-security`）在自己的 `schema.sql` 中建 `seed_state` 表，`sample.sql` 以种子组为单位：

- 组内语句以 `INSERT IGNORE` + `WHERE NOT EXISTS (SELECT 1 FROM seed_state WHERE seed_key = ...)` 执行；
- 组末写入 `seed_state` 的 `seed_key`；
- 重复执行时整组跳过，不重复插入，不覆盖人工修改，也不复活人工删除的种子行；
- 新增种子追加新的 `seed_key` 组，不改动已发布组。

## 校验脚本

```bash
bash scripts/check-sql-mysql.sh
```

脚本在本机 MySQL（默认 `127.0.0.1:3306` / `root/root`）的临时库 `kf_check_*` 上校验 7 个带 SQL 示例的建表、重复执行幂等与删除种子不复活，结束后清理临时库。

## 相关文档

- [项目根 README](../README.md)
- [脚本说明](../scripts/README.md)
- [dict 模块](../dict/dict-core/README.md)
- [auth-rbac 模块](../auth/auth-rbac/README.md)
- [basic-support 模块](../basic-support/README.md)
- [login-security starter](../boot/login-security-spring-boot-starter/README.md)
