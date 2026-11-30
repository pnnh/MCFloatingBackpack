# Quickstart: 氧气罐与氧气管验证

规则见 [contracts/pipe-and-tank.md](./contracts/pipe-and-tank.md)，配方与资源见 [contracts/recipes-and-assets.md](./contracts/recipes-and-assets.md)，类型见 [data-model.md](./data-model.md)。

## A. 单元测试（不需要游戏）

```bash
./gradlew test --tests 'pnnh.mcfloatingbackpack.oxygen.*' --tests 'pnnh.mcfloatingbackpack.resources.Oxygen*'
./gradlew test
```

覆盖点：`OxygenCapacityTest`、`OxygenOpsTest`、`OxygenPlannerTest`、`OxygenBarTest`、`OxygenResourcesTest`、`OxygenWiringTest`（协议 26、修订 9、两处 `ToolSingleRules`、装饰器注册、`STREAM_CODEC`/`CODEC` 含 oxygen、无新 Payload、`never_trash`）。历史接线测试中的 `"25"` / `CURRENT = 8` 已改为 `"26"` / `9`。

## B. 游戏内（宪法 V）

可用创造或命令造包（氧量可写进组件）：

```text
give @s mcfloatingbackpack:leather_floating_backpack[mcfloatingbackpack:backpack_contents={items:[],tools:{bottom:[{id:"mcfloatingbackpack:oxygen_tank",count:1}]},oxygen:0}]
give @s mcfloatingbackpack:oxygen_pipe
give @s mcfloatingbackpack:oxygen_tank
```

| 场景 | 步骤 | 预期 |
|---|---|---|
| B1 灌气 | 陆上主手氧气管右键 | `oxygen` +1；未满可连点至上限（皮 8） |
| B2 用气 | 灌若干后潜水（空气未满）右键 | `oxygen` −1；空气条满 |
| B3 空气已满 | 水下空气满时右键 | 氧量不变；提示不需要补气 |
| B4 水下空氧 | `oxygen:0` 水下右键 | 不补气；提示空 |
| B5 无罐 | 罐移到左区或取出 | 管子无效；物品栏管子为**灰空条**；再放回下方后按残留量可用 |
| B6 无背包 | 丢掉主背包 | 灰空条 + 无效果提示 |
| B7 互斥 | 下方已有罐时再往另一格放罐 | 拒绝；同格替换允许 |
| B8 容量档 | 下界合金背包灌气 | 上限 128；皮为 8 |
| B9 升档 | 皮包装氧后升级铁包 | 氧量保留；上限变 16 |
| B10 计量条 | 面板开/关时看快捷栏管子 | 均可见；半满约半格；禁用灰空 |
| B11 配方 | 工作台合成罐与管 | 与契约一致 |
| B12 回归 | 水管吸水 / 水罐量条 | 与 069 前一致 |

记录：每个场景实际验证了什么；装饰器像素对齐、潮涌能量/水下呼吸药水、联合面板打开时仍跟 B 包等未测项写「未验证」。

## C. 图集预算

```bash
design/demo/tools/check_atlas_budget.sh
```

加贴图前后各一次，宽高 ≤ 2048；结果写入 DELIVERY。
