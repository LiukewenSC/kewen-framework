# observability/request-logging Specification

## Purpose

约束请求日志在采集、本地输出、方糖推送与数据库持久化中只使用请求元数据，确保请求头、查询参数与请求体不会进入任何日志对象、事件或持久化出口。

## Requirements

### Requirement: 请求日志只采集元数据

请求日志的采集对象与发布事件 SHALL 只包含 traceId、客户端 IP、HTTP 方法、请求路径与执行耗时；请求头、查询参数与请求体 MUST NOT 进入请求日志对象或事件，业务处理链路的原始请求体读取 MUST NOT 受影响。

#### Scenario: 携带敏感内容的请求不进入日志对象

- **WHEN** 一个带有 Authorization 请求头、query 参数 `token` 与 JSON body 中 `password` 字段的请求被处理
- **THEN** 产生的请求日志对象与请求事件只包含 traceId、IP、方法、路径与耗时
- **AND** 其中不包含 Authorization 头、query 参数或 body 的原始内容

#### Scenario: 业务链路仍可读取原始请求体

- **WHEN** 携带 JSON body 的请求经过请求日志过滤器进入业务处理
- **THEN** 业务处理器读取到的请求体与客户端发送的原始内容一致

### Requirement: 本地请求日志不输出请求内容

请求日志组件在任意日志级别 SHALL 只输出元数据（IP、方法、路径、traceId、耗时），MUST NOT 打印请求头、查询参数或请求体内容。

#### Scenario: 本地请求日志只包含元数据

- **WHEN** 一个请求被处理并产生本地请求日志
- **THEN** 日志行只包含 IP、方法、路径、traceId 与耗时等元数据
- **AND** 日志行中不出现请求头、查询参数或请求体的值

#### Scenario: 开启调试日志不泄露请求内容

- **WHEN** 日志级别调整为 DEBUG 且请求经过日志采集与通知监听组件
- **THEN** 调试日志中也不出现请求头、查询参数或请求体的值

### Requirement: 方糖通知只推送元数据

方糖通知 SHALL 只包含 IP、HTTP 方法、请求路径、traceId 与执行耗时这些元数据，MUST NOT 包含请求头、查询参数或请求体；同一 IP 在既有去重窗口内仍不重复推送。

#### Scenario: 新 IP 请求推送元数据

- **WHEN** 一个新 IP 的请求事件触发方糖通知
- **THEN** 推送的消息正文只渲染 IP、方法、路径、traceId 与耗时
- **AND** 消息中不包含任何请求头、查询参数或请求体内容

#### Scenario: 同一 IP 重复请求不重复推送

- **WHEN** 同一 IP 在去重缓存有效期内再次产生请求事件
- **THEN** 不发送新的方糖通知

### Requirement: 请求日志落库不持久化请求内容

启用请求日志落库时，系统 SHALL 只写入统计所需元数据（方法、路径、耗时、IP、traceId 与创建时间），MUST NOT 写入查询参数与请求体；新建数据库的请求日志表不包含 params、body 列，统计查询仍基于元数据正常工作。

#### Scenario: 落库记录不包含请求内容

- **WHEN** 启用数据库持久化并处理一个包含 query 参数与 JSON body 的请求
- **THEN** 写入的请求日志记录只包含方法、路径、耗时、IP、traceId 与创建时间
- **AND** 请求的 query 参数与请求体不会被写入数据库

#### Scenario: 访问统计继续可用

- **WHEN** 调用访问统计接口查询日期区间
- **THEN** 接口仍按天返回基于请求日志元数据计算的访问统计结果
