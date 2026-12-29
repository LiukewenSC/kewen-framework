# Design

## Context

当前请求链路中，`RequestLoggerFilter` 在进入业务链之前解析全部请求头、query 参数与 JSON body，组装成 `RequestLogger` 后：

- 在 INFO 日志中打印 params 与 body；
- 发布 `RequestLoggerEvent`，被 `basic-support` 的数据库监听器与方糖监听器消费；
- 数据库监听器把 params 与 body 写入 `sys_request_log`；
- 方糖监听器把完整 headers、params 与 body 渲染成 Markdown 发往第三方；
- 两个监听器的 DEBUG 日志还会用 JSON 序列化整个 `RequestLogger`。

本次不做审计与通用脱敏框架，目标是在采集源头切断敏感内容进入任何出口。行为契约见 `specs/observability/request-logging/spec.md`。

## Goals / Non-Goals

**Goals:**

- 请求日志只采集和传递元数据，敏感请求内容不进入日志对象、事件、本地日志、方糖与数据库。
- 保留现有本地请求日志、方糖通知开关与 IP 去重、访问统计接口的可用性。
- 移除因此不再需要的请求体包装与相关代码路径。

**Non-Goals:**

- 不做可配置脱敏规则、掩码器或日志打印字段开关。
- 不重构为审计表，不引入保留期清理任务、分区或独立数据源。
- 不修复 `visitStatistic` 中 `user_id` 无采集来源导致用户数统计不准的问题。
- 不自动删除已有数据库中的历史记录或磁盘上的旧日志文件。

## Decisions

### D1 在采集源头去掉敏感字段，而不是先采集再脱敏

`RequestLogger` 只保留 `traceId`、`ip`、`url`、`method`、`execMillisecond`，移除 `headers`、`params`、`body`，`RequestLoggerFilter` 删除对应的解析方法。

理由：审计需求暂缓后，框架内没有任何功能需要请求头、query 参数或 body。少采集能从根上消除泄露面，也不需要维护敏感键列表、掩码规则和配置项。备选方案（采集后用脱敏器统一清洗）需要额外规则与失败兜底，且在审计需求明确后大概率还要重新设计，当前投入不划算。

### D2 删除 `BodyHttpServletRequest`，业务链路直接使用原始请求

`RequestLoggerFilter` 不再读取 JSON body 后重新包装请求，而是原样把容器请求交给下游。`BodyHttpServletRequest` 在全仓只有该过滤器使用，一并删除。

理由：包装类原本只为让过滤器读一次 body 后业务还能再读。过滤器不再读 body 后，原始输入流对下游本来就是完整可读的，包装不再有存在价值；同时省掉每个 JSON 请求整包读入内存与重建输入流的开销。

代价：如果宿主代码曾直接依赖 `BodyHttpServletRequest` 或依赖该过滤器提供“JSON body 可重复读取”的副作用，需要自行缓存请求体。这属于 `RequestLogger` 被标记为 BREAKING 的一部分。

### D3 本地日志与方糖只保留元数据

- 本地请求日志保留一行 INFO，只输出 IP、方法、路径（traceId 由既有日志格式输出，耗时在请求结束后可取）。不再打印 params/body。
- 两个监听器的 DEBUG 日志可以继续序列化 `RequestLogger`，因为对象本身只剩元数据，不会恢复敏感内容。
- 方糖消息标题与去重逻辑不变，正文改为只渲染 IP、方法、路径、traceId、耗时五个字段，不再遍历 headers 或读取 params/body。

理由：方糖是第三方外发通道，已确认只需要元数据；本地日志按 A 方案保留，但只允许元数据落盘。

### D4 落库保留统计用途，只写元数据

`RequestLogDatabasePersistentListener` 继续监听事件，保留统计需要的字段（IP、方法、路径、耗时、traceId、创建时间），删除 `params`/`body` 的赋值。`SysRequestLog` 实体与 `relation/basic-support/basic-support.sql` 在建表语句中移除 `params`、`body` 两列。

备选方案是直接关闭或删除数据库监听器：但 `/request/visitStatistic` 仍依赖 `sys_request_log` 的数据，因此本次只做字段裁剪。统计的聚合方式与表索引优化留待审计方案统一考虑。

### D5 不新增配置项

过滤、方糖、落库的新行为直接生效，不提供“是否打印 params/body”或“是否脱敏”的开关。既有开关 `cu.request.persistent.database`、`cu.request.message.fang-tang`、`cu.notify.fang-tang.enabled` 语义与默认值不变。

## Risks / Trade-offs

- [排障时看不到请求参数与 body] → 本地日志、方糖与落库都保留了 traceId 与请求路径，可据此关联业务日志与调用链；确有需要时由业务代码自行记录已脱敏的摘要，不应由过滤器默认收集。
- [移除 `RequestLogger` 字段是破坏性 API 变更] → 仓库内引用点（两个监听器、`MdKillerTest`、README、配置参考）全部同步修改；外部扩展在编译期就会暴露不兼容，避免静默运行到缺失字段。
- [历史敏感数据仍然存在] → 迁移计划中明确部署后清理旧表数据、旧日志文件与废弃列；代码上线本身不清理历史数据。
- [IP 仍被本地日志、方糖与数据库持久化] → 这是本次确认的口径：IP 属于统计与通知所需元数据；若后续合规口径将 IP 也列为禁止持久化内容，需要连同统计与方糖去重一起调整。
- [`visitStatistic` 的用户数统计仍不准确] → 已在 Non-Goals 中显式排除，避免本次改动被误认为顺手修复；后续审计/统计方案统一处理。

## Migration Plan

采用“先止血、后清历史”的两步走，避免不可逆操作影响回滚：

1. 发布新版本：新代码不再采集、打印或写入敏感字段；新建数据库由更新后的 `basic-support.sql` 直接得到无 `params`/`body` 的 `sys_request_log`。
2. 对已有数据库：发布后先确认新代码运行正常且没有回滚计划，再按运维流程清理 `sys_request_log` 中的历史记录（按业务要求 `TRUNCATE` 或分批删除），随后执行 `ALTER TABLE sys_request_log DROP COLUMN params, DROP COLUMN body;`。
3. 清理各主机上旧日志文件：按既有滚动策略等待自然淘汰，或主动轮转删除历史文件。
4. 回滚策略：回滚代码只需恢复旧版本；若尚未执行步骤 2 的删列，旧版本可继续写入被忽略的旧列，库结构兼容。已执行删列后如需回滚旧版本，需要先加回 `params`/`body` 列。

## Open Questions

无。
