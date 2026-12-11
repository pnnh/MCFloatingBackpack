# DELIVERY: 071-keep-tag

**Status**: Implemented（代码与单元/接线测试完成；游戏内 Ctrl 场景可选手测）

## 交付摘要

- 预设 `keep`（保留 / Keep）
- `KeepTransfer.blocksQuickOut`
- 服务端转出跳过；客户端面板起手/推进跳过
- 「全部」用成员背包自己的 `tags()`
- 协议仍为当前值（未 bump）

## 验证

- `./gradlew test`（2026-12-01）：`KeepTransferTest`、`PresetTagsTest`、`KeepTransferWiringTest`、`ExtensionTagsResourcesTest` 通过（BUILD SUCCESSFUL）
- **AI 自动验证（2026-12-11，容器 `mcfb-c1`，Linux 软件渲染，非真机）**（`launch.sh V030 -PnoJei`，生存模式 `New World`）：
  1. **打 `keep` 标签**：✅ 打开面板与标签管理器，选中圆石并在下拉匹配 `Keep (keep)` 后成功打标（`tags: {"minecraft:cobblestone": ["keep"]}`）。
  2. **面板内 Ctrl+点击转出**：✅ 对主区域 16 个圆石执行 `Control_L+click`，截图与 NBT 确认圆石留在背包主区域未转出。
  3. **普通左键移出**：✅ 普通左键拿起圆石放到物品栏 `hotbar.1`（`Slot: 1b`）成功。
  4. **物品栏 Ctrl+点击转入**：✅ 对 `hotbar.0` 的 8 个圆石执行 `Control_L+click`，截图与 NBT 确认 8 个圆石转入背包主区域。
- **需真机确认**：macOS 真机下 `Command`/`Control` 修饰键快速转出/转入的键位触发与连续操作手感。

## 关联勘误

- [011](../011-ctrl-quick-transfer/spec.md) 【071 修订】
- [012](../012-ctrl-transfer-to-open-container/spec.md) 【071 修订】
