# 契约：氧气罐放入、氧气管操作与提示

规则本体见 [data-model.md](../data-model.md)。

## 放入（下方区）

| 路径 | 行为 |
|---|---|
| 服务端 `BackpackClickPayload` | `ToolSingleRules.check(BOTTOM, …, isOxygenTank)`；`DUPLICATE` → 整次拒绝，动作栏/聊天提示 `message.mcfloatingbackpack.limit.oxygen_tank` |
| 客户端 `FloatingPanelInput.refusedByLimit` | 同一调用预判，避免必失败请求 |
| 左 / 右 / 主区 | 不互斥；左/右放入后**不**使管子生效 |

五档主背包均允许放入（无罐档次检查）。同格替换同种允许。

## 管子入口

| 操作 | 入口 | 条件 |
|---|---|---|
| 右键灌气或用气 | `OxygenPipeItem.use()` 主手 | 服务端执行；客户端 `pass`（挥手由结果决定） |
| 左键 | — | **不做**（不取消挖掘、不放置） |
| 潜行 | — | 与非潜行同一套灌/用逻辑（无单独排放） |

分支：`player.isUnderWater()` → 用气，否则灌气。不要求方块射线命中流体。

## 服务端步骤（`OxygenActions`）

1. `BackpackRef.resolve` → `stillValid` → `BackpackGate.acquire`（保护 → 提示并停）。
2. 组 `OxygenPlanner` 输入：`hasOxygenTank`、`oxygen`、`OxygenCapacity.forTier(tier)`、`isUnderWater`、`needsAir`。
3. `needsAir`（与原版溺水同口径）：空气未满，且不能水下呼吸，且无水下呼吸 / 潮涌能量效果。
4. Planner 为 `FILL`/`USE` 时改氧量、`saveInventory`；`USE` 成功则 `setAirSupply(max)`。
5. 提示经 `pipe.Cooldown`（玩家 + notice 种类，20 tick）过滤后 `sendSystemMessage`（带 `message.mcfloatingbackpack.prefix`）。

## 提示键

| Notice | 键 | 中文（示意） |
|---|---|---|
| `NO_BACKPACK` | `message.mcfloatingbackpack.oxygen.no_backpack` | 没有找到浮动背包 |
| `BACKPACK_PROTECTED` | `…oxygen.backpack_protected` | 这个背包是更新版本保存的，暂时不能用 |
| `NO_TANK` | `…oxygen.no_tank` | 背包底部区里没有氧气罐 |
| `FULL` | `…oxygen.full` | 氧气已满 |
| `EMPTY` | `…oxygen.empty` | 没有氧气了 |
| `AIR_FULL` | `…oxygen.air_full` | 不需要补气 |
| `CANNOT_FILL_UNDERWATER` | （若灌气误下水下——Planner 下水下不会走 FILL；可不单独键） | — |

灌气在水下由分支直接走用气路径，故无「水下禁止灌气」独立键；玩家在水下且氧气空、又不需要空气时走 `AIR_FULL` 或 `EMPTY`。陆上满 → `FULL`。

## 计量条（客户端）

- 仅氧气管；`RegisterItemDecorationsEvent` 注册。
- 有主背包且下方有罐：按 `amount/capacity` 填充。
- 否则：灰色空条（禁用）；右键仍无效果（服务端已拒）。
- **不**在面板氧气罐格左侧画条。

## 单元测试覆盖

1. `OxygenCapacity` 五档数值；null → 皮。
2. `OxygenOps` 边界与守恒（fill/use 各 100 组随机后量 ∈ [0, capacity]）。
3. `OxygenPlanner` 判定表逐行（无包/保护/无罐/水下满气/水下空氧/水下用气/陆上满/陆上灌）。
4. `OxygenBar.fillPixels` 与禁用态约定。
5. `ToolSingleRules` 接线：下方重复拒绝；左区不拒。
6. Wiring：协议 `"26"`、修订 9、`STREAM_CODEC` 含 oxygen、`never_trash` 含两 id、装饰器注册、无新 Payload 类型、不改 `PipeItem`/`FluidStore`。
