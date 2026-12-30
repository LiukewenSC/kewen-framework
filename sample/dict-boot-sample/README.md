# dict-boot-sample

## 这是什么

独立数据字典能力的示例：只依赖 `basic-spring-boot-starter` 与 `dict-spring-boot-starter`（以及 MySQL 驱动），**不引入任何 auth / RBAC 模块**。示例自己声明 `/dict-demo/**` 接口演示定义管理与值读写；`dict-spring-boot-starter` 本身不注册任何管理 Controller。

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample dict                 # 幂等初始化 MySQL 库并启动，端口 8084
bash scripts/sample-run.sh --sample dict --reset --yes   # 清空重建示例库后启动
bash scripts/sample-stop.sh --sample dict                # 停止
# Windows: scripts\sample-run.cmd --sample dict
```

- 独立数据库默认 `kf_sample_dict`（配置在 `sample/config.properties`），初始化只执行 [relation/dict/dict.sql](../../relation/dict/dict.sql)，不执行 `relation/auth-rbac/auth-rbac.sql`。
- 端口 **8084**；应用启动期不执行任何 SQL。
- 示例自带 `cu.crypto.text-cipher-key` 演示存储加密；生产环境请替换为安全密钥配置。
- 可执行 `mvn -q -pl sample/dict-boot-sample -am dependency:tree | rg "auth"` 验证依赖树中没有任何 auth 模块。

## 演示接口

以下接口由示例自己的 `DictDemoController` 声明，不是 starter 自动注册的管理端点：

| 方法与路径 | 作用 |
| --- | --- |
| `GET /dict-demo/definitions?type=ORDER` | 查询字典定义（可按类型过滤，不返回值） |
| `POST /dict-demo/definitions` | 新增字典定义 |
| `POST /dict-demo/definitions/delete` | 删除字典定义（同时清理其值） |
| `POST /dict-demo/values/{type}/{targetId}` | 全量替换目标对象在指定类型下的字典值 |
| `GET /dict-demo/values/{type}/{targetId}?codes=channel` | 读取目标对象的有效字典值（可按编码过滤） |

### 示例请求

```bash
# 1. 新增 ORDER 类型字典定义（无需登记类型）
curl -X POST http://localhost:8084/dict-demo/definitions \
  -H "Content-Type: application/json" \
  -d '{"type":"ORDER","code":"channel","name":"订单渠道","valueType":"TEXT","maxLength":32}'

# 2. 为订单 1001 保存字典值
curl -X POST http://localhost:8084/dict-demo/values/ORDER/1001 \
  -H "Content-Type: application/json" \
  -d '{"channel":"ONLINE"}'

# 3. 读取订单 1001 的有效值
curl "http://localhost:8084/dict-demo/values/ORDER/1001?codes=channel"
```

## 与 RBAC 的关系

- 本示例没有任何认证上下文；如果业务需要权限控制，由宿主自己的安全机制保护这些自有接口。
- 使用 `auth-rbac` 的应用会通过 `auth-rbac-spring-boot-starter` 传递依赖本模块的 starter，并由 RBAC 侧注册 `USER`/`DEPT`/`ROLE` 类型策略与 `/rbac/dict` 管理端点；本示例仅验证通用字典能力可以脱离 auth 独立运行。

## 相关文档

- [dict-core](../../dict/dict-core/README.md)
- [dict-spring-boot-starter](../../dict/dict-spring-boot-starter/README.md)
- [relation/dict/dict.sql](../../relation/dict/dict.sql)
