# Design

## Context

- 需求范围见 `proposal.md`；行为契约见 `specs/auth/rbac-data-dictionary/spec.md`。
- `auth-rbac` 当前 10 张表，用户/部门/角色固定字段分别由 `SysUser`、`SysDept`、`SysRole` 映射；关联数据走独立关联表（`sys_user_dept`、`sys_user_role`）。
- 用户/部门/角色管理在 `RbacUserController` / `RbacDeptController` / `RbacRoleController`，服务层集中在 `RbacOrganizationService`（`AuthRbacConfig` 手工声明 Bean）；详情响应由 `toUserResps` / `toDeptResps` / `toRoleResps` 批量装配。
- `UserResp` 被 `/rbac/dept/user/list`、`/rbac/role/user/list` 复用；`UserBasicResp`、`DeptBasicResp`、`RoleBasicResp` 是轻量列表响应。
- `AuthRbacScanConfig` 只扫描 `mp.service.impl`、`composite`、`controller`；`extension` 下服务在 `AuthRbacConfig` 中以 `@Bean` 声明。自定义策略由宿主声明为普通 Spring Bean 即可被收集。
- 菜单权限由 `@AuthMenu` / `@AuthMenuDoc` 启动自动登记；类上有 `@RequestMapping` 与 `@AuthMenu` 时会生成虚拟父菜单节点，非根节点默认继承父权限。
- 项目无 Lombok，实体/模型为手写 getter/setter 或 record；DDL 只面向 MySQL 8，脚本必须可重复执行。

## Goals / Non-Goals

**Goals:**

- 在 `auth-rbac` 内提供定义驱动的数据字典：定义可管理、值按 `(dict_id, target_id)` 单值文本存储。
- 值读写删经按 `type` 分发的策略 SPI 收口，默认落 `sys_dict_value`；宿主新增一个策略实现即可接管某类型（如 USER）的存储，业务接口行为不变。
- 用户、部门、角色新增/修改/详情/删除全链路接入字典值，读写在同一事务内完成；详情批量装配避免 N+1。
- 不暴露值管理 Controller；值管理跟随各业务接口完成。

**Non-Goals:**

- 不支持多值、数字/日期/枚举等非文本值类型。
- 不提供通用值查询/保存 Controller，不修改 `/currentUser`。
- 不做租户隔离、权限按字典维度细分、值审计或历史版本。
- 不自动迁移存量 `sys_dict_value` 数据到自定义策略存储；迁移由宿主自行完成。
- 不使用外键约束（沿用现有 schema 约定，清理由服务层事务负责）。

## Decisions

1. **表结构**：在 `relation/auth-rbac/auth-rbac.sql` 追加两张 `CREATE TABLE IF NOT EXISTS` 表，不改既有表。

   ```sql
   sys_dict_define
     id bigint PK auto
     type varchar(32) NOT NULL          -- USER / DEPT / ROLE（字符串码，便于扩展新类型）
     code varchar(64) NOT NULL          -- 字典编码
     name varchar(100) NOT NULL         -- 字典名称
     value_type varchar(32) NOT NULL DEFAULT 'TEXT'  -- 目前仅 TEXT
     remark varchar(255) NULL
     create_time / update_time
     UNIQUE uk_sys_dict_define_type_code (type, code)

   sys_dict_value
     id bigint PK auto
     dict_id bigint NOT NULL            -- sys_dict_define.id
     target_id bigint NOT NULL          -- 对象 ID（用户/部门/角色）
     target_value varchar(512) NULL     -- 文本值
     create_time / update_time
     UNIQUE uk_sys_dict_value_dict_target (dict_id, target_id)
     KEY idx_sys_dict_value_target_dict (target_id, dict_id)
   ```

   - `type` 使用字符串而非枚举整型：策略按字符串匹配，宿主新增类型不需要改框架枚举；`USER` / `DEPT` / `ROLE` 定义为常量。
   - `(dict_id, target_id)` 唯一落实单值语义；`(target_id, dict_id)` 索引服务「按对象查全部扩展值」。
   - `target_value` 先用 `varchar(512)`；服务层对超长值抛 `BizException`，将来需要长文本时再改列类型。
   - 备选：值表加 `type` 列——冗余且与 `dict_id` 所属定义可能冲突，不采用。

