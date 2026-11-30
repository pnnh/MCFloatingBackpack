# Data Model: 氧气罐与氧气管

除「物品接线 / 世界空气 API」外尽量纯逻辑，可单元测试。

## OxygenCapacity（纯逻辑）

| `BackpackTier` | 容量（次数） |
|---|---|
| LEATHER | 8 |
| IRON | 16 |
| GOLD | 32 |
| DIAMOND | 64 |
| NETHERITE | 128 |

- `forTier(tier)`：`null` → 按 LEATHER。
- 与液体罐容量表无关；氧气**不**进入 `FluidKind` / `FluidStore`。

## OxygenOps（纯逻辑）

```text
fill(amount, capacity) → (next, added)
  added = amount >= capacity ? 0 : 1
  next  = amount + added          # 保证 next ≤ capacity

use(amount) → (next, used)
  used = amount >= 1 ? 1 : 0
  next = amount - used
```

- 不在此层处理「是否水下 / 是否需要空气」——那是 `OxygenPlanner` 的输入。

## OxygenPlanner（纯逻辑）

输入（抽象，无 Minecraft 类型）：

| 字段 | 含义 |
|---|---|
| `hasBackpack` | 是否解析到 B 键背包且未保护 |
| `protectedBackpack` | 有引用但 `BackpackGate` 拒 |
| `hasTank` | 下方区有氧气罐 |
| `amount` / `capacity` | 当前氧量与上限 |
| `underWater` | 是否在水下 |
| `needsAir` | 是否需要补气（空气未满且会耗气） |

输出：`Action { FILL, USE, NONE }` + `Notice` + 提交后的 `nextAmount`（仅 FILL/USE 且成功时与 Ops 一致）。

| 序 | 条件 | 结果 |
|---|---|---|
| 1 | 无背包 | `NONE` + `NO_BACKPACK` |
| 1' | 被保护 | `NONE` + `BACKPACK_PROTECTED` |
| 2 | 无下方氧气罐 | `NONE` + `NO_TANK` |
| 3 | 水下且不需要空气 | `NONE` + `AIR_FULL` |
| 4 | 水下且氧量 = 0 | `NONE` + `EMPTY` |
| 5 | 水下且氧量 ≥ 1 且需要空气 | `USE`（−1）；若之后为 0 可附带 `EMPTY_NOW`（可选，规格不强制） |
| 6 | 非水下且已满 | `NONE` + `FULL` |
| 7 | 非水下且未满 | `FILL`（+1）；若之后满可附带 `FULL_NOW`（可选） |

## OxygenBar（纯逻辑）

- 几何对齐 `TankBar`：`WIDTH=3`、`HEIGHT=16`、`OFFSET=1`、底色 `COLOR_BACKING=0xFF1A1A1A`。
- `fillPixels(amount, capacity, height)`：同 `TankBar.fillPixels`。
- 状态：`ENABLED`（正常填充色）/ `DISABLED`（灰色空条：填充 0，边或条用灰）。

## 物品

| 物品 | 注册名 | 类 | 说明 |
|---|---|---|---|
| 氧气罐 | `oxygen_tank` | `OxygenTankItem` | 无档、无组件、`stacksTo(1)` |
| 氧气管 | `oxygen_pipe` | `OxygenPipeItem` | 同上；右键灌/用 |

- 显示名：`item.mcfloatingbackpack.oxygen_tank` / `oxygen_pipe`——**无**档位前缀。

## BackpackContents（改）

- 新增分量 `int oxygen`（≥ 0；缺省 0）。
- 磁盘：`optionalFieldOf("oxygen", 0)`，位于 `fluids` 与 `data_revision` 之间（或 `fluids` 后、修订前）。
- 网络：`STREAM_CODEC` 在 `fluids` 之后写/读 `VAR_INT`（`ByteBufCodecs.VAR_INT`）。
- `normalize` / `fit` / `withDataRevision` / `empty` 与全部调用点带上该字段。
- `data_revision` 盖章 **9**。

## BackpackInventory（改）

- `oxygen()` / `setOxygen(int)`；`toContents` / `fromContents` 往返。
- `hasOxygenTank()`：扫下方区是否含氧气罐物品。
- 容量：`OxygenCapacity.forTier(tier())`；`tier()` 仍为 `byCapacity(baseCapacity)`。

## 放入（ToolSingleRules）

- `targetArea = BOTTOM`；`isKind = 氧气罐`。
- 左/右/主区：规则返回 OK（可存放）；仅下方互斥。
- 与液体罐、快捷访问、光源等并列，互不替代。

## 状态与残留

```text
[无罐] amount 可为 >0（残留）──管子禁用──灰空条
   │ 放入下方罐
   ▼
[有罐] 管子可用──量条按 amount/capacity
   │ 取出罐
   ▼
[无罐] amount 保留；仍禁用
```

升档：`capacity` 变大；`amount` 不变（已 ≤ 旧容量则自动 ≤ 新容量）。
