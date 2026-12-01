# Feature Specification: `keep` 标签禁止 Ctrl 快速转出

**Feature Branch**: `071-keep-tag`  
**Created**: 2026-12-01  
**Status**: Implemented  
**Input**: 玩家希望某些物品留在背包里，不被 Ctrl+点击/拖动快速转走；仅普通点击拿起再放下。

## User Scenarios & Testing

### User Story 1 - 面板 Ctrl 转出跳过保留类 (Priority: P1)

玩家用标签管理器给「钻石」打上预设 `keep`。在面板上对该格 Ctrl+点击或 Ctrl+拖过，钻石不动；其它未标记格子照常转出。

**Independent Test**: 打上 `keep` 后 Ctrl 转出无变化；去掉标签后可转出。

**Acceptance Scenarios**:

1. **Given** 主区域有圆石（`keep`）与泥土（无标签），**When** Ctrl+点击圆石，**Then** 圆石仍在面板。
2. **Given** 同上，**When** Ctrl+拖过两格，**Then** 只有泥土转出，圆石仍在。
3. **Given** 打开箱子，**When** Ctrl+点击带 `keep` 的格，**Then** 仍跳过（不进箱子）。

### User Story 2 - 普通操作与转入不受影响 (Priority: P1)

**Acceptance Scenarios**:

1. **Given** 带 `keep` 的格，**When** 普通左键拿起再放到物品栏，**Then** 成功。
2. **Given** 物品栏有同类型物品，**When** Ctrl+点击转入面板，**Then** 仍可转入。

## Requirements

- **FR-001**: 预设 id 必须为 `keep`；中文「保留」、英文 `Keep`；列入 `PresetTags`（非分类，同 `quick`）。
- **FR-002**: 标签按背包 `ItemTags` 的**物品类型**生效。
- **FR-003**: 仅拦面板 → 物品栏 / 打开的容器的 Ctrl 快速转移（含「全部」标签；成员用各自 `tags()`）。
- **FR-004**: 跳过静默；拖过多格时继续处理其它格。
- **FR-005**: 服务端必须再判；客户端可预判。
- **FR-006**: 不升协议号、不升 `DataRevision`；无新 Payload。

## Assumptions

- 不能「只留一叠、同种其它叠仍可 Ctrl 转」。
- 不改 Z 快捷访问、网络终端 Ctrl、垃圾桶 Ctrl 恢复。

## Success Criteria

- **SC-001**: 单元与接线测试覆盖 `KeepTransfer`、Preset、服务端/客户端跳过。
- **SC-002**: 011/012 文档有【071 修订】指向本规格。
