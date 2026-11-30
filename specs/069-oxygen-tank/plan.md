# Implementation Plan: 氧气罐与氧气管

**Branch**: `069-oxygen-tank` | **Date**: 2026-11-30 | **Spec**: [spec.md](./spec.md)

**Input**: [spec.md](./spec.md)；决策全文 [docs/plan/oxygen-tank.md](../../docs/plan/oxygen-tank.md)

## Summary

新增**单档氧气罐**与**氧气管**：氧量记在背包上（次数），容量跟**主背包档位**（8/16/32/64/128）；罐仅下方区生效；管子右键在非水下灌气、水下补满空气条；计量条画在**物品栏氧气管**左侧（禁用灰空条）。读码后的做法（详见 [research.md](./research.md)）：

1. **背包字段 `oxygen`**（R1、R2）：`BackpackContents` 磁盘可选 + `STREAM_CODEC` 追加 `VAR_INT`；修订 **8→9**，协议 **25→26**；无新 Payload。
2. **放入**（R3）：`ToolSingleRules` 下方至多一件；不改签名；不进 `TankPlacement`。
3. **纯逻辑**（R4）：`OxygenCapacity` / `OxygenOps` / `OxygenPlanner` / `OxygenBar`。
4. **管子**（R5）：`OxygenPipeItem.use` → `OxygenActions`（`BackpackRef` + `BackpackGate` + Planner；水下用气 / 陆上灌气；提示走现有 `pipe.Cooldown`）。
5. **装饰器**（R6）：NeoForge `IItemDecorator` 挂在氧气管上；读 B 键背包组件。
6. **配方**（R7）：罐 = 8 金锭 + 玻璃瓶；管 = 铁 + 玻璃瓶 + 金；两张 16×16 占位图。

## Technical Context

**Language/Version**: Java 21 · NeoForge 21.1.251 / Minecraft 1.21.1

**Primary Dependencies**: 无新增；不引用第三方类型；`DependencyRulesTest` 照常

**Storage**: `BackpackContents.oxygen`（磁盘 + 网络）；`DataRevision.CURRENT` 8→9

**Testing**: JUnit 5：`OxygenCapacityTest`、`OxygenOpsTest`、`OxygenPlannerTest`、`OxygenBarTest`、`OxygenResourcesTest`、`OxygenWiringTest`；历史断言 `CURRENT=8` / `"25"` 改为 9 / `"26"`；游戏内见 [quickstart.md](./quickstart.md)

**Target Platform**: Minecraft 客户端 + 服务端（NeoForge）

**Project Type**: 游戏模组（单工程，服务端权威）

**Performance Goals**: 每次右键 O(1)（一次 resolve + 下方区扫描）；装饰器每帧一次 resolve，无额外网络

**Constraints**: 无新配置、无 mixin/反射、无世界氧气流体；协议 26；修订 9；不改现有液体罐管行为

**Scale/Scope**: 2 物品、约 8 个新类、改 `BackpackContents`/`BackpackInventory`/`ModItems`/点击与语言/标签；约 2 配方 + 2 贴图

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| 原则 | 结论 | 说明 |
|---|---|---|
| I. Overlay Not Screen | ✅ | 不新增 Screen；量条用物品装饰器，不进面板宿主 |
| II. Server Owns Items | ✅ | 灌/用/氧量只在服务端提交；客户端装饰器只读已同步组件；放入规则服务端再判 |
| III. One Feature At A Time | ✅ | 只做氧气罐管；不改水油岩浆奶蜜罐管、不做自动呼吸/HUD |
| IV. Vanilla Path Before Compat | ✅ | 仅原版空气 API 与合成材料；无 `compat/` |
| V. Verify In A Client Session | ⏳ | [quickstart.md](./quickstart.md)；未进游戏的不记完成 |
| VI. Shared Resources Have A Budget | ✅ | 2 张 16×16：实现前后度量 `check_atlas_budget.sh`；未量不声称 |
| VII. Minimal Dependencies | ✅ | 无新依赖；装饰器用 NeoForge 客户端 API |

**Phase 1 后复核**：契约无第三方类型；新存档字段与协议 bump 已写明；管子仍只跟 B 解析。无 Complexity Tracking 条目。

## Research

完整记录见 [research.md](./research.md)。要点：R1 氧量在背包；R2 修订 9 / 协议 26、无新包；R3 `ToolSingleRules`；R4 容量表与 Ops；R5 `isUnderWater` + 空气口径；R6 `IItemDecorator`；R7 配方；R8 隔离液体管；R9 图集度量。

## Project Structure

### Documentation (this feature)

```text
specs/069-oxygen-tank/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── pipe-and-tank.md
│   └── recipes-and-assets.md
└── tasks.md                 # /speckit-tasks，本命令不写
```

### Source Code (repository root)

```text
src/main/java/pnnh/mcfloatingbackpack/
├── oxygen/
│   ├── OxygenCapacity.java          # ★ 档 → 容量
│   ├── OxygenOps.java               # ★ fill / use
│   ├── OxygenPlanner.java           # ★ 判定与提示种类
│   ├── OxygenBar.java               # ★ 量条像素与状态
│   └── OxygenActions.java           # ★ 服务端：找包、改氧量、补气、提示
├── item/OxygenTankItem.java         # ★
├── item/OxygenPipeItem.java         # ★ use()
├── item/ModItems.java               # 改：注册、创造栏
├── inventory/BackpackContents.java  # 改：oxygen 字段 + codec
├── inventory/BackpackInventory.java # 改：oxygen / hasOxygenTank
├── inventory/revision/DataRevision.java  # 改：CURRENT = 9
├── network/BackpackClickPayload.java     # 改：ToolSingleRules 氧气罐
├── network/BackpackNetwork.java           # 改：versioned("26")
├── client/panel/FloatingPanelInput.java  # 改：预判
├── client/oxygen/OxygenPipeDecorator.java # ★ IItemDecorator
└── client/…（注册装饰器的既有客户端入口）

src/main/resources/
├── assets/mcfloatingbackpack/{models,textures}/item/oxygen_{tank,pipe}.*
├── assets/mcfloatingbackpack/lang/{en_us,zh_cn}.json
└── data/mcfloatingbackpack/{recipe/oxygen_*.json,tags/item/never_trash.json}

src/test/java/pnnh/mcfloatingbackpack/
├── oxygen/*Test.java
├── resources/Oxygen*Test.java
└── inventory/revision/DataRevisionTest.java  # 改：9
# 另：所有断言 versioned("25") / CURRENT = 8 的接线测试改为 26 / 9
```

**Structure Decision**: 单工程；氧气独立包 `oxygen/`，不污染 `tank/`/`pipe/` 的液体语义。

## 验证（quickstart）

见 [quickstart.md](./quickstart.md)：单元测试 → 游戏内灌/用/灰条/放入互斥/升档保留/液体管回归。

## Complexity Tracking

无需要论证的违例。`BackpackContents` 再加一个整数分量，与 048 加 `fluids` 同模式。
