# Tasks

## 1. 数据表与 SQL 资产

- [x] 1.1 在 `relation/auth-rbac/auth-rbac.sql` 追加 `sys_dict_define` 与 `sys_dict_value` 建表语句（`(type, code)` 唯一、`(dict_id, target_id)` 唯一、`(target_id, dict_id)` 索引、幂等 `CREATE TABLE IF NOT EXISTS`）；验证方式：本机 MySQL 8 执行 `bash scripts/check-sql-mysql.sh` 通过且重复执行不报错。
- [x] 1.2 更新 `relation/README.md` 的脚本说明（10 张表改为 12 张表）与 `auth/docs/rbac-and-extension.md` 的表清单（加入 `sys_dict_define`、`sys_dict_value` 及其用途）；验证方式：文档描述与 DDL、`relation/README.md`、表数量一致。

## 2. 实体、MpService 与值策略 SPI

- [x] 2.1 在 `auth/auth-rbac` 新增 `SysDictDefine`、`SysDictValue` 实体（手写 getter/setter，无 Lombok）、对应 `MpMapper`、`MpService` 与 `MpServiceImpl`，并新增 `type` 与 `value_type` 常量；验证方式：`auth-rbac` 模块编译通过，MyBatis-Plus 扫描可发现新服务。
- [x] 2.2 新增 `DictValueStrategy` 接口（`supports`、批量查询、单查、`save` upsert、`delete`、`deleteByDict`、`deleteByTarget`）与默认实现 `DefaultDictValueStrategy`（读写 `sys_dict_value`，支持 `USER` / `DEPT` / `ROLE`）；验证方式：单元测试覆盖默认策略三类类型的增改查删与 upsert 覆盖语义。
- [x] 2.3 实现 `DictValueService`：按类型优先选择自定义策略、默认策略兜底；新增 `replaceValues`（`null` 不动、映射全量替换、空映射清空、空白值清除、未知/跨类型 `code` 抛 `BizException`、值超长校验）、详情批量取数按 `code` 组装映射、`deleteByDict` / `deleteByTarget` 分发；验证方式：单元测试覆盖自定义策略接管 USER 后读写删走自定义实现且 DEPT/ROLE 仍走默认策略，以及替换语义各分支。
- [x] 2.4 在 `AuthRbacConfig` 声明默认策略与 `DictValueService` Bean（`AuthRbacScanConfig` 无需改动）；验证方式：`auth-rbac-spring-boot-starter` 编译并运行装配测试确认默认策略、自定义策略 Bean 均可被分发服务收集。
- [x] 2.5 在 `auth/docs/rbac-and-extension.md` 的扩展点表与说明中补充数据字典策略扩展方式（宿主声明 `DictValueStrategy` Bean 即可接管某类型值存储，含拆表迁移说明）；验证方式：文档描述与 `AuthRbacConfig` 装配、接口签名一致。

## 3. 字典定义管理接口

- [x] 3.1 新增定义管理请求/响应模型（`DictDefineAddReq`、`DictDefineUpdateReq`、`DictDefineResp`，校验 `type`/`code`/`name` 非空、值类型仅 `TEXT`）与 `RbacDictService`（list 按类型过滤、page、add 校验 `(type, code)` 唯一与类型受策略支持、update 仅改 `name`/`remark`、delete 事务内先按类型 `deleteByDict` 再删定义）；验证方式：单元测试覆盖新增、重复唯一拒绝、非法值类型拒绝、不支持的类型拒绝、更新不改 `type`/`code`、删除级联清值且不影响其它定义。
- [x] 3.2 新增 `RbacDictController`（`@RequestMapping("/rbac/dict")` + 类级 `@AuthMenu` / `@AuthMenuDoc`），提供 `GET /list`、`GET /page`、`POST /add`、`POST /update`、`POST /delete`，委托 `RbacDictService`；验证方式：端点测试断言路径、请求方法、`@AuthMenu` / `@AuthMenuDoc` 声明与返回模型，启动登记后父菜单为 `/rbac/dict` 且子端点继承父权限。
- [x] 3.3 在 `auth/auth-rbac/README.md` 管理端点表补充 `/rbac/dict/*` 说明（定义管理、不可变字段、删除级联）；验证方式：文档与控制器路径、语义一致。

## 4. 业务侧接入（用户 / 部门 / 角色）

- [x] 4.1 为用户、部门、角色的新增/修改请求增加可选 `Map<String, String> dicts`（`UserAddReq`、`UserUpdateReq`、`DeptAddReq`、`DeptUpdateReq`、`RoleAddReq`、`RoleUpdateReq`），为详情响应 `UserResp`、`DeptResp`、`RoleResp` 增加 `dicts` 字段与 `withDicts(...)`；验证方式：模块编译通过，模型边界测试确认请求/响应不直接引用数据库实体。
- [x] 4.2 为 `RbacOrganizationService` 注入 `DictValueService`（同步更新 `AuthRbacConfig` 及直接构造该服务的测试）：新增用户/部门/角色在保存主对象后同事务写入 `dicts`；修改时 `dicts` 为 `null`/缺失保持原值，传入映射时全量替换；删除用户/角色及通过守卫校验后的删除部门在事务内按类型 `deleteByTarget`；验证方式：单元测试覆盖新增写值、修改全量替换与空映射清空、空白值清除、未知/跨类型 code 抛异常并回滚主对象与值、删除清理且删除被守卫拒绝时值不变。
- [x] 4.3 在 `toUserResps` / `toDeptResps` / `toRoleResps` 中按类型批量装配 `dicts`（使用策略批量查询，仅包含已保存的非空白值）；验证方式：单元测试覆盖用户/部门/角色详情 `dicts` 内容、类型隔离、未设值定义不出现、`/rbac/dept/user/list` 与 `/rbac/role/user/list` 返回的用户项带 `dicts`，以及轻量 `UserBasicResp`/`DeptBasicResp`/`RoleBasicResp` 无 `dicts`。
- [x] 4.4 同步更新既有用户/部门/角色端点与服务测试以适配构造器与模型字段变化，补充端点级集成测试（新增/修改/详情/删除链路）；验证方式：`auth-rbac` 模块全部测试通过且既有行为无回归。
- [x] 4.5 更新 `auth/auth-rbac/README.md` 的用户/部门/角色接口说明，补充 `dicts` 的 `code -> value` 形状、`null` 不动/传映射全量替换语义、详情返回与删除清理说明；验证方式：文档与实际行为、模型字段一致。

## 5. 集成验证与交付

- [x] 5.1 运行 `auth-rbac` 与 `auth-rbac-spring-boot-starter` 模块测试以及 `bash scripts/check-sql-mysql.sh`，验证全部通过且 SQL 幂等校验通过。
- [x] 5.2 使用 `scripts/sample-run.sh --sample auth-rbac` 启动示例（需本机 MySQL 8），验证 `/rbac/dict/add` 创建定义、`/rbac/user/add` 带 `dicts` 写入、`/rbac/user/detail/list` 返回 `dicts`、`/rbac/user/delete` 后值被清理、`/rbac/dict/delete` 清理定义与值。

## Workflow follow-up

- 实现与验证完成后归档该变更并同步主规格。
