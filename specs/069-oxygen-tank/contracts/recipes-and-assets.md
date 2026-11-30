# 契约：物品、配方、贴图、语言键、协议

## 协议与修订

| 项 | 值 |
|---|---|
| `DataRevision.CURRENT` | **9**（8→9；氧量字段 + 氧气罐/管） |
| `BackpackNetwork` 主 registrar | **`versioned("26")`**（25→26） |
| 版本检查 registrar | 仍 `versioned("1").optional()` |
| 新 Payload 类型 | **无** |

## 配方

`category`: `misc`；**不加**进度文件。

### 氧气罐 `oxygen_tank`

```text
AAA
ABA
AAA
A = minecraft:gold_ingot
B = minecraft:glass_bottle
```

### 氧气管 `oxygen_pipe`

```text
 I 
 C 
 G 
I = minecraft:iron_ingot
C = minecraft:glass_bottle
G = minecraft:gold_ingot
```

玻璃瓶无 `craftRemainder` 消耗问题（与水桶不同，不会退回）。

## 物品

- `OxygenTankItem` / `OxygenPipeItem`：`stacksTo(1)`；无数据组件。
- 创造栏 `main`：放在液体罐/管附近（实现时跟现有罐管注册顺序相邻）。
- `data/mcfloatingbackpack/tags/item/never_trash.json`：加入 `oxygen_tank`、`oxygen_pipe`。

## 模型与贴图

- `models/item/oxygen_tank.json`、`oxygen_pipe.json`：`parent = minecraft:item/generated`。
- `textures/item/oxygen_tank.png`、`oxygen_pipe.png`：16×16 占位；可用 `design/` 下小脚本生成，产物进 `src/main/resources`（不 LFS）。
- 实现前后各跑一次 `design/demo/tools/check_atlas_budget.sh`，结果写入 DELIVERY。

## 语言键（`en_us.json` / `zh_cn.json`）

| 键 | 英文 | 中文 |
|---|---|---|
| `item.mcfloatingbackpack.oxygen_tank` | Oxygen Tank | 氧气罐 |
| `item.mcfloatingbackpack.oxygen_pipe` | Oxygen Pipe | 氧气管 |
| `item.mcfloatingbackpack.oxygen_tank.tooltip` | Stores air charges in the backpack (B). Capacity follows the backpack tier. | 把空气次数存在按 B 打开的背包里；容量跟背包档位走 |
| `item.mcfloatingbackpack.oxygen_pipe.tooltip` | Right-click: fill above water, refill air underwater. | 右键：非水下灌气，水下补气泡 |
| `message.mcfloatingbackpack.limit.oxygen_tank` | This backpack already has an oxygen tank in its bottom area | 这个背包底部区已经有氧气罐了 |
| `message.mcfloatingbackpack.oxygen.no_backpack` | No floating backpack found | 没有找到浮动背包 |
| `message.mcfloatingbackpack.oxygen.backpack_protected` | This backpack was saved by a newer version and cannot be used yet | 这个背包是更新版本保存的，暂时不能用 |
| `message.mcfloatingbackpack.oxygen.no_tank` | Your backpack has no oxygen tank in its bottom area | 背包底部区里没有氧气罐 |
| `message.mcfloatingbackpack.oxygen.full` | The oxygen tank is full | 氧气已满 |
| `message.mcfloatingbackpack.oxygen.empty` | No oxygen left | 没有氧气了 |
| `message.mcfloatingbackpack.oxygen.air_full` | You do not need air | 不需要补气 |

## 资源 / 接线测试断言

- 2 个物品、2 模型、2 贴图、2 配方、上述语言键、`never_trash` 含两者。
- 配方形状与材料与上表一致。
- `DataRevision.CURRENT == 9`；`versioned("26")`；无 `BackpackOxygenPayload` 之类新 TYPE。
- 源码：`ToolSingleRules` 两处含氧气罐；`OxygenPipeItem.use` 调 `OxygenActions`；客户端注册 `IItemDecorator`；`BackpackContents` 编解码含 `oxygen`。
