# build/lombok-free-codebase Specification

## Purpose

约束框架自身不再依赖 Lombok，纯数据模型采用 Java record 表达，而持久化实体、权限对象、安全主体、配置属性与核心公共模型保持普通类并维持既有对外契约兼容。

## Requirements

### Requirement: 框架模块不依赖 Lombok

框架及示例模块 MUST NOT 在 POM 中声明 Lombok，MUST NOT 在源码中 import 或使用 Lombok 注解；全仓构建与测试 SHALL 在不含 Lombok 的编译类路径下完成，对外模块 MUST NOT 传递导出 Lombok 依赖。

#### Scenario: 扫描全仓无 Lombok 残留
- **WHEN** 检查仓库内所有模块的 POM 与 Java 源文件
- **THEN** 不存在 `org.projectlombok:lombok` 依赖声明、`import lombok.*` 或 Lombok 注解

#### Scenario: 下游不再被传递 Lombok
- **WHEN** 外部项目只依赖框架模块的对外坐标
- **THEN** 其编译类路径不会因框架模块而出现 Lombok

#### Scenario: 无 Lombok 完成构建
- **WHEN** 执行全仓构建与测试
- **THEN** 构建与测试成功且编译类路径不含 Lombok

### Requirement: 纯数据模型使用 record

无继承层级且创建后不再变更的请求/响应/值对象/BO 等纯数据模型 SHALL 使用 Java record 表达；其对外 JSON 字段名、字段类型与嵌套结构 MUST 与改造前兼容。

#### Scenario: 纯请求与响应模型为 record
- **WHEN** 检查目标纯数据模型的声明
- **THEN** 模型声明为 record，且序列化后的 JSON 字段集合与改造前一致

#### Scenario: record 模型可完成绑定与校验
- **WHEN** 客户端以 JSON 请求体提交到接收 record 请求模型的接口
- **THEN** 合法请求正常绑定，非法请求按既有 HTTP 400 与校验消息契约返回

### Requirement: 不适用 record 的模型保持普通类

持久化实体及其行映射模型、权限对象体系、安全认证主体、配置属性类，以及核心公共响应、分页与 ID 请求模型 SHALL 保持普通类，并由手写访问器提供与改造前等价的公开方法签名与行为。

#### Scenario: 持久化实体可正常读写
- **WHEN** MyBatis-Plus 或 MyBatis 读写保持普通类的实体，或调用方使用链式 setter
- **THEN** 字段映射、无参构造、链式返回与持久化行为保持正常

#### Scenario: 敏感字段不进入 toString
- **WHEN** 输出用户凭证或安全认证主体的字符串表示
- **THEN** 密码与 token 等敏感字段被排除，原有敏感字段测试通过

#### Scenario: 核心公共模型签名兼容
- **WHEN** 下游代码继续调用核心响应、分页与 ID 请求模型的原有 getter/setter
- **THEN** 方法签名与行为保持兼容，统一响应信封、traceId 与 errorType 输出契约不变

### Requirement: 代码生成产物不依赖 Lombok

代码生成器 SHALL 关闭 Lombok 模式，生成的实体 MUST NOT 包含 Lombok import 或注解，并 SHALL 输出手写 getter/setter、链式 setter 与 toString。

#### Scenario: 生成实体无 Lombok
- **WHEN** 运行代码生成器生成实体
- **THEN** 产物不含 `lombok` 字样与注解，且无需 Lombok 即可编译

#### Scenario: 生成实体保留链式访问器
- **WHEN** 使用生成的实体并调用链式 setter
- **THEN** setter 返回当前实体实例，toString 包含字段信息

### Requirement: 既有对外契约保持不变

去除 Lombok 与数据模型 record 化 MUST NOT 改变既有 HTTP 路径、JSON 响应形状、日期格式、错误分类、参数校验消息与 traceId 行为，既有契约测试 SHALL 继续通过。

#### Scenario: 既有契约测试通过
- **WHEN** 运行全仓契约与接口测试
- **THEN** 全部通过且成功/失败响应信封形状与字段保持不变

### Requirement: Lombok 回归可被自动检出

仓库 SHALL 提供可重复执行的校验，发现模块 POM、Java 源码或代码生成模板重新引入 Lombok 依赖、import、注解或输出时失败并指出违规位置。

#### Scenario: 重新引入 Lombok 被检出
- **WHEN** 任一模块 POM、Java 源文件或生成模板重新出现 Lombok 依赖、import、注解或输出
- **THEN** 校验失败并报告违规文件或位置
