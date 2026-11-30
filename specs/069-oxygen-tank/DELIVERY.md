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
| B5 无罐 | 未验证 | 未做左区/取出罐后灰条 |
| B6 无背包 | 未验证 | — |
| B7 互斥 | 未验证 | 未在面板里点第二罐 |
| B8 容量档 | ✅ | 下界合金包 `oxygen:127` 灌一次→**128**；再灌提示 full，仍 128；皮档上限见 B1=8 |
| B9 升档 | 未验证 | 未走锻造台 |
| B10 计量条 | 未验证 | 主观/像素对齐未判（截图未专门核对氧气管装饰器） |
| B11 配方 | 未验证 | 未开工作台 |
| B12 液体回归 | 未验证 | — |

### 图集（宪法 VI）

容器本次启动日志：`Created: 2048x2048x4 …/blocks.png-atlas`（全兼容模组集 + `-PnoJei`）。宽高 **≤ 2048**。说明：官方 `check_atlas_budget.sh` 默认要干净客户端；本条是 **mcfb-c1 实测旁证**，与 069 新增 2 张 16×16 物品贴图后的会话一致。

## 交付摘要

- 物品：`oxygen_tank`、`oxygen_pipe`；氧量字段 `BackpackContents.oxygen`
- 修订 **9**，协议 **26**；无新 Payload
- 下方 `ToolSingleRules` 互斥；管子陆上灌 / 水下补气；`IItemDecorator` 计量条
- 配方：8 金+瓶；铁+瓶+金
- 游戏内：B1–B4、B8 已容器验证；B5–B7、B9–B12 仍待
