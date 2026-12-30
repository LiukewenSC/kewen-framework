# Tasks

## 1. 模块与依赖骨架

- [x] 1.1 新建 `dict/pom.xml` 聚合与 `dict/dict-core`、`dict/dict-spring-boot-starter` 子模块骨架（父 POM、目录结构、`AutoConfiguration.imports` 占位）；将 `dict` 加入根 `pom.xml` 并在 `dependencies/pom.xml` 的 BOM 添加 `com.cu.framework.dict:dict-core` 与 `com.cu.framework.dict:dict-spring-boot-starter`。验证：`mvn -q -pl dict/dict-core,dict/dict-spring-boot-starter -am validate` 通过，且 BOM 可检索到两个新坐标。
- [x] 1.2 配置依赖边界：`dict-core` 依赖 `basic`、`basic-support`、MyBatis-Plus、`spring-tx`、Jackson、validation 与测试依赖；starter 依赖 `dict-core`、Spring Boot、MyBatis-Plus starter 与测试依赖，不依赖任何 `auth-*` 或 `basic-spring-boot-starter`。验证：`mvn -q -pl dict/dict-spring-boot-starter -am dependency:tree` 输出不含 `auth-*`，且依赖列表没有 `basic-spring-boot-starter`。

## 2. 通用字典内核迁移

