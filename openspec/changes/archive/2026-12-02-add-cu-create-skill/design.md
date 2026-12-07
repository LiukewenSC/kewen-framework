# Design

## Context

见 `proposal.md - Why`。影响本设计的现状约束：

- 仓库没有私服，接入方必须先 clone 本仓库并本地 `mvn install`，仓库文件在接入现场必然可得。
- 接入事实已有多处权威载体：根 `README.md`（依赖形状）、`auth/README.md`（路径 A/B）、各 starter README（5 分钟接入）、`docs/application.yml`（配置键与必填标记，且被 `scripts/check-config-docs.sh` 用 metadata 机器校验）、`relation/*.sql`（DDL）、`sample/*`（每个分支各一个可运行样板）。
- 技能是纯文档产物，不参与构建，不会被 `mvn` 打包，也不进 BOM。

## Goals / Non-Goals

**Goals:**

- 一个薄技能：只承载决策路由（采访、映射语义、清单规则、生成协议），事实一律引用仓库既有文件。
- 生成物可核对：文件边界固定、占位显式、验证状态如实。
- 技能随仓库版本化，PR 可评审，clone 即分发。

**Non-Goals:**

- 不追求离线自足：技能假定仓库文件在场，不做网络取数。
- 不引入机器可读清单（如 adoption.yaml）：新增概念的成本高于收益，仓库已有 README 接入段承担同职责。
- 不承诺自动触发：使用方式为人工指读。

## Decisions

### D1. 技能放仓库 `skills/cu-create/`，不做全局安装

分发途径是仓库 clone，而非全局复制；技能与文档同库同 PR，走版本号同一条时间线。曾考虑的全局技能 + Gitee 实时取数方案（双源、需网络、有版本错位风险）因本次确认的部署方式不再需要。

### D2. 路由式技能，不抄事实

`SKILL.md` 只写：使用前提、仓库根解析、四个采访问题、生成纪律与 references 指路。映射表只保留「需求语义 → 入口构件」这一层，坐标、传递关系与版本于使用时从各 pom 现读。替代方案（把全部接入知识内联进技能）会造成两个事实源，README 一改技能就撒谎。

### D3. 渐进披露结构

```
skills/cu-create/
+-- SKILL.md              # 使用前提 + 采访流程 + 铁律（入口，保持一屏内）
+-- references/
    +-- mapping.md        # 需求 -> 构件映射 + 传递关系 + 接入者自付 Bean
    +-- required.md       # 四类必填清单的生成规则与两级严重度
    +-- generate.md       # 分支 -> sample 骨架对照 + 生成物清单 + 自证协议
```

入口薄、引用按需展开，避免 AI 一开始就吞整本手册。

### D4. 不维护模板文件，以 sample 为骨架

`sample/*` 是已跑通的黄金参考，每个分支都有对应样板（core、rbac、rbac+security、login、basic、storage、tenant）。生成时以对应 sample 为骨架，删除演示控制器与演示数据。替代方案（另维护一套模板）多一份必须与框架同步的资产，且模板无法被示例的验证链路覆盖。风险见 R2。

### D5. 必填清单从 `docs/application.yml` 派生并按构件过滤

该文件已有 `[必填]` / `[未接线]` / `[已废弃]` 标记，且被 `check-config-docs.sh` 校验覆盖率，是最可信的配置事实源。生成时按选中的 starter 过滤其配置节，避免把未选能力的必填项误报给接入者。严重度分两级：缺失启动失败、能启动但功能不可用。

### D6. 采访顺序：权限形态 → 登录 → 数据源 → 附加能力

顺序设计的依据是剪枝能力：权限形态决定 starter 家族与自付 Bean（core 两个 Bean、rbac 一个 Bean）；登录与权限组合决定是否需要 security、Shibboleth 仓库与登录页；数据源是默认 `JdbcAuthDataHandler` 路径的硬前提；附加能力（存储、多租户、日志落库、方糖）互不影响，放最后多选。每个问题只在答案会改变构件组合或生成物时提出。

### D7. 生成纪律：占位、自证、交付说明

- 无法获得的配置值写 `# TODO(cu-create)`，不写猜测默认值。
- 自证顺序 `mvn validate` → `mvn compile`；无数据库环境时 MySQL 相关验证标为未验证。
- 产出 `CU-CREATE.md` 记录：所选路径、构件清单、全部占位项、已验证与未验证项。

### D8. 触发范围为人工指读

技能不依赖自动识别。`SKILL.md` 的使用前提声明为「接入方让 AI 读取本文件」；若未来被安装到全局技能目录，frontmatter 描述也必须限定为「当用户要求把 kewen-framework 接入一个 Spring Boot 项目时」，避免在框架日常开发任务中误触发。

## Risks / Trade-offs

- [R1] 框架演进后技能与文档参考脱节 → 技能不复制事实，只引用文件；清单从受脚本校验的 `docs/application.yml` 派生。可选的 `scripts/check-skill-facts.sh`（校验技能引用的路径与构件坐标存在）留待后续变更。
- [R2] sample 中的演示代码被误带进生成物 → `generate.md` 明确列出保留/删除清单（保留启动类、配置结构与必需 Bean；删除演示控制器、演示数据与演示配置段）。
- [R3] AI 过度生成多模块或多余文件 → 生成物为固定白名单，单模块为硬约束。
- [R4] 接入方 `settings.xml` 的 `mirrorOf=*` 吞掉 Shibboleth 仓库 → 依赖形状清单中显式提示该风险。
- [R5] 未配置数据库时无法端到端验证 → 以 `mvn compile` 为上限并在 `CU-CREATE.md` 如实标注，不假装验证通过。
- [R6] 技能名 `cu-create` 与第二期存量接入入口的命名关系 → 本期不处理，第二期可新增入口或改名，不影响本设计结构。

## Migration Plan

纯文档新增，无运行时迁移。回滚为删除 `skills/cu-create/` 与 README 导航中的一行。
