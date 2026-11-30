# Tasks: 同槽位类型多只浮动背包

**Input**: `/specs/070-multi-worn-slots/` 的 plan.md、spec.md、research.md、data-model.md、contracts/、quickstart.md

**Prerequisites**: plan.md、spec.md。research.md、data-model.md、contracts/、quickstart.md 都在。

**Tests**: 规格 SC-004 与 quickstart 要求更新/扩展接线测试与保留 `SlotLimitTest`；接线测试读实现后的源码，不能先写。游戏内步骤只在最后一阶段做（宪法 V）。无新贴图，不跑图集预算除非误改 assets。

**Organization**: 按用户故事分阶段。US1、US2 是 P1；US3 是 P2。基础阶段只建交付记录与确认不升协议；MVP = US1（放开浮动多只）。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可与本阶段其它 [P] 任务并行（不同文件、不依赖未完成的任务）
- **[Story]**: 只出现在用户故事阶段
- 描述里写完整路径

## Path Conventions

- `…/` = `src/main/java/pnnh/mcfloatingbackpack/`
- `…test/` = `src/test/java/pnnh/mcfloatingbackpack/`
- 不提交 Git。不新开第二个开发客户端：若已有 `runClient` 在跑，游戏内验证留到那次进程关掉之后。
- Gradle：`GRADLE_USER_HOME=$HOME/.gradle ./gradlew … --offline --console=plain`（需要时再加 `required_permissions: ["all"]`）

---

## Phase 1: Setup

**Purpose**: 记下改动前测试基线；确认协议/修订字面量

- [X] T001 运行 `GRADLE_USER_HOME=$HOME/.gradle ./gradlew test --offline --console=plain`，把类数、用例数、失败数写入 `specs/070-multi-worn-slots/DELIVERY.md`（新建，中文）。grep 确认 `DataRevision.CURRENT = 9`、`versioned("26")` 存在且本 feature **不得**抬高；记入 DELIVERY

---

## Phase 2: Foundational（阻塞所有故事）

**Purpose**: `SlotLimit` 算法与测试保留；注释标明 070 起仅联合 canEquip 调用。不改 resolve / MAX_MEMBERS / 协议

**⚠️ CRITICAL**: 本阶段完成前不做用户故事实现

- [X] T002 `…/inventory/worn/SlotLimit.java` 类注释改为：070 起由联合背包 `canEquip` 使用（同类型至多一只联合）；浮动背包不再调用。算法与签名不变
- [X] T003 [P] `…test/inventory/worn/SlotLimitTest.java` 保留全部断言；类或方法注释注明调用方现为联合路径。确认无改动 `…/inventory/worn/CombinedMembers.java` 的 `MAX_MEMBERS = 16`、无改动 `WornBackpacks` / `BackpackRef.resolve` 源码
- [X] T004 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.inventory.worn.SlotLimitTest'`，0 失败

**Checkpoint**: SlotLimit 语义文档化；查找路径未动

---

## Phase 3: User Story 1 - 多格饰品槽可放多只浮动背包 (Priority: P1) 🎯 MVP

**Goal**: FULL 下同槽位类型不再因「已有浮动背包」拒绝第二只浮动背包

**Independent Test**: 接线测试断言浮动路径无 `SlotLimit` / 无 `isBackpack` 计数循环；游戏内多格 charm 放两只（quickstart B1，可后做）

### Implementation for User Story 1

