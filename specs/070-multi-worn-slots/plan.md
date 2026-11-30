# Implementation Plan: 同槽位类型多只浮动背包

**Branch**: `070-multi-worn-slots` | **Date**: 2026-11-30 | **Spec**: [spec.md](./spec.md)

**Input**: [spec.md](./spec.md)；决策 [docs/plan/multi-worn-slots.md](../../docs/plan/multi-worn-slots.md)

## Summary

放开 061「同槽位类型只能一只**浮动背包**」：FULL 下多格 charm/back/专用槽可同时放多只浮动包，便于联合背包从穿戴区挂更多成员。**联合背包**同类型改为显式至多一只（061 未对其注册 `canEquip`）。`B`/背部/resolve 第一只、`MAX_MEMBERS=16`、协议 26、修订 9 **均不动**。

做法（见 [research.md](./research.md)）：

1. **浮动**（R1）：`BackpackCurioItem` / `BackpackAccessory` 的 `canEquip` 恒放行；Accessories `canEquipFromUse=false` 保留。
2. **联合**（R3）：新增 `CombinedCurioItem` / `CombinedAccessory`，计数 `CombinedBackpackItem.isCombined` + 复用 `SlotLimit.allows`；在 `registerCurios` / `registerAccessories` 注册五档联合。
3. **测试与文档**（R5、R6）：改 `WornSlotsWiringTest`；README 中英；061 勘误指向 070。

## Technical Context

**Language/Version**: Java 21 · NeoForge 21.1.251 / Minecraft 1.21.1

**Primary Dependencies**: 可选 Curios / Accessories（既有 `compat/`；不新增第三方库）

**Storage**: N/A（无新存档字段）

**Testing**: JUnit 5：`SlotLimitTest`、更新/扩展 `WornSlotsWiringTest`；游戏内见 [quickstart.md](./quickstart.md)

**Target Platform**: Minecraft 客户端 + 服务端（NeoForge）

**Project Type**: 游戏模组（单工程）

**Performance Goals**: 放入时同类型槽位数 O(n) 计数（n 极小）；无 tick

**Constraints**: 不升协议/修订；不改 resolve / MAX_MEMBERS；不改槽位数据默认格数；无 mixin

**Scale/Scope**: 改 2 个浮动 canEquip 类；新增 2 个联合 canEquip 类；改 2 个 Compat 注册；README + 061 勘误；接线测试

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| 原则 | 结论 | 说明 |
|---|---|---|
| I. Overlay Not Screen | ✅ | 无 Screen / 面板改动 |
| II. Server Owns Items | ✅ | 放入由饰品模组在对应侧询问 canEquip；不事后改槽 |
| III. One Feature At A Time | ✅ | 只改放入限制分流；不改查找/16/协议 |
| IV. Vanilla Path Before Compat | ✅ | 胸甲/物品栏路径不变；改动仅在已有 compat 适配内 |
| V. Verify In A Client Session | ⏳ | [quickstart.md](./quickstart.md)；未进游戏的不记完成 |
| VI. Shared Resources Have A Budget | ✅ | 无新贴图 |
| VII. Minimal Dependencies | ✅ | 无新依赖 |

**Phase 1 后复核**：契约无新第三方类型导入面（仍限 `compat/curios`、`compat/accessories`）；无 Complexity Tracking。

## Research

完整记录见 [research.md](./research.md)。要点：R1 去掉浮动 SlotLimit；R2 不改 resolve/16；R3 联合挂 canEquip；R4 不升协议；R5 061 勘误；R6 接线+游戏验证。

## Project Structure

### Documentation (this feature)

```text
specs/070-multi-worn-slots/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── equip-limits.md
│   └── resolve-unchanged.md
└── tasks.md                 # /speckit-tasks，本命令不写
```

### Source Code (repository root)

```text
src/main/java/pnnh/mcfloatingbackpack/
├── compat/curios/
│   ├── BackpackCurioItem.java       # 改：canEquip 恒放行
│   ├── CombinedCurioItem.java       # ★ 联合 canEquip + SlotLimit
│   └── CuriosCompat.java            # 改：注册五档联合
├── compat/accessories/
│   ├── BackpackAccessory.java       # 改：canEquip 恒放行；canEquipFromUse 保留
│   ├── CombinedAccessory.java       # ★
│   └── AccessoriesCompat.java       # 改：注册五档联合
├── inventory/worn/SlotLimit.java    # 不改算法（联合复用）
└── item/CombinedBackpackItem.java   # 不改（isCombined 已有）

src/test/java/pnnh/mcfloatingbackpack/
├── inventory/worn/SlotLimitTest.java          # 保留
└── resources/WornSlotsWiringTest.java         # 改：浮动/联合断言分流

README.md / README_en.md                       # 改：穿戴多只说明
specs/061-worn-backpack-slots/…                # 勘误或「被 070 取代」链接
```

**Structure Decision**: 单工程；限制逻辑仍关在 `compat/*` + `SlotLimit`；不碰 `WornBackpacks` / `CombinedMembers` / 网络。

## 验证（quickstart）

见 [quickstart.md](./quickstart.md)：单元接线 → 多格浮动 → 联合第二只拒绝 → B/16 回归。

## Complexity Tracking

无需要论证的违例。
