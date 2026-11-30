# Quickstart: 多只浮动 / 联合同类型一只

规则见 [contracts/equip-limits.md](./contracts/equip-limits.md)、[contracts/resolve-unchanged.md](./contracts/resolve-unchanged.md)。

## A. 单元测试（不需要游戏）

```bash
./gradlew test --tests 'pnnh.mcfloatingbackpack.inventory.worn.SlotLimitTest' \
  --tests 'pnnh.mcfloatingbackpack.resources.WornSlotsWiringTest'
./gradlew test
```

覆盖点：`SlotLimit` 算法不变；浮动 canEquip 不再 `SlotLimit`；联合五档注册 + `isCombined` 计数 + FULL/cosmetic/异常放行；`CURRENT=9` / `"26"` 未被抬高；`MAX_MEMBERS=16` 字面仍在。

## B. 游戏内（宪法 V）

需 Curios 或 Accessories，并把目标槽位类型调成 ≥2 格（数据包 / 整合包；本模组默认专用槽仍为 1 格，测联合多格时须改数据）。

| 场景 | 步骤 | 预期 |
|---|---|---|
| B1 多浮动 | 多格 `charm`（或 `back`）先后放两只不同档浮动背包 | 两只都在 |
| B2 按 B | 同上后按 `B` | 打开查找序第一只；另一只仍在槽内 |
| B3 联合第二只 | 多格 `floating_backpack` 先放一只联合，再放第二只联合 | 第二只进不去 |
| B4 联合旁浮动 | 同类型已有一只联合，另一格放浮动 | 浮动放得进 |
| B5 超 16 | 穿着联合 + 穿戴区可连接包 >16（多格 charm 等） | 联合界面仍最多 16，+n / 超 cap 提示仍在 |
| B6 非 FULL | 关掉本模组对该饰品模组的 FULL 适配后放多只 | 本模组不额外拦（与 061） |
| B7 回归 | 单格专用槽一只联合 + 物品栏浮动；`U` / 管子跟 B | 与 070 前一致 |

记录：每个场景实际验证了什么；未装饰品模组或未改数据的项写「未验证」。

## C. 图集预算

本 feature **无新贴图**；可不跑 `check_atlas_budget.sh`。若误改 assets，再度量一次。