- [X] T005 [P] [US1] `…/compat/curios/BackpackCurioItem.java`：`canEquip` **恒返回 true**（删除 SlotLimit / FloatingBackpackItem 计数循环与 FULL 短路亦可；异常路径可简化）。更新类注释：061 限制由 070 取消；仍不覆盖 `canEquipFromUse`（默认假）
- [X] T006 [P] [US1] `…/compat/accessories/BackpackAccessory.java`：`canEquip` **恒返回 true**（同上删计数）；**保留** `canEquipFromUse` 返回 `false`（036）。更新类注释指向 070
- [X] T007 [US1] 更新 `…test/resources/WornSlotsWiringTest.java` 中 `oneBackpackToASlotTypeIsAskedWhenAStackIsPutInAndNeverCleanedUpAfterwards`：浮动路径**不得**再含 `SlotLimit.allows`；不得含对同类型其它格的 `FloatingBackpackItem.isBackpack` 计数循环；Accessories 仍断言 `canEquipFromUse` → false。可改测试方法名为反映「浮动不限数量」。其它 061 槽位来源/顺序断言保持（依赖 T005、T006）
- [X] T008 [US1] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.resources.WornSlotsWiringTest' --tests 'pnnh.mcfloatingbackpack.inventory.worn.SlotLimitTest' --tests 'pnnh.mcfloatingbackpack.compat.accessories.BackpackNotEquippedFromUseTest'`

**Checkpoint**: 浮动放入限制已取消；联合限制尚未挂上

---

## Phase 4: User Story 2 - 联合背包仍同类型至多一只 (Priority: P1)

**Goal**: 多格专用槽（等）上，同类型第二只联合背包被拒绝；同类型旁的浮动仍可放入

**Independent Test**: 接线断言联合注册 + `isCombined` + `SlotLimit.allows`；游戏内 B3/B4（可后做）

### Implementation for User Story 2

- [X] T009 [P] [US2] 新增 `…/compat/curios/CombinedCurioItem.java`：按 [contracts/equip-limits.md](./contracts/equip-limits.md) 实现 `canEquip`（cosmetic / !FULL / 异常 → true；同类型其它格数 `CombinedBackpackItem.isCombined`；`SlotLimit.allows(others, true)`）。不覆盖 `canEquipFromUse`
- [X] T010 [P] [US2] 新增 `…/compat/accessories/CombinedAccessory.java`：同上 Accessories 版；`canEquipFromUse` 返回 `false`
- [X] T011 [US2] `…/compat/curios/CuriosCompat.java` 的 `registerCurios()`：在浮动五档注册之后，对 `ModItems.COMBINED_BACKPACKS` 五档各 `CuriosApi.registerCurio(item, new CombinedCurioItem())`。更新方法注释（依赖 T009）
- [X] T012 [US2] `…/compat/accessories/AccessoriesCompat.java` 的 `registerAccessories()`：对五档联合 `AccessoriesAPI.registerAccessory(item, new CombinedAccessory())`。更新注释（依赖 T010）
- [X] T013 [US2] 扩展 `…test/resources/WornSlotsWiringTest.java`（或同包新测试类）：联合两类含 `SlotLimit.allows`、`CombinedBackpackItem.isCombined`、`context.cosmetic()` / 跳过目标下标、FULL 侧判断、`catch → true`；Accessories `canEquipFromUse` false；`CuriosCompat`/`AccessoriesCompat` 源码含五档联合注册（`COMBINED_BACKPACKS` 或各 `*_COMBINED_BACKPACK` / `idOf` 循环均可，与实现一致即可）。断言协议仍 `"26"`、`DataRevision.CURRENT` 仍为 9（grep 主源，本 feature 未抬高）（依赖 T009–T012）
- [X] T014 [US2] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.resources.WornSlotsWiringTest' --tests 'pnnh.mcfloatingbackpack.inventory.worn.*'`

**Checkpoint**: 浮动多只 + 联合同类型一只均接线完成

---

## Phase 5: User Story 3 - 既有查找与联合上限不变 (Priority: P2)

**Goal**: 确认未改 resolve / firstWorn / 背部 / MAX_MEMBERS=16；接线锁住不变量

**Independent Test**: 源码断言 `MAX_MEMBERS = 16`；`WornBackpacks`/`BackpackRef` 本 feature 无行为改动；全量测试绿

### Implementation for User Story 3

