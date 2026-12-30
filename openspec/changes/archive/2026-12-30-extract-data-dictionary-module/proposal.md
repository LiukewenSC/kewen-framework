# Proposal

## Why

数据字典的核心逻辑、表结构和策略 SPI 并不依赖 RBAC，但目前与 `auth-rbac` 同模块、同建表脚本、同自动装配，非 RBAC 应用无法单独复用，使用 `auth-rbac` 的应用也无法明确区分通用字典能力与 RBAC 集成边界。现在将字典抽成独立模块，让需要它的应用按需引入，同时保持 RBAC 现有数据字典行为不变。

## What Changes

- 新增独立模块 `dict-core` 与 `dict-spring-boot-starter`（坐标 `com.cu.framework.dict:*`）：
  - 迁入字典定义/值实体、Mapper、规则、加解密、脱敏、存储与类型策略 SPI、请求/响应模型。
  - `DictDefineService`（原 `RbacDictService`）、`DictValueService` 等核心服务不依赖 `auth-core`。
  - **BREAKING** 包名由 `com.cu.framework.auth.rbac.dict.*` / `auth.rbac.model.Dict*` 迁至 `com.cu.framework.dict.*`，不保留兼容壳。
  - 通用内核不内置 `USER` / `DEPT` / `ROLE`，`type` 开放为任意非空字符串；默认策略读写 `sys_dict_value`，自定义 `DictValueStrategy` 可按类型接管存储。
  - 展示脱敏仍由 `DictTypeStrategy` 按类型显式声明，通用兜底策略默认拒绝展示加密。
  - 普通读取只返回展示值；未脱敏读取收敛到独立受信任端口，仅供宿主或 RBAC 的本人明文通道适配层使用。
- `dict-spring-boot-starter` 只负责自动装配与 Mapper 扫描，**不提供任何通用管理 Controller**；独立应用在自有 Controller / Service 中调用字典服务。不强制依赖 `basic-spring-boot-starter`，`TextCipher` 可延迟到加密操作时解析，缺失时失败关闭。
- `auth-rbac` 保留并适配现有集成：
  - `USER` / `DEPT` / `ROLE` 类型策略与展示加密规则迁入 RBAC 集成侧。
  - `/rbac/dict` 控制器保留为薄适配层，继续使用 `@AuthMenu` 并保持路径、端点与权限行为不变。
  - 用户、部门、角色业务与 `/currentUser/dicts` 继续通过通用字典服务读写 `dicts`。
- **BREAKING** 字典表 DDL 独立到 `relation/dict/dict.sql`，`relation/auth-rbac/auth-rbac.sql` 不再包含 `sys_dict_define` / `sys_dict_value`；同步更新脚本列表、示例资源、BOM、README 与接入文档。
- 增加不依赖任何 auth 模块的 `sample/dict-boot-sample`，并迁移/更新现有测试以验证通用模块独立可用、RBAC 行为不变。

## Capabilities

### New Capabilities

- `dict/data-dictionary`: 通用数据字典模块的模块边界、开放字典类型、定义与值服务契约、存储/脱敏 SPI、加解密失败关闭、无管理 Controller 的装配方式与独立建表脚本。

### Modified Capabilities

- `auth/rbac-data-dictionary`: 字典通用能力移入 `dict/data-dictionary`；本能力收敛为 RBAC 集成契约，保留 `/rbac/dict` 权限端点、`USER/DEPT/ROLE` 类型策略、用户/部门/角色 `dicts` 联动与 `/currentUser/dicts` 本人明文通道。
- `sample/demo-database-profiles`: 示例数量从 7 个扩展为 8 个，新增独立字典示例并只初始化 `relation/dict/dict.sql`。

## Impact

- 新增模块：`dict/dict-core`、`dict/dict-spring-boot-starter`、`sample/dict-boot-sample`。
- 修改模块：`auth/auth-rbac`、`auth/auth-rbac-spring-boot-starter`、`auth/auth-rbac-security-spring-boot-starter`、`dependencies`、根 POM、示例模块与资源挂载。
- 数据库：新增 `relation/dict/dict.sql`；`relation/auth-rbac/auth-rbac.sql` 移除两张字典表；建库脚本与文档改为一并执行。
- 公共 API：字典包名与部分类型改名属于破坏性变更，宿主自定义 `DictValueStrategy` / `DictTypeStrategy` / `DictMaskStrategy` 实现需要更新 import。
- 行为：RBAC 的 `/rbac/dict`、`/currentUser/dicts` 与用户/部门/角色 `dicts` 接口契约保持不变；独立使用字典时不再需要认证模块。
