# cu-create-skill Specification

## Purpose

为 kewen-framework 提供一个随仓库分发的接入向导技能：把接入者的需求收敛为构件组合、启动必填项与极简接入代码，并保证生成物的边界、占位与验证状态可核对。

## Requirements

### Requirement: 技能位置与分发形态

技能 MUST 作为版本化文档存放在本仓库 `skills/cu-create/` 下，入口为 `SKILL.md`；技能 MUST NOT 依赖全局安装、网络取数或自动加载机制。`SKILL.md` MUST 声明使用前提为人工让 AI 读取本文件，并声明所有引用路径以本文件所在仓库根为基准解析。

#### Scenario: 接入方在自己的工程中使用技能

- **WHEN** 接入方已 clone 本仓库并让 AI 读取 `skills/cu-create/SKILL.md`
- **THEN** 技能无需任何全局安装即可引导完成接入，且其中引用的仓库文件路径可解析

#### Scenario: 技能在仓库外被单独复制

- **WHEN** `SKILL.md` 被复制到没有对应仓库文件的目录后被执行
- **THEN** 技能按声明的使用前提提示缺少仓库上下文，而不是给出引用失效的接入指引

### Requirement: 采访顺序与提问收敛

技能 MUST 按固定顺序确认四个决策点：权限形态、登录方式、数据源、附加能力；每个问题 MUST 只在答案会改变构件组合或生成物时提出。已能由仓库文档确定的事实 MUST NOT 再向接入者询问。

#### Scenario: 标准接入采访

- **WHEN** 接入者只给出笼统需求（如「帮我接登录和权限」）
- **THEN** 技能先确认权限形态，再根据其结果确认登录方式、数据源与附加能力，而不是一次性抛出全部问题

#### Scenario: 问题失去意义时跳过

- **WHEN** 接入者声明不需要任何权限能力
- **THEN** 技能不再询问权限模型相关问题，只继续登录与附加能力的确认

### Requirement: 需求到构件的映射语义

技能 MUST 将需求语义映射为入口构件，并说明其传递关系与接入者必须自行提供的 Bean；构件坐标、传递依赖与版本 MUST 在每次使用时从仓库内的 pom 文件读取，技能文档 MUST NOT 写死版本号。

#### Scenario: 默认 RBAC 加框架登录

- **WHEN** 接入者接受默认 RBAC 表并需要框架提供的账密或单点登录
- **THEN** 技能选择 `auth-rbac-security-spring-boot-starter` 作为入口，并说明它传递 `auth-rbac-spring-boot-starter` 与 `login-security-spring-boot-starter`

#### Scenario: 自建模型只借注解能力

- **WHEN** 接入者已有自己的用户与角色模型，只想要注解驱动的权限判定
- **THEN** 技能选择 `auth-core-spring-boot-starter`，并明确要求接入者实现 `AuthCurrentUserContextHolder` 与 `AuthMenuHandler` 两个 Bean

#### Scenario: 版本从仓库读取

- **WHEN** 技能生成 pom 片段
- **THEN** 框架版本取自仓库 pom，技能文档自身不出现版本号字面量

### Requirement: 必填清单的分类与严重度

技能 MUST 从 `docs/application.yml` 的必填标记按选中构件过滤生成清单，并按四类组织：依赖形状、配置、代码 Bean、数据。清单 MUST 为每一项标注严重度：缺失导致启动失败，或能启动但功能不可用。依赖树包含 `login-security-spring-boot-starter` 时（包括经其他构件传递），清单 MUST 包含 Shibboleth 仓库声明与 `mirrorOf` 覆盖风险提示。

#### Scenario: 账密登录也需要 Shibboleth 仓库

- **WHEN** 接入者只使用账号密码登录，但依赖树经 `auth-rbac-security-spring-boot-starter` 传递了登录 starter
- **THEN** 必填清单仍包含 Shibboleth 仓库声明，并提示 `settings.xml` 的全局镜像会吞掉该仓库

#### Scenario: 未选能力不出现其配置

- **WHEN** 接入者未选择文件存储能力
- **THEN** 清单不出现七牛存储相关配置项

#### Scenario: 严重度不得混淆

- **WHEN** 清单列出某项必填内容
- **THEN** 该项明确标注为缺失即启动失败或功能不可用，不以统一措辞合并陈述

### Requirement: 生成物边界

技能 MUST 只生成单模块极简工程所需的最小文件集：pom、应用入口类、`application.yml`、按分支追加的 SQL 引用、Bean 骨架与 `login.html`。生成物 MUST 以对应 `sample/*` 为骨架，且 MUST NOT 携带示例的演示控制器与演示数据。走框架登录分支时，`login.html` MUST 作为生成物的一部分给出，因为 starter 不自带登录页。

#### Scenario: 登录分支的生成物

- **WHEN** 接入者选择由框架提供登录
- **THEN** 生成物包含 `login.html`，其来源为对应示例工程中的页面

#### Scenario: 多模块工程只出单模块示例

- **WHEN** 接入者的工程是多模块 Maven 工程
- **THEN** 技能只生成单模块的接入示例，不生成多模块目录结构

### Requirement: 生成纪律与自证

技能 MUST 在无法从接入者处获得配置值时写入 `# TODO(cu-create)` 占位，MUST NOT 写入猜测的默认值。生成完成后技能 MUST 执行 `mvn validate` 与 `mvn compile` 作为自证，并 MUST 将无法执行的验证场景如实标注为未验证。流程结束时 MUST 产出 `CU-CREATE.md`，记录所选路径、全部占位项与验证状态。

#### Scenario: 未知值不放假默认

- **WHEN** 接入者无法提供数据库密码等私密配置
- **THEN** 生成物以 `# TODO(cu-create)` 留空并列入交付说明，不写入示例默认值

#### Scenario: 验证状态如实记录

- **WHEN** 生成物无法在技能执行环境中完成数据库相关验证
- **THEN** `CU-CREATE.md` 将该场景标注为未验证并说明原因，而不是声称已通过

### Requirement: 第一期范围排除

本能力 MUST NOT 包含全局技能安装、存量项目增量接入入口与自动触发机制；存量接入 MUST 作为后续独立变更处理，技能文档 MUST 声明当前只覆盖新建项目的接入。

#### Scenario: 存量项目请求

- **WHEN** 接入者要求把框架增量接入一个已有工程
- **THEN** 技能声明第一期只覆盖新建项目接入，并指出增量接入尚未提供
