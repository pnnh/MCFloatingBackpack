# 契约：放入限制（浮动多只 / 联合同类型一只）

对应 FR-001～FR-003、FR-007。取代 061 契约 [sources-and-limit.md](../../061-worn-backpack-slots/contracts/sources-and-limit.md) 中「每类一只**浮动背包**」一节；061 的 `BackpackRef.Source` / `WornSource` 参数化**仍有效**。

## `SlotLimit`（不变）

```java
static boolean allows(int othersInType, boolean enforced)   // !enforced || othersInType <= 0
```

纯逻辑；070 **不改算法**。调用方从「浮动 canEquip」改为「联合 canEquip」。

## 浮动背包：`BackpackCurioItem` / `BackpackAccessory`

| 项 | 061 | 070 |
|----|-----|-----|
| `canEquip` | 数同类型其它格的 `FloatingBackpackItem.isBackpack`，再 `SlotLimit.allows` | **恒放行**（可删计数循环与 `SlotLimit` import；cosmetic / FULL 短路可一并删） |
| `canEquipFromUse`（Accessories） | `false` | **不变** |
| 注册对象 | 五档浮动 | **不变**（仍 `registerCurio` / `registerAccessory`） |

不 tick 清理；命令/创造放入的多只保留。

## 联合背包：新增 `CombinedCurioItem` / `CombinedAccessory`

镜像 061 浮动路径的结构，计数谓词改为 `CombinedBackpackItem.isCombined`：

```text
canEquip(...):
  entity 空或 cosmetic → true
  !FULL（侧与 entity 一致：CompatConfig / ServerCompatLevels "curios"|"accessories"）→ true
  others = 同 identifier / 同容器类型中，下标 ≠ 目标格，且 isCombined(stack) 的个数
  → SlotLimit.allows(others, true)
  RuntimeException → true
```

Accessories：`canEquipFromUse` 返回 `false`（与浮动一致，避免右键装备）。

### 注册

在既有 `CuriosCompat.registerCurios()` / `AccessoriesCompat.registerAccessories()`（或并列方法，仍由 `FMLCommonSetupEvent` 且仅模组已加载时调用）中，对五档 `ModItems.COMBINED_BACKPACKS` **额外** `registerCurio` / `registerAccessory`。

不扩大联合背包可进入的槽位类型（仍靠既有 item tags / 数据文件）。

## 不变量

- 限制只在**放入**时判断；不删除、不移动已有物品。
- 浮动与联合**互不**占用对方配额。
- 装饰格不计入联合「已有一只」。
- 不升 `DataRevision` / 网络 `versioned`；无新 Payload。
- 主类仍不得在未加载时触达 Curios / Accessories 类型（既有分支不变）。
