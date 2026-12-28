# 生成协议

## 骨架对照

每个分支都有一个可运行的示例作为骨架。生成前先读对应 sample 的启动类、`application.yml` 与 pom，再开始写文件。

| 分支 | 骨架 sample |
| --- | --- |
| 基础 Web | `sample/basic-boot-sample/` |
| 注解权限（core） | `sample/auth-core-boot-sample/` |
| 默认 RBAC，无框架登录 | `sample/auth-rbac-boot-sample/` |
| 默认 RBAC + 框架登录 | `sample/auth-rbac-security-boot-sample/` |
| 只要登录 / 单点登录 | `sample/login-boot-sample/` |
| 文件存储 | `sample/storage-boot-sample/` |
| 多租户 | `sample/tenant-boot-sample/` |

## 生成物白名单

只允许生成以下文件，其余一律不产出：

| 文件 | 内容 |
| --- | --- |
| `pom.xml` | parent 自备；import `com.cu.framework:cu-dependencies`；按需的 Shibboleth 仓库；入口构件依赖（版本不写） |
| 应用启动类 | 以对应 sample 的启动类为骨架，保留必要注解与包结构 |
| `application.yml` | 只写接入所需的配置分节；未知值用 `# TODO(cu-create)` 占位 |
| Bean 骨架（`@Configuration`） | 仅 core 与「RBAC 无框架登录」分支必出，以 sample 中的接线类为骨架 |
| SQL 引用说明 | 列出 `relation/*.sql` 的执行顺序；不把 SQL 复制成第二份事实源 |
| `static/login.html` | 仅走框架登录时；从 `sample/login-boot-sample` 的登录页出发，删除演示账号提示与未启用协议的按钮 |

## 从 sample 保留与删除

**保留：**

- 启动类结构与必要的包声明；
- 接线用的 `@Configuration` 类（去掉演示用的假身份来源）；
- `application.yml` 的分节结构（按选中构件裁剪）；
- SQL 执行顺序说明与验证命令。

**删除：**

- 演示控制器（如会议室、部门继承等业务控制器）；
- 演示模型与请求/响应类；
- 演示种子数据（如 `sample.sql`）；
- 示例的独立示例库配置与启动脚本细节（只保留接入方自己的 MySQL 数据源配置）；
- 除 `login.html` 外的演示静态页；
- 演示测试与断言。

## 生成纪律

- 只出单模块；接入方是多模块 Maven 工程时，也只给单模块示例，不生成多模块目录。
- 不搬运示例业务；生成物只解决接入，不提供业务功能。
- 配置值只有确证后才写入；拿不到的写 `# TODO(cu-create)`。
- 生成完成后先 `mvn validate`，再 `mvn compile`；没有数据库环境的，MySQL 端到端验证标为未验证并写原因。

## 交付说明模板

生成完成后，在接入方工程根产出 `CU-CREATE.md`，按下述结构填写：

```markdown
# CU-CREATE 接入记录

## 所选路径
- 权限形态：
- 登录方式：
- 数据源：
- 附加能力：

## 构件清单
（入口构件与关键传递关系，坐标从 pom 现读后填写）

## 占位项
- [ ] `application.yml` 的 `某键`：说明为什么留空

## 验证状态
- [x] `mvn validate`
- [ ] `mvn compile`：结果或未执行原因
- [ ] 数据库端到端：未验证（原因）
```
