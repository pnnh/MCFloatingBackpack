# 069 氧气罐与氧气管 — 交付记录

## T001 基线（实现前）

- 全量测试：`273` 类、`2044` 用例、`0` 失败（`GRADLE_USER_HOME=$HOME/.gradle ./gradlew test --offline`，2026-11-30）
- 图集：`check_atlas_budget.sh` 未量到（当时没有跑着的客户端 / `latest.log` 无 `blocks.png-atlas` Created 行）。未量不声称达标。

## 实现后（T028）

- 全量测试：`280` 类、`2073` 用例、`0` 失败
- 图集：见下方容器验证（补验）。

## 游戏内（T029，宪法 V）— 补验 2026-11-30

环境：Docker 容器 `mcfb-c1`（镜像 `mcfb-gui-test`，arm64 + Xvfb + llvmpipe），`AIGUI_CONTAINER=mcfb-c1`，`launch.sh V069070 -PnoJei`；世界 `New World`；「使用」键临时绑 `U`。证据 = `latest.log` `[CHAT]` + 截图（`$TMPDIR/mcfb-ai-gui/shots/`，不进仓库）。**AI 自动验证（Linux 软件渲染，非真机）**。

| 场景 | 结果 | 证据摘要 |
|---|---|---|
| B1 灌气 | ✅ | 陆上氧气管 `U`：`oxygen` 0→1→…→**8**；再按提示 `[Floating Backpack] The oxygen tank is full`，氧量仍 8 |
| B2 用气 | ✅ | 生存潜水空气不足时 `U`：氧量 7→6；`Air` −18s→**181s**（补满空气） |
| B3 空气已满 | ✅ | 水下 `Air=300` 时 `U`：提示 `You do not need air`；氧量不变 |
| B4 水下空氧 | ✅ | `oxygen:0` 水下 `U`：提示 `No oxygen left` |
| B5 无罐 | ✅ | 补验（2026-12-11，`mcfb-c1`）：罐在左区且 `oxygen:4` 时按 `U`，`[CHAT]` 提示 `Your backpack has no oxygen tank in its bottom area`，氧量仍 4，快捷栏管子显示灰空条；面板将罐移回下方区后按 `U` 氧量增至 `5` |
| B6 无背包 | ✅ | 补验（2026-12-11，`mcfb-c1`）：清包只留氧气管按 `U`，`[CHAT]` 提示 `No floating backpack found`，快捷栏管子显示灰空条 |
| B7 互斥 | ✅ | 补验（2026-12-11，`mcfb-c1`）：生存模式开 `E`+`B`，拿起第二个罐点下方空位被拒（`[CHAT]` 提示 `This backpack already has an oxygen tank in its bottom area`，格子不变），点已有罐格子同格替换成功 |
| B8 容量档 | ✅ | 下界合金包 `oxygen:127` 灌一次→**128**；再灌提示 full，仍 128；皮档上限见 B1=8 |
| B9 升档 | ✅ | 补验（2026-12-11，`mcfb-c1`）：`oxygen:5` 皮革包+哨兵模板+铁块在锻造台升为铁背包，NBT 确认 `oxygen: 5` 保留；随后连续按 `U` 灌气突破 8 并在 **16** 提示 `The oxygen tank is full` |
| B10 计量条 | 部分（客观 ✅，像素需真机） | 补验（2026-12-11，`mcfb-c1`）：面板开启与关闭时快捷栏均可见 `4/8` 半满蓝条，B5/B6 无罐无包均呈灰空条；容器 854×480 软件渲染下不代替真机判断**缩进不超出格子边框的像素级对齐** |
| B11 配方 | ✅ | 补验（2026-12-11，`mcfb-c1`）：工作台摆 8 金锭+中心玻璃瓶合成 `oxygen_tank`，竖列 铁锭/玻璃瓶/金锭 合成 `oxygen_pipe`，均正常产出并取入物品栏 |
| B12 液体回归 | ✅ | 补验（2026-12-11，`mcfb-c1`）：水管+皮革水罐对水源方块按 `U` 吸水，NBT `fluids` 为 `{water: 1000}`，快捷栏水罐计量条正常 |

> 说明：2026-12-11 补验同样在 Docker 容器 `mcfb-c1`（`launch.sh V030 -PnoJei`，`New World`）完成，属 **AI 自动验证（Linux 软件渲染，非真机）**。

### 图集（宪法 VI）

容器本次启动日志：`Created: 2048x2048x4 …/blocks.png-atlas`（全兼容模组集 + `-PnoJei`）。宽高 **≤ 2048**。说明：官方 `check_atlas_budget.sh` 默认要干净客户端；本条是 **mcfb-c1 实测旁证**，与 069 新增 2 张 16×16 物品贴图后的会话一致。

## 交付摘要

- 物品：`oxygen_tank`、`oxygen_pipe`；氧量字段 `BackpackContents.oxygen`
- 修订 **9**，协议 **26**；无新 Payload
- 下方 `ToolSingleRules` 互斥；管子陆上灌 / 水下补气；`IItemDecorator` 计量条
- 配方：8 金+瓶；铁+瓶+金
- 游戏内：B1–B9、B11–B12 已在容器 `mcfb-c1` 验证通过；B10 条显隐与状态变化已容器验证，像素级缩进对齐及主观观感、潮涌能量/水下呼吸药水留待真机确认