2. **策略 SPI**：新增 `DictValueStrategy` 接口，职责覆盖读、写、删，避免拆分存储后读新表写旧表：

   ```java
   public interface DictValueStrategy {
       boolean supports(String type);
       Map<Long, Map<Long, String>> listValues(Collection<Long> dictIds, Collection<Long> targetIds); // targetId -> dictId -> value
       String getValue(Long dictId, Long targetId);
       void save(Long dictId, Long targetId, String value);   // upsert
       void delete(Long dictId, Long targetId);
       void deleteByDict(Long dictId);
       void deleteByTarget(Long targetId);
   }
   ```

   - 默认实现 `DefaultDictValueStrategy` 读写 `sys_dict_value`，`supports` 覆盖 `USER` / `DEPT` / `ROLE`。
   - 分发服务 `DictValueService` 注入 `List<DictValueStrategy>`：先找支持该类型的非默认自定义策略，找不到再用默认策略；多个自定义策略按 `@Order` 排序取第一个。自定义策略 Bean 由宿主声明，无需改 starter。
   - 字典定义新增时校验 `type` 为某个已注册策略支持的类型、`value_type` 仅接受 `TEXT`；这样新类型由自定义策略自然引入。
   - 备选：`@ConditionalOnMissingBean` 整体替换默认策略——只能全局替换，无法按类型分流，不采用。

3. **定义管理接口**：新增 `RbacDictController`（`@RequestMapping("/rbac/dict")` + 类级 `@AuthMenu` / `@AuthMenuDoc(name = "数据字典")`），端点 `GET /list`（可选 `type`）、`GET /page`、`POST /add`、`POST /update`、`POST /delete`，使用独立 record 模型（如 `DictDefineAddReq`、`DictDefineUpdateReq`、`DictDefineResp`）。
   - 新增校验 `type`、`code`、`name` 非空、`value_type` 仅 `TEXT`、`(type, code)` 唯一；`code` 做去空白处理。
   - 修改请求只包含 `id`、`name`、`remark`；`type` / `code` 不可修改。
   - 删除在事务内先按定义 `type` 调策略 `deleteByDict(dictId)`，再删除定义。
   - 定义 CRUD 与分发服务放 `extension` 包（如 `RbacDictService`、`DictValueService`），在 `AuthRbacConfig` 声明 Bean；新增 `SysDictDefine` / `SysDictValue` 实体、`MpMapper`、`MpService` 及实现。

4. **值写入语义**：`DictValueService` 对外提供按类型操作的方法（如 `replaceValues(type, targetId, Map<code, value>)`）。
   - `dicts == null`（请求未携带）→ 不改动。
   - `dicts` 非空或空映射 → 全量替换：先用 `SysDictDefineMpService` 按 `type` 查出所有定义建立 `code -> define`；未知 code 或非本类型的 code 直接抛 `BizException`；遍历传入映射，`code` 合法且值非空白则 `save` upsert，空白值记录为待删除；再把目标对象该类型下未出现在映射中的已有值删除（通过 `delete(dictId, targetId)`）。
   - 空映射即清空该类型全部值；新增场景传入映射时与全量替换复用同一实现（新对象没有旧值，空白值自然不写入）。
   - 校验在最前面完成，之后才执行写入；主对象保存与值写入共用业务方法上的 `@Transactional(rollbackFor = Exception.class)`。

5. **业务接口集成**：
   - 新增/修改请求：`UserAddReq` / `UserUpdateReq`、`DeptAddReq` / `DeptUpdateReq`、`RoleAddReq` / `RoleUpdateReq` 各增加可选的 `Map<String, String> dicts`（record 末尾追加字段；`BeanUtil.toBean` 映射实体时忽略该字段）。
   - 服务流程：`RbacOrganizationService` 注入 `DictValueService`；`addUserWithDepts` 保存用户拿到 ID 后写值；`updateUser` 在 `updateById` 后按需替换；部门、角色的新增/修改同理；删除用户、删除角色、通过守卫校验后的删除部门在事务内追加 `deleteByTarget`（先通过校验再删值，校验失败不触碰值）。
   - 详情响应：`UserResp`、`DeptResp`、`RoleResp` 各增加 `dicts` 字段与 `withDicts(...)`；`toUserResps` / `toDeptResps` / `toRoleResps` 先查出该类型的全部定义，再用策略一次 `listValues(dictIds, targetIds)` 批量取回，按对象组装 `code -> value`（只放非空白值）。`UserResp` 被部门/角色成员列表复用，这些列表自然带上 `dicts`；轻量响应不变。
   - `RbacOrganizationService` 构造器增加 `DictValueService` 参数，同步更新 `AuthRbacConfig` 与直接构造该服务的测试（参考上一变更引入 `PasswordEncoder` 的做法）。