- [x] 2.1 将定义/值实体、Mapper、MpService、`DictOption`/`DictMaskConfig`/`DictDefine*Req|Resp` 等模型、`DictValueRules`、脱敏 SPI 与内置实现、存储策略 SPI 与默认策略、`DictTypeStrategy` 体系及 `DictValueService` 迁入 `com.cu.framework.dict` 包结构；保持 `sys_dict_define`/`sys_dict_value` 映射不变，移除对 auth/rbac 包的 import，并将 `RbacDictService` 改名为 `DictDefineService`。验证：`mvn -q -DskipTests -pl dict/dict-core -am compile` 通过，且 `rg "auth\\.rbac|auth\\.core" dict/dict-core/src/main` 无结果。
- [x] 2.2 拆分常量与类型策略：通用值类型常量留在 `dict-core`；把 `USER/DEPT/ROLE` 常量与 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy` 移出通用内核；将 `DefaultDictValueStrategy` 改为支持任意非空 `type` 并继续由默认策略读写 `sys_dict_value`，`DefaultDictTypeStrategy` 仍拒绝展示加密。验证：新增/调整单元测试覆盖开放类型无需登记、空白类型拒绝、未注册类型策略拒绝展示加密，运行对应测试通过。
- [x] 2.3 实现受信任明文读取端口（如 `DictPlainValueReader` 及默认实现），从 `DictValueService` 普通读取 API 移除绕过展示脱敏的入口；普通读取始终返回展示值，受信任端口保持已保存值优先、默认值兜底、`codes` 过滤、存储加密解密与失败关闭。验证：单元测试覆盖普通读取脱敏、明文端口返回明文、空/缺失编码、未请求定义不解密与解密失败错误，运行对应测试通过。
- [x] 2.4 将原 `auth-rbac` 中通用字典测试（`DictValueServiceTest`、`DictValueRulesTest`、`DefaultDictValueStrategyTest`、`DictMaskStrategyTest`、`RbacDictServiceTest` 等）迁入 `dict-core`，更新包名与 `DictDefineServiceTest` 命名，并补充开放类型与通用失败关闭用例。验证：`mvn -q -pl dict/dict-core -am test` 全部通过，且 `auth-rbac` 不再保留通用规则测试副本。
- [x] 2.5 编写 `dict/dict-core/README.md`，说明通用定义/值服务、开放类型、存储与脱敏 SPI、受信任明文端口语义及破坏性包迁移；同步将 `DictDefineService`/`DictValueService` 的 Javadoc 改为通用术语。验证：README 中类名、包名与方法名与源码一致，`mvn -q -DskipTests -pl dict/dict-core -am compile` 通过。

## 3. 字典 Starter 与独立装配

- [x] 3.1 实现 `dict-spring-boot-starter` 自动配置：扫描字典 Mapper 与 `mp.service.impl`，注册默认存储策略、内置脱敏策略与 `DictMaskService`、`DictTypeService`、`DictValueService`、`DictDefineService` 及受信任明文读取端口；不注册任何 Controller；以 `ObjectProvider<TextCipher>` 或可空方式允许加密服务缺失。验证：`AutoConfiguration.imports` 已注册自动配置类，`mvn -q -DskipTests -pl dict/dict-spring-boot-starter -am compile` 通过。
- [x] 3.2 新增 starter 装配测试：无 auth 类且无 `TextCipher` 时上下文启动并可用非加密定义/值服务；加密操作因缺少 `TextCipher` 返回业务错误；提供自定义 `TextCipher`、`DictValueStrategy` 或 `DictMaskStrategy` 时优先生效；容器中无字典管理 Controller。验证：`mvn -q -pl dict/dict-spring-boot-starter -am test` 全部通过。
- [x] 3.3 编写 `dict/dict-spring-boot-starter/README.md`（依赖、服务注入、无管理 Controller、可选加密配置、扩展 Bean 方式、执行 `relation/dict/dict.sql`）；如新增配置项则补充配置元数据。验证：README 中的坐标、类名、路径与 POM/源码/脚本一致，`mvn -q -DskipTests -pl dict/dict-spring-boot-starter -am package` 通过。

## 4. RBAC 与安全模块适配

- [x] 4.1 更新 `auth/auth-rbac/pom.xml` 依赖 `dict-core`；将 `USER/DEPT/ROLE` 常量与 `UserDictTypeStrategy`、`DeptDictTypeStrategy`、`RoleDictTypeStrategy` 移入 `auth-rbac` 的 RBAC 集成包并在 `AuthRbacConfig` 注册；删除 `auth-rbac` 中重复的通用字典实现、模型与 Mapper。验证：`mvn -q -DskipTests -pl auth/auth-rbac -am compile` 通过，且 `auth-rbac` 主代码仅保留 RBAC 专属类型策略与业务适配引用。
- [x] 4.2 适配 RBAC 业务与接口：`RbacDictController` 注入 `DictDefineService` 并保持 `/rbac/dict` 路由、方法签名与 `@AuthMenu` 不变；更新 `RbacOrganizationService`、用户/部门/角色请求响应模型与 `RbacCurrentUserEndpoint` 到新包与受信任明文端口；`auth-rbac-spring-boot-starter` 依赖 `dict-spring-boot-starter` 并移除已迁移的字典 Bean 装配，`auth-rbac-security-spring-boot-starter` 更新注入与 POM。验证：受影响模块编译通过且 `RbacDictController` 路径与权限注解无变化。
- [x] 4.3 更新并运行 RBAC 集成测试：适配 `RbacDictEndpointsTest`、`RbacOrganizationDictionaryTest`、`RbacCurrentUserEndpointTest`、`AuthRbacConfigTest` 等，覆盖 `/rbac/dict` 开放类型、重复 `(type, code)` 拒绝、删除级联、`USER/DEPT/ROLE` 展示策略、用户/部门/角色 `dicts` 与 `/currentUser/dicts` 明文通道。验证：`mvn -q -pl auth/auth-rbac,auth/auth-rbac-spring-boot-starter,auth/auth-rbac-security-spring-boot-starter -am test` 通过。
- [x] 4.4 更新 RBAC 与接入文档：`auth/auth-rbac/README.md`、`auth/auth-rbac-spring-boot-starter/README.md`、`auth/auth-rbac-security-spring-boot-starter/README.md`、`auth/docs/rbac-and-extension.md`、根 `README.md` 模块地图，写明独立 `dict` 模块、破坏性包迁移、SQL 执行顺序与 `/rbac/dict` 保留；检查 `skills/cu-create` 接入步骤是否需要同步。验证：文档中的坐标、脚本路径、类名与实现一致，`bash scripts/check-config-docs.sh` 通过。

## 5. DDL、示例与整体验证

- [x] 5.1 拆分建表脚本：新建 `relation/dict/dict.sql` 承载 `sys_dict_define`/`sys_dict_value` 原定义，从 `relation/auth-rbac/auth-rbac.sql` 移除两表；更新 `relation/README.md` 表归属与执行顺序、`scripts/lib/common.sh` 的 SQL 列表、示例 POM 的 SQL 资源挂载与相关 README。验证：`bash scripts/check-sql-mysql.sh` 通过；`auth-rbac.sql` 不含 `sys_dict_*`，`dict.sql` 可重复幂等执行。
- [x] 5.2 新增 `sample/dict-boot-sample`：仅依赖 `basic-spring-boot-starter`、`dict-spring-boot-starter` 与 MySQL 驱动，提供示例应用和自有 Controller 演示定义服务与值服务（无 auth 模块、无自动管理 Controller），加入 `sample/pom.xml`、`scripts/lib/common.sh` 与示例 README，使用独立数据库并初始化 `relation/dict/dict.sql`。验证：`mvn -q -DskipTests -pl sample/dict-boot-sample -am package` 通过；按 README 启动后通过自有接口完成定义新增与值读写，且依赖树无 `auth-*`。
- [x] 5.3 全仓清理旧引用：搜索并修正残留的 `com.cu.framework.auth.rbac.dict`、`auth.rbac.model.Dict*`、`RbacDictService`、旧 `DictTypeConstant` 类型常量引用（RBAC 集成侧保留的新常量除外），同步更新示例 README、`scripts/README.md`、`README.en.md` 中受影响的模块与脚本说明。验证：`rg` 检查旧包名/旧类名无意外残留（迁移说明中的历史名称除外），`git diff --check` 通过。
- [x] 5.4 整体验证：运行 `mvn clean install`（含受影响模块测试），再执行 `bash scripts/check-sql-mysql.sh`、`bash scripts/check-config-docs.sh`、`bash scripts/check-pom-version-sync.sh`；启动或测试 RBAC 示例确认 `/rbac/dict`、`/currentUser/dicts` 与用户/部门/角色 `dicts` 不回归，启动独立示例确认无 auth 依赖。验证：所有命令通过并记录结果。
