# Proposal

## Why

框架的接入知识已经齐全，但分散在根 README、各 starter README、`docs/application.yml`、`relation/*.sql` 与 `sample/*` 中。接入者（或代替其操作的 AI）需要先回答「权限形态、登录方式、数据源、附加能力」四个问题，才能确定构件组合与启动必填项；靠人工通读多份文档容易漏掉编译期毫无提示的坑（Shibboleth 仓库、`-parameters`、会话表初始化、必需 Bean）。仓库没有私服，接入方本来就必须 clone 本仓库并本地 `mvn install`，因此可以直接把接入向导作为版本化文档随仓库分发。

## What Changes

- 新增 `skills/cu-create/` 技能：`SKILL.md`（使用前提 + 采访流程 + 铁律）与 `references/` 三篇（映射表、必填清单规则、生成与自证协议）。
- 技能按固定顺序采访四个决策点：权限形态 → 登录 → 数据源 → 附加项；每个答案决定下一问与构件组合。
- 需求到构件的映射只写语义（如「默认 RBAC + 框架登录 → `auth-rbac-security-spring-boot-starter`」）；坐标、传递关系与版本在每次使用时从各模块 pom 与 `dependencies/pom.xml` 现读，技能内不写版本号。
- 必填清单按四类生成（依赖形状 / 配置 / 代码 Bean / 数据），并区分两级严重度：缺失导致启动失败，或能启动但功能不可用。配置项来源为 `docs/application.yml` 的 `[必填]` 标记，按选中的 starter 过滤后引用。
- 生成物限定为单模块极简工程：pom、Application 类、`application.yml`、按分支追加的 SQL 引用、Bean 骨架与 `login.html`；以对应 `sample/*` 为骨架。生成后执行 `mvn validate` 再到 `mvn compile` 自证，无法验证的项如实标注。
- 生成附带 `CU-CREATE.md`，记录所选路径、`# TODO(cu-create)` 占位与验证状态。
- 根 README 的文档导航增加技能入口。
- 明确不做：全局技能安装、存量项目增量接入（留作第二入口）、自动触发。

## Capabilities

### New Capabilities

- `tooling/cu-create-skill`: 接入向导技能的位置与分发形态、采访顺序、需求到构件的映射语义、必填清单分类与严重度、生成物边界与自证纪律。

### Modified Capabilities

（无）

## Impact

- 新增 `skills/cu-create/` 目录及文档；修改根 `README.md` 的文档导航表。
- 不修改 Java 代码、构件依赖、自动配置或既有 spec。
- 接入流程依赖仓库 clone 与本地 `mvn install`，与现状一致，无新增基础设施。
