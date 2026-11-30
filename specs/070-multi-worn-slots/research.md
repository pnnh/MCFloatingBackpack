# Research: 同槽位类型多只浮动背包

读本仓库源码与 061/065 规格得出；每条标明**已查证**。规格无待澄清项。

## R1 061 限制挂在哪里

- **已查证**：`SlotLimit.allows(others, enforced)`；仅当 `enforced && others > 0` 拒绝。
- **已查证**：`BackpackCurioItem.canEquip` / `BackpackAccessory.canEquip` 只注册在**五档浮动背包**上；计数用 `FloatingBackpackItem.isBackpack`。
- **已查证**：联合背包**未** `registerCurio` / `registerAccessory`，故 061 的「每类一只」**从不作用于联合背包**；默认专用槽 size=1 掩盖了这一点。
- **Decision**: 浮动路径去掉 `SlotLimit` 调用（`canEquip` 对浮动背包恒放行，Accessories 仍保留 `canEquipFromUse = false`）；联合路径**新增**同类 `canEquip`，计数 `CombinedBackpackItem.isCombined`。

## R2 查找与联合成员（故意不改）

- **已查证**：`BackpackRef.resolve` → `WornBackpacks.resolvePlayer` → 穿戴只取各来源中**第一只**；背部 `BackpackBackLayer` 同源。
- **已查证**：`CombinedCandidates` 用 `allWornPlayer`（全部格）；`CombinedMembers.MAX_MEMBERS = 16`。
- **Decision**: 不改 resolve / firstWorn / MAX_MEMBERS / 采集顺序。放开后同类型多只自然进入 `allWorn`，超 16 仍走既有 +n。

## R3 联合「同类型至多一只」挂点

- **Decision**: 在 `CuriosCompat.registerCurios` / `AccessoriesCompat.registerAccessories`（或并列的 `registerCombined*`）对五档联合背包注册 `ICurioItem` / `Accessory`，`canEquip` 逻辑镜像现有浮动实现，但：
  - 计数谓词改为 `CombinedBackpackItem.isCombined`；
  - 仍用 `SlotLimit.allows`（纯逻辑可复用）；
  - FULL 才 enforced；cosmetic / 异常放行；不 tick 清理。
- **Alternatives**: 仅靠数据包 size=1——不满足「整合包改多格」；浮动与联合共用一个 canEquip 再分支——可行，但注册面仍要覆盖联合物品。

## R4 协议与修订

- **Decision**: **不升** `DataRevision`（仍 9）、**不升**协议（仍 26）。无新存档字段、无新 Payload。
- 历史接线测试里「浮动 `SlotLimit.allows`」断言改为「浮动不再调用 / 联合调用」。

## R5 文档与 061 勘误

- README 穿戴段改为：浮动同类型可多只；联合同类型仍至多一只；`B` 仍第一只。
- 061 `spec.md` / `contracts/sources-and-limit.md` / DELIVERY：加勘误或「已被 070 取代」指向，避免后人按旧 US2 实现。

## R6 测试策略

- 纯逻辑：`SlotLimitTest` 保留（联合仍用）；可增「语义注释」。
- 接线：`WornSlotsWiringTest` 更新浮动不再 `SlotLimit`；新增联合注册与 `isCombined` 计数断言。
- 游戏内：多格 charm 两只浮动；多格专用槽第二只联合拒绝、浮动第二只接受（宪法 V，quickstart）。
