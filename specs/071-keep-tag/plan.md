# Implementation Plan: 071-keep-tag

**Branch**: `071-keep-tag` | **Date**: 2026-12-01 | **Spec**: [spec.md](./spec.md)

## Summary

新增预设 `keep`；`KeepTransfer.blocksQuickOut`；服务端 `BackpackQuickTransferPayload` 转出跳过；客户端 `QuickTransferInput` 预判；不升协议。

## Technical Context

- **Language/Version**: Java 21, NeoForge 1.21.1  
- **Testing**: JUnit via `./gradlew test`  
- **Target Platform**: Minecraft 1.21.1 client+server  
- **Project Type**: NeoForge mod  

## Constitution Check

与现有标签/快速转移架构一致；服务端权威；无新网络包。

## Project Structure

```text
src/main/java/.../inventory/tags/KeepTransfer.java
src/main/java/.../inventory/tags/PresetTags.java
src/main/java/.../network/BackpackQuickTransferPayload.java
src/main/java/.../client/panel/QuickTransferInput.java
src/test/java/.../KeepTransferTest.java
src/test/java/.../KeepTransferWiringTest.java
```

## Complexity Tracking

无额外复杂度；复用 011/012/066 转出入口。