6. **事务与删除清理**：删除字典定义、删除业务对象与修改业务对象时的值写入均依赖调用方已有事务；`DictValueService` 自身方法不新开事务，跟随业务方法回滚。删除用户/部门/角色顺序为：完成存在性与守卫校验 → 删除主对象及既有关系 → 调用 `deleteByTarget(type, id)`；同一事务内任一步失败全部回滚。默认策略 `deleteByTarget` 只按 `target_id` 删除——由于不同定义分属不同类型且策略按类型路由，拆分存储后由对应策略处理该类型的数据。

7. **文档与测试**：
   - 文档：`relation/README.md` 表数量从 10 张改为 12 张；`auth/docs/rbac-and-extension.md` 表清单加入两张新表与数据字典说明；`auth/auth-rbac/README.md` 端点和模型说明补 `/rbac/dict/*`、`dicts` 字段与策略扩展方式。
   - 测试：定义 CRUD 校验/唯一/不可变/删除级联；值替换（null 不动、空映射清空、缺省 code 删除、空白值清除、未知/跨类型 code 回滚）；详情按类型隔离、批量装配与轻量响应无字段；删除对象清值且守卫失败保留；自定义策略接管 USER 后写读删走自定义实现且 DEPT/ROLE 不受影响；端点 `@AuthMenu` / `@AuthMenuDoc` 与路径断言；`scripts/check-sql-mysql.sh` 校验 DDL 幂等。

## Risks / Trade-offs

- **修改时全量替换易误删** → 接口契约明确 `null`/不传 = 不动，传映射 = 全量替换；前端编辑表单需回传完整 `dicts`；在 README 与测试中强调。
- **`RbacOrganizationService` 构造器签名变更** → 由 `AuthRbacConfig` 内部装配，同步更新同仓库构造调用与测试，不保留旧构造器（与上一变更一致）。
- **策略拆分后存量数据不会自动迁移** → 框架只负责运行时路由；宿主切换 USER 自定义策略时需自行迁移 `sys_dict_value` 中 USER 类型定义对应的行，设计文档与 README 注明。
- **`UserResp` 复用带来额外查询** → 每次用户详情装配多一次字典定义查询与一次批量值查询；字典定义量小，可接受，必要时后续在定义服务加缓存。
- **并发 upsert 冲突** → `(dict_id, target_id)` 唯一键兜底，并发首插可能触发唯一键异常并随事务回滚，不产生脏数据；个人/管理后台场景可接受。
- **无外键约束** → 直接改库或绕过服务删数据可能产生孤立值，沿用项目现有 schema 约定，由服务事务清理。
- **`varchar(512)` 长度限制** → 超出长度的文本值被拒绝；后续如需更长文本再改列类型，不影响接口字段。

## Migration Plan

1. 追加 `sys_dict_define`、`sys_dict_value` DDL 到 `relation/auth-rbac/auth-rbac.sql`，本地 MySQL 8 执行 `scripts/check-sql-mysql.sh` 验证幂等；使用方重新执行该脚本即可建表。
2. 实现实体/MpService、策略 SPI、`DictValueService`、`RbacDictService`、定义控制器与模型，在 `AuthRbacConfig` 装配默认策略与服务 Bean。
3. 扩展用户/部门/角色请求与详情响应，接入新增/修改/详情/删除流程，同步更新测试与文档。
4. 运行 `auth-rbac`、`auth-rbac-spring-boot-starter` 模块测试与全量构建验证。
5. 回滚：代码整体回退并停止读写新接口；两张新表无数据依赖，可保留或按需手工删除，不影响既有表。
