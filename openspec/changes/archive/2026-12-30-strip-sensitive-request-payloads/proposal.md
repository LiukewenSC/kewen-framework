# Proposal

## Why

`RequestLoggerFilter` 当前会解析并按 INFO 打印请求的 headers、params 与 body，还通过 `RequestLoggerEvent` 把原始请求内容交给落库与方糖监听器。这会让 Authorization/Cookie、密码、Token、业务参数与请求体进入本地日志文件、业务数据库和第三方方糖服务，存在敏感信息泄露风险。审计能力暂缓建设，先用最小改动止血：敏感内容不采集、不打印、不持久化。

## What Changes

- `RequestLoggerFilter` 只采集请求元数据（traceId、IP、method、url、耗时），不再解析或打印 headers、params、body，也不再包装 `BodyHttpServletRequest`。
- **BREAKING** `RequestLogger` 移除 `headers`、`params`、`body` 字段，事件只携带元数据；`BodyHttpServletRequest` 一并删除。
- 本地请求日志保留，但只输出元数据，不再出现任何请求头、参数或请求体内容。
- `RequestLogFangTangMessageListener` 的方糖消息只推送元数据（IP、method、url、traceId、耗时），不再渲染 headers、params、body；按 IP 去重逻辑不变。
- `RequestLogDatabasePersistentListener` 只写统计所需的元数据，不再写入 `params`、`body`；`sys_request_log` 实体与新建库 DDL 同步去掉 `params`、`body` 列。统计接口继续使用元数据。
- 同步更新受影响测试与文档；不新增配置项，不提供脱敏开关。
- 不做通用脱敏框架、审计表重构与保留期方案；已写入的旧数据库记录与旧日志文件由部署方按运维流程清理。

## Capabilities

### New Capabilities

- `observability/request-logging`: 约束请求日志采集、本地输出、方糖推送与数据库持久化只包含元数据，敏感请求内容不得进入日志对象、事件或任何出口。

### Modified Capabilities

无。

## Impact

- 代码：`basic` 的 `RequestLoggerFilter`、`RequestLogger`、`RequestLoggerEvent`、`BodyHttpServletRequest`；`basic-support` 的 `RequestLogDatabasePersistentListener`、`RequestLogFangTangMessageListener`、`SysRequestLog` 及相关测试。
- 数据：`relation/basic-support/basic-support.sql` 中 `sys_request_log` 去掉 `params`、`body` 列；已有库需手工清理历史列与数据。
- 文档：`basic/README.md`、`basic-support/README.md`、`boot/basic-spring-boot-starter/README.md`、`sample/basic-boot-sample/README.md`、`docs/application.yml` 等涉及请求日志字段或方糖正文的描述同步调整。
- 运行时行为：`RequestLoggerEvent` 不再携带请求内容；依赖原字段的外部扩展需改为自行采集或停止使用。
