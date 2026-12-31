# dict-spring-boot-starter

## 这是什么

独立数据字典能力的自动装配：注册字典持久层、默认存储策略、内置脱敏策略、`DictMaskService`、`DictTypeService`、`DictValueService`、`DictDefineService` 与受信任明文读取端口 `DictPlainValueService`。本 starter **不注册任何管理 Controller 或 HTTP 端点**，独立应用在自己的 Controller 或业务 Service 中调用字典服务。

## 何时使用

- 想在任何 Spring Boot 应用中使用 `sys_dict_define` / `sys_dict_value` 驱动的对象扩展字典，但不引入认证或 RBAC 模块。
- 用 `auth-rbac` 时可自动获得本 starter（`auth-rbac-spring-boot-starter` 已传递依赖）；RBAC 额外注册 `USER`/`DEPT`/`ROLE` 类型策略并提供 `/rbac/dict` 管理端点。
- 只需要字典内核而不需要自动装配时，直接依赖 `dict-core`。

## 5 分钟接入

**依赖**：

```xml
<dependency>
    <groupId>com.cu.framework.dict</groupId>
    <artifactId>dict-spring-boot-starter</artifactId>
</dependency>
```

`dict-spring-boot-starter` 传递 `dict-core` 与 MyBatis-Plus Spring Boot starter；它不依赖 `auth-*`，也不强制依赖 `basic-spring-boot-starter`。应用需要提供数据源与 MySQL 驱动（或自行选择的数据源实现）。

**建表**：执行 [relation/dict/dict.sql](../../relation/dict/dict.sql)，创建 `sys_dict_define` 与 `sys_dict_value`。

**调用服务**：宿主自行提供接口，例如：

```java
@RestController
@RequestMapping("/orders/dicts")
public class OrderDictController {

    private final DictDefineService dictDefineService;
    private final DictValueService dictValueService;

    public OrderDictController(DictDefineService dictDefineService, DictValueService dictValueService) {
        this.dictDefineService = dictDefineService;
        this.dictValueService = dictValueService;
    }

    @GetMapping("/{orderId}")
    public Result<Map<String, String>> values(@PathVariable Long orderId) {
        return Result.success(dictValueService.mapValuesByTarget("ORDER", orderId, null));
    }
}
```

示例接口只负责演示；本 starter 不会自动扫描或暴露类似的管理端点。

## 自动装配

| 配置类 | 产出 |
| --- | --- |
| `DictScanConfig` | `@MapperScan("com.cu.framework.dict.mp.mapper")`；扫描 `com.cu.framework.dict.mp.service.impl`，不扫描 Controller |
| `DictAutoConfiguration` | `DefaultDictValueStrategy`、六种内置 `DictMaskStrategy`、`DictMaskService`、`DictTypeService`、`DictValueService`、`DictDefineService`、`DictPlainValueService` |

字典服务均以接口 Bean 暴露（`com.cu.framework.dict.service.*`），实现类位于 `com.cu.framework.dict.service.impl.*`，外部只注入接口。`DictTypeService` 会收集容器内所有 `DictTypeStrategy` Bean（包括宿主/RBAC 注册的策略）；未注册类型使用内置兜底策略并拒绝展示加密。`DictValueService` 会收集容器内所有 `DictValueStrategy` Bean，自定义策略优先于默认策略。

## 扩展 Bean

| 扩展点 | 默认 | 扩展方式 |
| --- | --- | --- |
| `DictValueStrategy` | `DefaultDictValueStrategy`（任意非空 `type` 读写 `sys_dict_value`） | 声明自定义 Bean，使 `supports(type)` 对目标类型返回 `true`，即可接管该类型读写删 |
| `DictTypeStrategy` | 兜底策略（拒绝展示加密） | 声明自定义 Bean，按 `type()` 封装展示加密支持范围、配置校验、读取脱敏与回写保护 |
| `DictMaskStrategy` | `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM`、`PASSWORD` | 声明自定义 Bean，按 `type()` 返回新的规则类型 |
| `TextCipher` | 无强制默认 | 引入 `basic-spring-boot-starter` 自动获得 `AesGcmCipher`，或自行声明 `TextCipher` Bean |

## 加密与密钥

存储加密（`storageEncrypted=true`）的字典值与默认值通过 `TextCipher` 落库加密、读取解密：

- 本 starter 不强制提供 `TextCipher`：没有该 Bean 时，未开启存储加密的定义与值仍可正常使用；加密/解密操作返回业务错误，不回退明文。
- 引入 `basic-spring-boot-starter` 并使用 `cu.crypto.text-cipher-key`（Base64 编码的 32 字节 AES-256 密钥）可获得默认 AES-256-GCM 实现。
- 宿主声明自定义 `TextCipher` Bean 即可替换加密实现。

## 配置项

本 starter 不新增配置项；`cu.crypto.text-cipher-key` 属于 `basic-spring-boot-starter` 的可选配置。

## 相关文档

- [dict-core](../dict-core/README.md)
- [relation/dict/dict.sql](../../relation/dict/dict.sql)
- [示例 dict-boot-sample](../../sample/dict-boot-sample/README.md)