- [X] T015 [US3] 在 `…test/resources/WornSlotsWiringTest.java`（或 `…test/resources/MultiWornSlotsInvariantsTest.java`）增加断言：`CombinedMembers.MAX_MEMBERS` 字面 `16` 仍在；`BackpackRef`/`WornBackpacks` 源码相对 070 **无**为「切换主背包」而改的 resolve 语义（至少：无删除 `firstWorn`/`resolvePlayer`；穿戴仍取第一只的既有路径仍存在）。确认本 feature diff 未改 `…/network/BackpackNetwork.java` 的 `versioned("26")` 与 `DataRevision.CURRENT = 9`
- [X] T016 [US3] 运行全量 `./gradlew test --offline --console=plain`，0 失败；结果摘要写入 `specs/070-multi-worn-slots/DELIVERY.md`

**Checkpoint**: 不变量被测试锁住

---

## Phase 6: Polish & Cross-Cutting

**Purpose**: 文档、061 勘误、游戏内验证

- [X] T017 [P] 更新 `README.md` 与 `README_CN.md` 穿戴段：浮动同槽位类型可多只；联合同类型仍至多一只；`B`/背部仍认查找序第一只（FR-008）
- [X] T018 [P] 在 `specs/061-worn-backpack-slots/spec.md` 与/或 `contracts/sources-and-limit.md`、`DELIVERY.md` 加简短勘误：浮动「每类一只」已被 [070](../070-multi-worn-slots/spec.md) 取代；联合改为 070 的 canEquip
- [X] T019 按 [quickstart.md](./quickstart.md) 做游戏内 B1–B7（有饰品模组与多格数据时）；未验证项写入 DELIVERY。无新贴图则跳过图集脚本
- [X] T020 更新 `docs/plan/multi-worn-slots.md` 状态为已实现；`specs/070-multi-worn-slots/spec.md` Status 改为 Implemented（或与项目惯例一致）；补齐 DELIVERY 验收摘要

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 无依赖
- **Foundational (Phase 2)**: 依赖 Setup；阻塞全部用户故事
- **US1 (Phase 3)**: 依赖 Phase 2；MVP
- **US2 (Phase 4)**: 依赖 Phase 2；可与 US1 并行（不同文件），但接线测试宜在 US1 改完 `WornSlotsWiringTest` 浮动段之后再扩联合段 → **建议顺序 US1 → US2**
- **US3 (Phase 5)**: 依赖 US1+US2 实现已落地（断言锁不变式）
- **Polish (Phase 6)**: 依赖 US1–US3

### User Story Dependencies

- **US1**: 仅改浮动 canEquip + 接线；不依赖联合类
- **US2**: 新增联合类与注册；不依赖浮动恒真逻辑正确性即可测，但共享 `WornSlotsWiringTest` → 串行改该文件
- **US3**: 验证向；依赖前两故事代码已合入

### Parallel Opportunities

- T005 ∥ T006（Curios / Accessories 浮动）
- T009 ∥ T010（联合两类）
- T017 ∥ T018（文档）

### Parallel Example: User Story 1

```bash
# 并行改浮动 canEquip：
Task: "BackpackCurioItem canEquip 恒 true"
Task: "BackpackAccessory canEquip 恒 true（保留 canEquipFromUse false）"
# 再串行改 WornSlotsWiringTest + 跑测
```

### Parallel Example: User Story 2

```bash
Task: "新增 CombinedCurioItem.java"
Task: "新增 CombinedAccessory.java"
# 再串行注册 + 接线测试
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1–2 → SlotLimit 注释化
2. Phase 3 US1 → 浮动多只
3. **STOP**：接线测试绿；有条件则 quickstart B1

### Incremental Delivery

1. Setup + Foundational
2. US1（MVP）→ 验证
3. US2 → 联合限制 → 验证
4. US3 → 不变量锁
5. Polish → README / 061 勘误 / 游戏内 / DELIVERY

---

## Notes

- [P] = 不同文件、无未完成依赖
- 不升协议 26 / 修订 9；不改 `MAX_MEMBERS`；不改槽位数据默认格数
- 主类 Curios/Accessories 加载分支保持既有；联合注册放在既有 `registerCurios` / `registerAccessories` 内即可
- 完成检查：全部任务含 checkbox、ID、路径；用户故事阶段含 [USn]
