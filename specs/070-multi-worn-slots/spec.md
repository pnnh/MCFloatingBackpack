# Feature Specification: 同槽位类型多只浮动背包

**Feature Branch**: `070-multi-worn-slots`  
**Created**: 2026-11-30  
**Status**: Implemented  
**Input**: User description: "放开饰品同槽位类型只能一只浮动背包的限制，便于联合背包挂更多穿戴包；联合背包自身仍同类型至多一只；B/背部/16 上限不变"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 多格饰品槽可放多只浮动背包 (Priority: P1)

玩家（或整合包）把 Curios / Accessories 的某一槽位类型调成多格后，可以把多只浮动背包放进该类型的不同格；第二只不再被拒绝。

**Why this priority**: 本 feature 的直接目标；联合背包依赖穿戴区枚举到更多包。

**Independent Test**: `charm`（或 `back` / `floating_backpack`）设为 ≥2 格；先后放入两只不同档浮动背包，两只都在；联合面板（若穿着联合背包）能看到两只标签（档位允许且未超 16）。

**Acceptance Scenarios**:

1. **Given** 某槽位类型有 ≥2 个真实格且兼容档位为 FULL，**When** 玩家先后放入两只浮动背包到该类型不同格，**Then** 两只都放得进。
2. **Given** 同上已有两只，**When** 按 `B`，**Then** 打开的仍是查找顺序中的第一只穿戴浮动背包；另一只保留、不丢失。
3. **Given** 档位不是 FULL，**When** 放入多只，**Then** 行为与改动前一致（本模组适配未强制限制）。

---

### User Story 2 - 联合背包仍同类型至多一只 (Priority: P1)

即使专用槽 `floating_backpack` 被做成多格，同一槽位类型里仍只能放一只联合背包；普通浮动背包不受此条限制。

**Why this priority**: 用户明确要求；且现状联合物品未挂 061 的 `canEquip`，多格时需主动补上。

**Independent Test**: 多格 `floating_backpack`；先放一只联合背包，再放第二只联合背包应失败；同类型另格放浮动背包应成功。

**Acceptance Scenarios**:

1. **Given** `floating_backpack`（或联合背包可进入的其它同类型多格）已有一只联合背包，**When** 再放入另一只联合背包到同类型另一格，**Then** 放不进。
2. **Given** 同类型已有一只联合背包，**When** 放入一只普通浮动背包到另一格，**Then** 放得进。
3. **Given** 已用命令等方式放入两只联合背包，**When** 按 `U`，**Then** 仍按现有规则取最高档（同档取搜索序最前）；不删除、不移动已有物品。

---

### User Story 3 - 既有查找与联合上限不变 (Priority: P2)

`B`、背部渲染、自动拾取与移动工具等仍只作用「第一只」；联合成员仍最多 16、顺序仍为穿戴→副手→物品栏。

**Why this priority**: 明确非目标，防止范围蔓延。

**Independent Test**: 胸甲 + 多格 charm 多只包时，`B`/背部与改动前同一套顺序；穿戴区超过 16 只可连接包时仍出现 +n / 超 cap 计数。

**Acceptance Scenarios**:

1. **Given** 多只穿戴浮动背包，**When** 使用依赖「按 B 的那只」的功能（面板、管子、灯笼等），**Then** 目标与改动前一致。
2. **Given** 穿着联合背包且穿戴区有多于 16 只可连接的浮动背包，**When** 打开联合界面，**Then** 仍最多连接 16 只，超出计入既有「超上限」提示。

---

### Edge Cases

- 只限制**放入**；不在 tick 清理；命令/创造绕过的多只联合背包保留。
- 装饰格（cosmetic）不计入联合背包的「已有一只」。
- 跨槽位类型：`back` 与 `charm` 各放多只浮动背包均允许；联合背包仍主要在专用槽（既有 tag），本 feature 不扩大联合背包可进入的槽位类型。
- 不改变启动开关、槽位数据文件默认格数。

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: FULL 兼容下，Curios / Accessories 的同一槽位类型中，**普通浮动背包**不得再因「该类型已有另一只浮动背包」而被拒绝放入。
- **FR-002**: FULL 兼容下，同一槽位类型中，**联合背包**在该类型其它真实格已有联合背包时，必须拒绝再放入；计数只认联合背包，不把普通浮动背包算作「已有联合」。
- **FR-003**: 限制仅在放入时判定；不得删除或移动槽内已有物品。
- **FR-004**: `BackpackRef.resolve` / 穿戴第一只 / 背部渲染的查找顺序与语义必须保持与改动前一致。
- **FR-005**: 联合成员采集顺序与 `MAX_MEMBERS = 16` 必须保持不变。
- **FR-006**: 不得新增网络协议包或背包存档字段（无需升协议号或数据修订，除非实现阶段证明必须——默认不升）。
- **FR-007**: 非 FULL 时本模组不得新增更严的放入限制（与 061 一致：适配关闭则不拦）。
- **FR-008**: 产品文档（README 中英文）必须改为：浮动背包同类型可多只；联合背包同类型仍至多一只；并说明 `B` 仍只认第一只。

### Key Entities

- **普通浮动背包**: 五档 `FloatingBackpackItem`；可进入 back / charm / floating_backpack（既有 tag）。
- **联合背包**: 五档 `CombinedBackpackItem`；主要进入 floating_backpack；生效规则仍为最高档。
- **槽位类型**: Curios / Accessories 的 identifier（如 `charm`）；多格时按格下标区分。

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 在多格 `charm`（或等价多格类型）中可验证至少 2 只浮动背包同时装备成功。
- **SC-002**: 在多格专用槽中可验证第 2 只联合背包被拒绝，而第 2 只普通浮动背包被接受。
- **SC-003**: 多穿戴包场景下，`B` 打开的目标与放开前同一查找规则一致（对比测试或游戏内核对）。
- **SC-004**: 既有 061/065/066 相关单元与接线测试在更新断言后全部通过；无协议/修订字面量被无故升高。

## Assumptions

- 「查找顺序」即既有：主手 → 副手 → 胸甲 → Curios(back→专用→charm) → Accessories(同序) → 物品栏；来源内最小下标。
- 联合背包「同类型至多一只」适用于它能进入的饰品槽位类型；胸甲槽由原版单格自然限制。
- 061 规格中「每类一只浮动背包」由本 feature **取代**为上述分流规则；历史 061 文档在实现时改为指向 070 或加勘误说明。
