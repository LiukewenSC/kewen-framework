# tenant-boot-sample

## 演示什么

`tenant-spring-boot-starter` 的租户上下文：从请求头 `tenantId` 读取租户 ID，写入 `TenantContext`，业务代码在同一线程内读取。使用独立 MySQL 8 空库（不建任何表），端口 8080。

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample tenant                 # 自动创建空库 kf_sample_tenant 并启动（不建表）
bash scripts/sample-run.sh --sample tenant --reset --yes   # 删除并重建空库后启动
bash scripts/sample-stop.sh --sample tenant                # 停止
# Windows: scripts\sample-run.cmd --sample tenant
```

数据库默认 `127.0.0.1:3306/root/root`、库名 `kf_sample_tenant`（配置在 `sample/config.properties`）。`scripts/db-init.sh --sample tenant` 只创建空数据库，不执行任何建表或种子 SQL；应用启动期也不执行 SQL。

`basic-spring-boot-starter` 传递了 MyBatis-Plus 与 DataSource 要求，所以即使本示例不访问任何表，也需要连接到这个空 MySQL 库才能启动。

## 打开什么

| 请求 | 用途 |
| --- | --- |
| `GET /hello` | 返回 `hello - <tenantId>`，tenantId 来自 `TenantContext` |

## 验证清单

```bash
curl -H "tenantId: 123" http://localhost:8080/hello
# hello - 123

curl http://localhost:8080/hello
# hello - null
```

- 请求头名固定为 `tenantId`，值按 `Long` 解析。
- 请求头为空时不设置上下文，业务侧读到 `null`。
- 请求头不是数字时会抛 `NumberFormatException`，按 500 处理。

## 不覆盖什么

- 不做 SQL 级数据隔离，也不自动改写 SQL；本 starter 只维护上下文与 Feign 头。
- 示例没有 Feign 客户端，Feign 透传分支未演示。
- 不演示异步线程的租户传播；实现使用 `InheritableThreadLocal`，创建子线程时会继承当时的值。
- 本示例没有任何数据表，也不需要建表脚本；但仍需要一个可连接的 MySQL 空库来满足 starter 的 DataSource 前提。

## 相关文档

- [tenant-spring-boot-starter](../../boot/tenant-spring-boot-starter/README.md)
- [basic-spring-boot-starter](../../boot/basic-spring-boot-starter/README.md)
- [项目根 README](../../README.md)
