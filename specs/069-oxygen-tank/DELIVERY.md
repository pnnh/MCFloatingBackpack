# 069 氧气罐与氧气管 — 交付记录

## T001 基线（实现前）

- 全量测试：`273` 类、`2044` 用例、`0` 失败（`GRADLE_USER_HOME=$HOME/.gradle ./gradlew test --offline`，2026-11-30）
- 图集：`check_atlas_budget.sh` 未量到（当时没有跑着的客户端 / `latest.log` 无 `blocks.png-atlas` Created 行）。未量不声称达标。

## 实现后（T028）

- 全量测试：`280` 类、`2073` 用例、`0` 失败
- 图集：仍未在本机跑起客户端度量；**未验证**（宪法 VI）。新增 2 张 16×16 物品贴图。

## 游戏内（T029，宪法 V）

本会话未开 `runClient`。quickstart B1–B12 **全部未验证**。单元测试与接线测试已覆盖 Planner / Ops / Capacity / Bar / 资源 / 接线。

## 交付摘要

- 物品：`oxygen_tank`、`oxygen_pipe`；氧量字段 `BackpackContents.oxygen`
- 修订 **9**，协议 **26**；无新 Payload
- 下方 `ToolSingleRules` 互斥；管子陆上灌 / 水下补气；`IItemDecorator` 计量条
- 配方：8 金+瓶；铁+瓶+金
