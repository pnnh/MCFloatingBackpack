# 070 同槽位类型多只浮动背包 — 交付记录

## T001 基线（实现前）

- 全量测试：`280` 类、`2074` 用例、`0` 失败（`GRADLE_USER_HOME=$HOME/.gradle ./gradlew test --offline`，2026-11-30）
- 协议 / 修订：`DataRevision.CURRENT = 9`，`versioned("26")`（本 feature **不得**抬高）

## 实现后（T016）

- 全量测试：`280` 类、`2077` 用例、`0` 失败（+3 接线断言）
- 协议仍 `"26"`，修订仍 `9`；`CombinedMembers.MAX_MEMBERS = 16` 未改
- 无新贴图

## 游戏内（T019，宪法 V）— 补验 2026-11-30

环境：Docker 容器 `mcfb-c1`（`mcfb-gui-test`），同步当前源码后**仅在容器内**把专用槽改为 2 格（不写回工作区）：

- Curios `floating_backpack.json`：`"size": 2`
- Accessories `floating_backpack.json`：`"amount": 2`

`launch.sh V069070 -PnoJei`。本包无 Curios `charm`（`Unknown curio slot type charm`）。证据 = 聊天日志 + 截图。**AI 自动验证（Linux 软件渲染）**。`curios replace` **绕过** `canEquip`，只能证明「多格能同时持有」与查找行为；GUI 拖入坐标未点准，**不能**单独作为 canEquip 拒绝的铁证。

| 场景 | 结果 | 证据摘要 |
|---|---|---|
| B1 多浮动 | ✅（持有） | `curios replace floating_backpack 0/1` 先后写入皮/铁浮动均成功；索引 `1` 存在 → 多格生效。GUI 拖入未验证 canEquip 路径 |
| B2 按 B | ✅ | 0=皮、1=铁时按 `B` 打开皮包面板（标题/档位为较小皮包网格，截图 `o70-b-with-two.png`）；铁包仍在槽内（未丢失） |
| B3 联合第二只 | 未验证 | 命令可绕过限制；Curios GUI 点击空槽坐标未命中，无「放入被拒」的可靠截图 |
| B4 联合旁浮动 | ✅（持有） | `0=leather_combined`、`1=diamond_floating` 均 replace 成功；`B` 打开钻石浮动面板（`o70-b-combined-plus-floating.png`） |
| B5 超 16 | 未验证 | — |
| B6 非 FULL | 未验证 | — |
| B7 回归 | 部分 | 单专用槽场景未单独回归；本次多格下 `B`/联合+浮动共存见上 |

### 实现侧（非游戏）

接线测试已锁：浮动 `canEquip` 无 `SlotLimit`；联合 `CombinedCurioItem`/`CombinedAccessory` + 五档注册；`MAX_MEMBERS=16`、协议 26、修订 9。

## 交付摘要

- 浮动：`BackpackCurioItem` / `BackpackAccessory` 的 `canEquip` 恒 true（Accessories 仍 `canEquipFromUse=false`）
- 联合：新增 `CombinedCurioItem` / `CombinedAccessory`，同类型数 `isCombined` + `SlotLimit.allows`；`registerCurios` / `registerAccessories` 注册五档
- 文档：README / README_CN；061 勘误指向 070
- 游戏内：B1/B2/B4（命令持有 + B 查找）已容器验证；B3 canEquip 拒绝、B5–B7 仍待 GUI/人工
