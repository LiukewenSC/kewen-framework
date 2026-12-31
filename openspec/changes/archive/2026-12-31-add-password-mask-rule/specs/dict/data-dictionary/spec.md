# Spec Delta

## MODIFIED Requirements

### Requirement: 脱敏规则由可扩展策略提供

展示脱敏 MUST 由可替换的规则策略执行，策略按规则类型接收脱敏配置并把原始字符串转换为脱敏字符串。系统 MUST 内置 `PHONE`、`EMAIL`、`NAME`、`ID_CARD`、`CUSTOM` 与 `PASSWORD` 六种规则；宿主声明支持自定义规则类型的策略后，对应规则 MUST 可用于定义新增与修改；未注册规则类型 MUST 在定义校验时被拒绝。规则策略 MUST NOT 与具体存储或加密实现绑定。

#### Scenario: 内置规则类型可用于定义配置

- **WHEN** 定义提交内置六种规则类型之一及合法配置
- **THEN** 定义校验通过并持久化规则配置

#### Scenario: 宿主自定义规则类型扩展

- **WHEN** 宿主注册支持新规则类型的策略并提交该规则类型的展示加密配置
- **THEN** 定义校验通过且读取脱敏值时调用该策略完成转换

#### Scenario: 未注册规则类型被拒绝

- **WHEN** 定义提交未内置且未由宿主策略支持的规则类型
- **THEN** 返回业务错误且不产生或修改定义

### Requirement: 内置脱敏规则按规则类型转换值

内置脱敏规则 MUST 以 `*` 作为掩码字符，被隐藏的每个字符替换为一个 `*`（按原字符数计）。`PHONE` 保留前 3 与后 4 字符，总长不超过 7 时全掩码；`EMAIL` 在本地部分与域名均非空时保留本地部分首字符与 `@` 后域名，本地部分其余字符补 `*`，本地部分长度为 1 时本地字符也掩码为 `*`，缺少 `@` 或本地部分/域名为空时全掩码；`NAME` 保留首字符，长度为 1 时全掩码；`ID_CARD` 保留前 6 与后 4 字符，总长不超过 10 时全掩码；`CUSTOM` 要求 `prefix`、`suffix` 均为非负整数且二者之和大于 0，长度大于二者之和时保留首 `prefix` 与尾 `suffix` 字符、中间补 `*`，长度不大于二者之和时全掩码；`PASSWORD` 隐藏全部字符，按原字符数逐个替换为 `*` 且不保留任何明文字符；非 `CUSTOM` 规则 MUST NOT 携带非空 `prefix` 或 `suffix`。

#### Scenario: PHONE 规则脱敏

- **WHEN** 对 `13800138000` 与 `1234567` 应用 `PHONE` 规则
- **THEN** 分别得到 `138****8000` 与 `*******`

#### Scenario: EMAIL 规则脱敏

- **WHEN** 对 `alice@example.com`、`a@example.com` 与 `not-an-email` 应用 `EMAIL` 规则
- **THEN** 分别得到 `a****@example.com`、`*@example.com` 与 `************`

#### Scenario: NAME 规则脱敏

- **WHEN** 对 `张三`、`欧阳娜娜` 与 `李` 应用 `NAME` 规则
- **THEN** 分别得到 `张*`、`欧***` 与 `*`

#### Scenario: ID_CARD 规则脱敏

- **WHEN** 对 `110101199001011234` 与 `1234567890` 应用 `ID_CARD` 规则
- **THEN** 分别得到 `110101********1234` 与 `**********`

#### Scenario: CUSTOM 规则脱敏与边界

- **WHEN** 对 `abcdef` 与 `abc` 应用 `prefix=1, suffix=2` 的 `CUSTOM` 规则
- **THEN** 分别得到 `a***ef` 与 `***`

#### Scenario: PASSWORD 规则脱敏

- **WHEN** 对 `abc123`、`a` 与空串应用 `PASSWORD` 规则
- **THEN** 分别得到 `******`、`*` 与空串
- **AND** 结果中不包含任何原值字符

#### Scenario: CUSTOM 规则配置非法被拒绝

- **WHEN** `CUSTOM` 规则的 `prefix` 或 `suffix` 为空、为负数或二者之和为 0，或非 `CUSTOM` 规则携带非空 `prefix`/`suffix`
- **THEN** 定义校验返回业务错误且不产生或修改定义

#### Scenario: PASSWORD 规则配置非法被拒绝

- **WHEN** `PASSWORD` 规则携带非空 `prefix` 或 `suffix`
- **THEN** 定义校验返回业务错误且不产生或修改定义
