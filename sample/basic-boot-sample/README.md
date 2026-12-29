# basic-boot-sample

## 演示什么

基础 Web 能力的端到端示例：请求追踪与请求日志、过滤器顺序、Jackson 日期序列化、参数校验、异步线程池、Spring 生命周期监听与异常上报。使用独立 MySQL 8 示例库，端口 8080。

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample basic                 # 幂等初始化 kf_sample_basic 并启动
bash scripts/sample-run.sh --sample basic --reset --yes   # 清空重建后启动
bash scripts/sample-stop.sh --sample basic                # 停止
# Windows: scripts\sample-run.cmd --sample basic
```

数据库默认 `127.0.0.1:3306/root/root`、库名 `kf_sample_basic`（配置在 `sample/config.properties`）。初始化只执行 [relation/basic-support/basic-support.sql](../../relation/basic-support/basic-support.sql)（`CREATE TABLE IF NOT EXISTS`，含 `sys_request_log` 等表），应用启动期不执行任何 SQL。示例开启了 `cu.request.persistent.database=true`，请求日志元数据会落入 `sys_request_log`（不含请求头、query 参数与请求体）。从旧版本升级时按 [basic-support](../../basic-support/README.md#已有库与旧日志清理) 清理历史数据与旧日志文件。

> 示例默认打开了请求日志落库与方糖推送。没有真实方糖 SendKey 时，推送会失败但只记 WARN；不需要时把 `cu.notify.fang-tang.enabled` 与 `cu.request.message.fang-tang` 改为 `false`。

## 打开什么

| 请求 | 用途 |
| --- | --- |
| `GET /filter/hello` | 验证 early filter 顺序与统一响应 |
| `GET /jackson/paramSerializer` | 日期序列化 |
| `GET /jackson/paramSerializer2` / `paramSerializer3` | 其他日期格式 |
| `GET /jackson/deSerializerDate` | 日期反序列化 |
| `POST /validated/hello` | 参数校验失败时的统一异常响应 |

## 验证清单

```bash
curl http://localhost:8080/filter/hello
curl http://localhost:8080/jackson/paramSerializer
curl -X POST http://localhost:8080/validated/hello \
  -H "Content-Type: application/json" -d '{}'
```

- 每个响应都是 `Result` 结构，成功 `code=200`。
- 校验失败返回统一失败结构，消息里带字段名。
- 用 MySQL 客户端查看 `kf_sample_basic.sys_request_log`，能看到本次请求的记录（`cu.request.persistent.database=true`）。
- 响应体里带 `traceId`；请求头传 `traceId: abc` 时沿用该值。

## 不覆盖什么

- 不演示 RBAC、登录、文件存储和多租户；这些各有独立示例。
- 方糖推送需要真实 SendKey，示例只验证“开关与监听器在线”，不保证消息送达。
- 异步线程池参数是硬编码的，示例不提供调参入口。
- SQL 初始化幂等由 `scripts/check-sql-mysql.sh` 在本机 MySQL 上校验。

## 相关文档

- [basic-spring-boot-starter](../../boot/basic-spring-boot-starter/README.md)
- [basic](../../basic/README.md)
- [basic-support](../../basic-support/README.md)
- [项目根 README](../../README.md)
