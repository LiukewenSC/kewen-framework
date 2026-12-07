# Tasks

## 1. 技能入口

- [x] 1.1 创建 `skills/cu-create/SKILL.md`：写明使用前提（人工让 AI 读取本文件、所有引用以本文件所在仓库根解析）、四个采访决策点（权限形态 → 登录 → 数据源 → 附加能力）、生成纪律（单模块、不写版本号、`# TODO(cu-create)` 占位、`mvn validate` 到 `mvn compile` 自证）与 references 三篇的指路。验证：文件存在且包含以上四块内容，通读无歧义
- [x] 1.2 在 `SKILL.md` 中写入触发范围声明：仅在接入 kewen-framework 的任务中使用，覆盖新建项目，存量接入明确声明为未提供。验证：文件中存在范围声明段落，且不含夸大为已支持增量接入的表述

## 2. references 三篇

- [x] 2.1 创建 `skills/cu-create/references/mapping.md`：需求到入口构件的映射共六行（basic、auth-core、auth-rbac、auth-rbac-security、login-security、storage），含传递关系与接入者自付 Bean（core 需 `AuthCurrentUserContextHolder` 与 `AuthMenuHandler`；rbac 需 `AuthCurrentUserContextHolder` 与 `PasswordEncoder`），并声明坐标与传递关系从各模块 pom 现读。验证：六行映射齐全，全文无版本号字面量
- [x] 2.2 创建 `skills/cu-create/references/required.md`：四类必填清单（依赖形状、配置、代码 Bean、数据）的生成规则；配置项从 `docs/application.yml` 的必填标记按选中构件过滤；两级严重度（启动失败、功能不可用）；三个编译期无提示的坑（Shibboleth 仓库与 `mirrorOf` 覆盖、非 boot parent 时的 `-parameters`、MySQL 会话的 `initialize-schema: never` 与密码编码前缀）。验证：文中含「未选 storage 不出现七牛配置」的过滤规则与两项严重度的区分
- [x] 2.3 创建 `skills/cu-create/references/generate.md`：分支到 `sample/*` 骨架的对照表（core、rbac、rbac+security、login、basic、storage、tenant）；生成物白名单（pom、应用入口类、`application.yml`、SQL 引用、Bean 骨架、`login.html`）；sample 保留与删除清单；`CU-CREATE.md` 的内容模板（所选路径、占位项、已验证与未验证项）。验证：七个分支均有对应 sample 路径，且删除清单覆盖演示控制器与演示数据

## 3. 仓库集成

- [x] 3.1 在根 `README.md` 的文档导航表增加一行技能入口，指向 `skills/cu-create/SKILL.md`。验证：链接路径在仓库内真实存在，表格列数与相邻行一致
- [x] 3.2 确认技能为纯文档、不进入构建：`git status` 仅显示文档改动，根 `pom.xml` 与各模块 `pom.xml` 无修改。验证：`git diff --name-only` 输出中无 `pom.xml`（工作区另有会话前已存在的 `.qoder/repowiki` 改动，与本次无关）

## 4. 集成验证

- [x] 4.1 以「默认 RBAC + 框架登录 + MySQL + 不选附加项」为输入，按 `SKILL.md` 完整推演一遍生成流程，核对：必填清单包含 Shibboleth 仓库、`-parameters`、会话 SQL 与 `initialize-schema: never`；生成物含 `login.html`；清单不出现七牛与方糖项。验证：推演记录写入 `verification-drill.md`，四项核对全部通过
- [x] 4.2 校验技能引用的每个仓库路径（README、auth README、docs/application.yml、relation 三份 SQL、七个 sample）均存在，且全文无版本号字面量。验证：逐条 `ls` 路径通过；`grep -nE '[0-9]+\.[0-9]+\.[0-9]+'` 在 `skills/` 下零命中
- [x] 4.3 运行 `openspec validate add-cu-create-skill --strict` 并确认通过。验证：命令退出码为 0
