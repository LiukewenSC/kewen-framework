# Tasks

## 1. basic 采集层去掉敏感内容

- [x] 1.1 精简 `RequestLogger`：移除 `headers`、`params`、`body` 字段及其 getter/setter、`equals`/`hashCode`/`toString` 中的对应内容，仅保留 `traceId`、`ip`、`url`、`method`、`execMillisecond`。验证：`mvn -pl basic test` 通过，且 `basic` 模块内不再引用被删字段。
- [x] 1.2 改造 `RequestLoggerFilter`：只采集元数据，删除 `parseHeaders`、`parsParams`、`parseBody`，本地 INFO 日志只输出 IP、方法、路径等元数据；删除不再使用的 `BodyHttpServletRequest`。验证：新增/调整单元测试断言携带 Authorization 头、query 参数与 JSON body 的请求产生的事件与日志不包含敏感值，且业务处理器仍能读取原始请求体。
- [x] 1.3 确认 `RequestLoggerEvent` 只携带精简后的 `RequestLogger`，过滤器中不再有任何 body/header/param 解析路径。验证：`mvn -pl basic test` 通过，`rg -n "parseHeaders|parsParams|parseBody|BodyHttpServletRequest|getHeaders\\(|getParams\\(|getBody\\(" basic/src/main` 无输出。

## 2. basic-support 通知与落库只保留元数据

- [x] 2.1 改造 `RequestLogFangTangMessageListener`：正文只渲染 IP、方法、路径、traceId、耗时，移除 headers/params/body 分节与 `MarkdownUtil` 中对应循环；保留按 IP 去重与发送失败吞异常行为。验证：`mvn -pl basic-support -am test` 通过，测试断言消息含元数据且不含敏感请求内容，同一 IP 窗口内不重复推送。
- [x] 2.2 改造 `RequestLogDatabasePersistentListener` 与 `SysRequestLog`：移除 `params`、`body` 赋值与实体字段，仅写方法、耗时、IP、`api_path`、traceId 等统计元数据；DEBUG 日志只序列化精简后的对象。验证：`mvn -pl basic-support -am test` 通过，新增/调整测试断言落库对象不携带 params/body。
- [x] 2.3 更新 `relation/basic-support/basic-support.sql` 中 `sys_request_log` 建表语句，移除 `params`、`body` 列，并同步调整相关 SQL 说明。验证：`sys_request_log` 定义中不再出现 `params`/`body`，仓库既有 SQL 兼容性校验（如 `scripts/check-sql-compat.sh`）通过。

## 3. 测试与文档同步

- [x] 3.1 更新 `basic-support` 中受 `RequestLogger` 字段变更影响的测试（如 `MdKillerTest`），保留对 `MarkdownUtil` 构建能力的覆盖并改为元数据输入。验证：`mvn -pl basic-support -am test` 通过。
- [x] 3.2 更新文档中关于请求日志与方糖正文的描述：`basic/README.md`、`basic-support/README.md`、`boot/basic-spring-boot-starter/README.md`、`sample/basic-boot-sample/README.md`、`docs/application.yml`，并补充已有库/旧日志文件的清理说明（部署后清理历史数据与旧日志、删除废弃列）。验证：文档中不再宣称请求日志打印或落库 headers/params/body，且迁移清理步骤可照着执行。

## 4. 集成验证

- [x] 4.1 运行受影响模块测试与全量构建：`mvn -pl basic,basic-support,boot/basic-spring-boot-starter -am test`（或项目既有等价命令）。验证：测试全部通过，编译无残留引用错误。
- [x] 4.2 端到端核对请求日志链路：构造带 Authorization 头、query `token` 与 JSON body `password` 的请求，检查本地日志、`RequestLoggerEvent`、方糖消息正文与 `sys_request_log` 均只含元数据。验证：四个出口均查不到请求头、query 参数或 body 原始值。

## Workflow follow-up

- 在评审通过并完成实现后归档此变更。
