# Data Model: 同槽位类型多只浮动背包

本特性**不新增**存档字段、物品组件或网络 Payload。下列为行为与现有实体关系。

## 实体（已有，行为变更）

| 实体 | 标识 | 行为变更 |
|------|------|----------|
| 浮动背包物品 | `FloatingBackpackItem.isBackpack` | 同槽位类型 `canEquip` **不再**按「已有浮动」拒绝 |
| 联合背包物品 | `CombinedBackpackItem.isCombined` | 同槽位类型 `canEquip` **新增**：FULL 下已有联合则拒绝 |
| 槽位类型限制 | `SlotLimit.allows` | 算法不变；调用方从浮动改为联合（及测试） |
| 穿戴解析 | `WornBackpacks` / `BackpackRef` | 不变：`resolve`/`firstWorn` 仍第一只；`allWorn*` 仍全集 |
| 联合成员上限 | `CombinedMembers.MAX_MEMBERS = 16` | 不变；采集仍 `allWorn` |

## 状态机（穿戴尝试）

```
canEquip(floating, slotType, FULL):
  → ACCEPT（本特性后恒放行，不数已有浮动）

canEquip(combined, slotType, FULL):
  others = count(同类型槽位中 isCombined 且非目标格)
  → SlotLimit.allows(others, enforced=true)
     others==0 → ACCEPT
     others>0  → REJECT

canEquip(*, *, cosmetic / exception):
  → ACCEPT（与 061 一致）
```

无 tick 态机；不事后剥离。

## 验证规则（实现应对齐）

1. 仅 FULL 对联合计数；cosmetic 不强制。
2. 浮动与联合互不占用对方「同类型一只」配额（浮动不限数量；联合只数联合）。
3. 无新版本门闸；旧档加载无需迁移。
