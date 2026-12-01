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
- 建议手测：打 `keep` 后 Ctrl 转出不动；普通点击可拿；Ctrl 转入仍可

## 关联勘误

- [011](../011-ctrl-quick-transfer/spec.md) 【071 修订】
- [012](../012-ctrl-transfer-to-open-container/spec.md) 【071 修订】
