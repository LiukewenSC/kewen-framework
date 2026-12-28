# 移除 Lombok 与纯数据模型 record 化说明

| 项目 | 内容 |
| --- | --- |
| 变更名称 | `remove-lombok-use-records` |
| 日期 | 2026-12-28 |
| 影响级别 | **BREAKING**（传递依赖与公共纯数据模型访问方式变化） |

## 一、摘要

- 框架模块、示例模块、测试与代码生成器不再使用 Lombok：所有构造器注入、访问器、SLF4J logger、`equals`/`hashCode` 与 `toString` 均为手写实现。
- 无继承、无持久化映射、创建后不再变更的纯数据模型改为 Java record，包括请求/响应模型、VO、BO、示例请求类与部分内部值对象。
- 持久化实体、权限对象体系、安全认证主体、配置属性类，以及核心公共模型（统一响应信封、分页与 ID 请求模型）保持普通类，并手写与改造前签名一致的访问器。
- 代码生成器默认关闭 Lombok 模式，`entity.java.vm` 固定生成手写 getter/setter、链式 setter 与 `toString`。
- 统一响应信封、`traceId`、`errorType` 输出、日期格式、校验消息与既有 JSON 字段契约保持不变。

## 二、升级注意（BREAKING）

1. **框架不再传递 Lombok**
   - `basic`、`auth-core` 不再声明 Lombok，此前依赖框架传递得到 Lombok 的下游项目需要在自己的 POM 中显式声明 `org.projectlombok:lombok`。
   - 框架仍导入 Spring Boot BOM，因此 Lombok 版本仍可由该 BOM 管理，但框架自身不再使用或导出它。
2. **公共纯数据模型改为 record**
   - 请求、响应、VO、BO 与示例模型不再提供 `getX`/`setX`/无参构造器；直接构造或读取这些模型的下游代码需改用 record 构造器与访问器（如 `getName()` 改为 `name()`）。
   - JSON 字段名、字段类型、嵌套结构与接口路径不变；统一响应信封、分页模型与 ID 请求模型保留原类与访问器签名。

## 三、兼容性说明

- MyBatis-Plus 实体与示例 MyBatis 行实体保留无参构造、字段映射与链式 setter，`SysUserCredential.password`、`SecurityUser.password`/`token` 仍不进入 `toString`。
- 权限对象子类保留原有 `equals`/`hashCode`（含 `callSuper` 语义）与无参构造要求。
- 配置属性类保留默认值与嵌套结构，Spring 配置绑定与 `spring-configuration-metadata.json` 行为不变。
- 仓库提供 `scripts/check-no-lombok.sh` 作为回归检查，防止 POM、Java 源码、模板或 README 重新引入 Lombok。
