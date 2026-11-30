# Research: 氧气罐与氧气管

读本仓库源码与 NeoForge 21.1.251 源码得出；每条标明**已查证**或**未验证**。规格与 [docs/plan/oxygen-tank.md](../../docs/plan/oxygen-tank.md) 无待澄清项。

## R1 氧量放哪（对齐 048 液量）

- **已查证**：`BackpackContents` 已有可选磁盘字段 `fluids` + 手写 `STREAM_CODEC` 末尾追加；液量不在罐物品上，取下罐仍保留。`DataRevision.CURRENT = 8`；主协议 `versioned("25")`。
- **Decision**: 背包级整数 `oxygen`（可补满气泡的次数）。罐与管均无数据组件、`stacksTo(1)`。磁盘 `optionalFieldOf("oxygen", 0)`；网络在 `fluids` 之后追加 `VAR_INT`。
- **Rationale**: 与「取下罐氧量可留、管子不可用」一致；不把氧气塞进 `FluidStore`（不是世界流体，也不进隐藏液体）。
- **Alternatives**: 氧量在罐物品上（违背已确认玩法）；独立数据组件只挂在背包上（多一条路径，与 048 不一致）。

## R2 数据修订与协议

- **已查证**（`DataRevision` 注释、`docs/plan/release-process.md`、048/067/068）：新增存储字段 + 新的会进背包的物品种类 → `CURRENT` 递增；`BackpackContents.STREAM_CODEC` 变更 → 主协议递增（项目惯例，避免新旧客户端同服）。
- **Decision**: `DataRevision.CURRENT` **8 → 9**（注释写明 9 增加氧量字段与氧气罐/管）；`BackpackNetwork` **`versioned("25")` → `"26"`**。`versioned("1").optional()` 不动。
- **不**新增独立 S→C 氧量包：计量条读 B 键背包物品上的 `BACKPACK_CONTENTS`（面板关闭时快捷访问、唱片机已用同一模式）；面板不画罐侧量条，无需 `ClientBackpackView` 镜像。改氧量后 `ref.saveInventory` 写回栈，靠组件同步。
- 历史测试里写死 `CURRENT = 8` / `versioned("25")` 的改为 9 / `"26"`（实现时 grep）。

## R3 放入规则

- **已查证**：下方「某类至多一件」走 `ToolSingleRules`（唱片机、工作台、熔炉、快捷访问）；液体罐另有 `TankPlacement`（档次 + 同种液体互斥 + 容量）。氧气罐**无档次**、五档背包都可放。
- **Decision**: 两处（`FloatingPanelInput.refusedByLimit`、`BackpackClickPayload`）加 `ToolSingleRules.check(BOTTOM, …, isOxygenTank)`；提示 `message.mcfloatingbackpack.limit.oxygen_tank`。不改 `ToolSingleRules` 签名；不进 `TankPlacement`。
- 左/右区可放但不生效（与罐/光源相同）：生效判定 `BackpackInventory.hasOxygenTank()` 只扫下方区。

## R4 容量与运算（纯逻辑）

- **Decision**: `OxygenCapacity.forTier(BackpackTier)` → 皮 8 / 铁 16 / 金 32 / 钻石 64 / 下界合金 128；`tier == null` 时按皮（保守，与罐档次未知时一致）。
- `OxygenOps`：`fill(amount, capacity) → (next, added)` 一次最多 +1 且不超过容量；`use(amount) → (next, used)` 氧量 ≥ 1 才 −1。升档后上限变大，已有量保留；读写时若 `amount > capacity` 则**显示与用气按 capacity 截断感知**，存盘可不立即裁（与 `FluidStore`「旧数据超量不裁」同口径），`fill`/`use` 成功路径保证落在 `[0, capacity]`。
- 背包档次：`BackpackInventory.tier()` ← `BackpackTier.byCapacity(baseCapacity)`（**已查证**）。

## R5 管子操作入口与水下判定

- **已查证**：液体管右键在 `PipeItem.use()`，服务端做事、客户端 `pass`；找包 `BackpackRef.resolve` → `BackpackGate.acquire`（`PipeActions.find`）。
- **Decision**: 新物品 `OxygenPipeItem.use()`（主手）：服务端调用 `OxygenActions.useOrFill`。分支：
  1. `player.isUnderWater()` → **用气**；
  2. 否则 → **灌气**（不要求瞄准流体；不走方块射线）。
- **用气是否需要空气**（与原版溺水同口径，**已查证接口名、未在游戏内联调**）：
  - `getAirSupply() >= getMaxAirSupply()` → 不需要；
  - `canBreatheUnderwater()` 为真，或持有 `WATER_BREATHING` / `CONDUIT_POWER` → 不需要；
  - 否则需要：`setAirSupply(getMaxAirSupply())`，氧量 −1。
- 创造与生存同一套规则（规格 Assumptions）。
- 成功/拒绝均经可复用的 `pipe.Cooldown`（提示 20 tick）发个人聊天（`sendSystemMessage` + 前缀），与 049 一致。

## R6 计量条（ItemDecorator）

- **已查证**：NeoForge `IItemDecorator` + `RegisterItemDecorationsEvent.register(ItemLike, decorator)`；在 `renderItemDecorations` 之后调用；栈计数在 blitOffset+200。
- **已查证**：面板罐条几何在 `TankBar`（宽 3、高 16、色底 `0xFF1A1A1A`）；本 feature **不**在面板罐格画条。
- **Decision**: 客户端注册氧气管装饰器。几何对齐 `TankBar`（物品图标左侧竖条）。纯逻辑 `OxygenBar`：`fillPixels`；可用填充色（如浅蓝 `0xFF4FC3F7`）；禁用态灰色空条（只画底/边，填充 0，灰色 `0xFF666666` 边或整条灰）。
- 装饰器每帧：`BackpackRef.resolve(player)` → 读栈上 `BACKPACK_CONTENTS` 的 `oxygen` + 下方是否有氧气罐 + `tier`→capacity。无玩家/无包/无罐 → 禁用灰空条（残留氧也不显示填充）。
- **未验证**：装饰器与原版耐久条/数字叠层在物品栏与快捷栏的像素对齐——实现时在游戏内看一次。

## R7 配方难度

- **已查证**：金水罐 = 铁水罐 + 8 金锭；水管 = 2 铁锭 + 水桶。
- **Decision**（落实「约金水罐 / 水管」）：
  - **氧气罐**：`AAA` / `ABA` / `AAA`，`A` = 金锭，`B` = 玻璃瓶 → 一次成型，材料档对齐「金步」。
  - **氧气管**：` I ` / ` C ` / ` G `，`I` = 铁锭，`C` = 玻璃瓶，`G` = 金锭 → 水管骨架 + 一锭金抬难度。
- 不加进度文件（项目惯例）。`never_trash` 加入两 id。

## R8 与现有罐管隔离

- **Decision**: 新包 `oxygen/` + `OxygenTankItem` / `OxygenPipeItem`；不改 `PipeKind`、`PipeItem`、`FluidStore`、`TankPlacement` 行为。氧气管不做左键、不做潜行排放。
- 联合面板打开时仍只解析 B 键主背包（`BackpackRef.resolve`，**已查证**联合目标另有 `PanelTargets`，管子/光源/移动工具都用 resolve）。

## R9 图集预算（宪法 VI）

- 新增 2 张 16×16 物品贴图。实现前后各跑 `design/demo/tools/check_atlas_budget.sh` 并记录；未量不声称达标。占位图可用脚本或手绘 16×16，进 `src/main/resources`（不 LFS）。
