# 契约：查找与联合上限（明确不改）

对应 FR-004、FR-005、FR-006；User Story 3。

## 必须保持的字面/语义

| 符号 / 行为 | 要求 |
|-------------|------|
| `BackpackRef.resolve` / `WornBackpacks.resolvePlayer` | 穿戴区仍只取各来源中**第一只**浮动背包；顺序与改动前相同 |
| `BackpackBackLayer` / 背部 | 同源第一只 |
| `WornBackpacks.allWornPlayer`（及联合采集入口） | 仍枚举**全部**穿戴格中的可连接包 |
| `CombinedMembers.MAX_MEMBERS` | 仍为 **16** |
| `DataRevision.CURRENT` | 仍为 **9**（069）；本 feature 不得改为其它值 |
| `BackpackNetwork` 协议字面 | 仍为 **`"26"`**；不得升高 |
| 无新 `CustomPacketPayload` | 本 feature 零新增 |

## 接线测试期望（实现期）

- `WornSlotsWiringTest`：浮动路径**不再**断言 `SlotLimit.allows`；改为断言浮动 `canEquip` 恒真或无 `SlotLimit` / 无 `isBackpack` 计数循环。
- 新增（或同文件扩展）：联合 `CombinedCurioItem` / `CombinedAccessory` 含 `SlotLimit.allows`、`CombinedBackpackItem.isCombined`、cosmetic / FULL / catch→true、`canEquipFromUse` false；五档联合已注册。
- `SlotLimitTest`：保留；可注明调用方现为联合。
- 协议/修订相关测试：字面量不得被本 feature 改动。
