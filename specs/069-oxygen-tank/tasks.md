# Tasks: 氧气罐与氧气管

**Input**: `/specs/069-oxygen-tank/` 的 plan.md、spec.md、research.md、data-model.md、contracts/、quickstart.md

**Prerequisites**: plan.md、spec.md。research.md、data-model.md、contracts/、quickstart.md 都在。

**Tests**: 规格 SC 与 quickstart 要求纯逻辑单测和源码接线测试。单测与被测类同一阶段跑通。接线测试读实现之后的源码，不能先写。游戏内步骤只在最后一阶段做（宪法 V）。

**Organization**: 按用户故事分阶段。US1、US2 是 P1；US3 是 P2；US4 是 P3。基础阶段先落存量字段、协议/修订、两个物品注册；管子还不会灌/用。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可与本阶段其它 [P] 任务并行（不同文件、不依赖未完成的任务）
- **[Story]**: 只出现在用户故事阶段
- 描述里写完整路径

## Path Conventions

- `…/` = `src/main/java/pnnh/mcfloatingbackpack/`
- `…test/` = `src/test/java/pnnh/mcfloatingbackpack/`
- `…res/` = `src/main/resources/assets/mcfloatingbackpack/`
- `…data/` = `src/main/resources/data/mcfloatingbackpack/`
- 不提交 Git。不新开第二个开发客户端：若已有 `runClient` 在跑，游戏内验证留到那次进程关掉之后。
- Gradle：`GRADLE_USER_HOME=$HOME/.gradle ./gradlew … --offline --console=plain`（需要时再加 `required_permissions: ["all"]`）

---

## Phase 1: Setup

**Purpose**: 记下改动前的测试基线与图集尺寸

- [X] T001 运行 `GRADLE_USER_HOME=$HOME/.gradle ./gradlew test --offline --console=plain`，把类数、用例数、失败数写入 `specs/069-oxygen-tank/DELIVERY.md`（新建，中文）。再跑一次 `design/demo/tools/check_atlas_budget.sh`，把加贴图前的宽高记入同一文件

---

## Phase 2: Foundational（阻塞所有故事）

**Purpose**: 背包能存氧量；修订 9、协议 26；氧气罐/管可注册与进背包。此阶段结束时管子右键仍无灌/用逻辑

**⚠️ CRITICAL**: 本阶段完成前不做用户故事

- [X] T002 `…/inventory/BackpackContents.java` 增加 `int oxygen`（缺省 0）：磁盘 `optionalFieldOf("oxygen", 0)`（在 `fluids` 与 `data_revision` 之间）；`STREAM_CODEC` 在 `fluids` 之后追加 `ByteBufCodecs.VAR_INT`。更新 `normalize` / `fit` / `empty` / `withDataRevision` 及全部调用点。负值读入当 0。不新增独立氧量 Payload
- [X] T003 `…/inventory/BackpackInventory.java` 增加 `oxygen()` / `setOxygen(int)`；`toContents` / `fromContents` 往返；`hasOxygenTank()` 扫下方区是否含氧气罐（本阶段可先用 `stack.is(ModItems.OXYGEN_TANK.get())`，物品在 T006 注册）。`tier()` 仍用现成的 `BackpackTier.byCapacity(baseCapacity)`
- [X] T004 [P] `…/inventory/revision/DataRevision.java` 的 `CURRENT` 改为 9，注释写明 9 增加了氧量字段与氧气罐/管。把写死 `CURRENT = 8` 或 `assertEquals(8, DataRevision.CURRENT)` 的测试改为 9，并让 `isNewer(9)` 为假、`isNewer(10)` 为真：至少包括 `…test/inventory/revision/DataRevisionTest.java` 以及 grep 到的各 `*WiringTest`。再 grep `CURRENT = 8`，漏网一并改
- [X] T005 [P] `…/network/BackpackNetwork.java` 改为 `versioned("26")`。`versioned("1").optional()` 不动。把写死 `versioned("25")` 或断言 `"25"` 的接线测试改为 `"26"`（含 `SearchTermsContractTest` 等）；再 grep `versioned\("25"\)` 与字面 `"25"` 协议断言，漏网一并改。不要注册新 Payload 类型
- [X] T006 新增 `…/item/OxygenTankItem.java`、`…/item/OxygenPipeItem.java`（均 `stacksTo(1)`、无数据组件；管的 `use` 本阶段可先 `pass`）。`…/item/ModItems.java` 注册 `oxygen_tank`、`oxygen_pipe`，创造栏放在液体罐/管附近。新增 `…res/models/item/oxygen_tank.json`、`oxygen_pipe.json`（`item/generated`）与两张 16×16 占位贴图 `…res/textures/item/oxygen_tank.png`、`oxygen_pipe.png`。`…data/tags/item/never_trash.json` 加入两 id。两份语言：`item.mcfloatingbackpack.oxygen_tank` = 氧气罐 / Oxygen Tank；`oxygen_pipe` = 氧气管 / Oxygen Pipe（**无**档位前缀）
- [X] T007 [P] 新增 `…test/inventory/BackpackContentsOxygenCodecTest.java`（或扩写既有 contents/fluids codec 测试）：磁盘缺 `oxygen` 读作 0；写入非 0 往返；网络 `STREAM_CODEC` 往返保留 oxygen；旧缓冲无该字段时的兼容策略与实现一致并写明
- [X] T008 运行全量 `./gradlew test --offline --console=plain`，确认基础阶段 0 失败

**Checkpoint**: 创造栏能看到罐与管；带 `oxygen` 的背包组件能存盘；管子右键尚无效果

---

## Phase 3: User Story 1 - 灌气与水下补气 (Priority: P1) 🎯 MVP

**Goal**: 下方有氧气罐时，氧气管陆上灌气、水下补满空气条并扣氧；失败有提示

**Independent Test**: 皮革背包 + 罐 + 管，陆上灌几次、潜水用几次；空气已满不扣氧。`OxygenPlannerTest` / `OxygenOpsTest` 通过

### Implementation for User Story 1

- [X] T009 [P] [US1] 新增 `…/oxygen/OxygenCapacity.java`：五档 8/16/32/64/128；`null` 档按皮革。新增 `…/oxygen/OxygenOps.java`：`fill` / `use` 按 [data-model.md](./data-model.md)
- [X] T010 [P] [US1] 新增 `…/oxygen/OxygenPlanner.java`：判定表按 [contracts/pipe-and-tank.md](./contracts/pipe-and-tank.md) / data-model（无包、保护、无罐、水下是否需要空气、空氧、陆上满/灌、水下用）
- [X] T011 [US1] 新增 `…test/oxygen/OxygenCapacityTest.java`、`OxygenOpsTest.java`、`OxygenPlannerTest.java`（判定表逐行 + Ops 随机守恒）（依赖 T009、T010）
- [X] T012 [US1] 新增 `…/oxygen/OxygenActions.java`：`BackpackRef.resolve` → `BackpackGate.acquire` → 组 Planner 输入（`isUnderWater`；`needsAir` = 空气未满且不能水下呼吸且无水下呼吸/潮涌效果）→ `FILL`/`USE` 时改氧量并 `saveInventory`；`USE` 成功则 `setAirSupply(max)`；提示经 `pipe.Cooldown`（20 tick）+ `sendSystemMessage`（带 prefix）。复用现有 `pipe.Cooldown`，不要新冷却类
- [X] T013 [US1] `…/item/OxygenPipeItem.java` 的 `use`：仅主手；服务端调 `OxygenActions`；客户端 `pass`。`appendHoverText` 加管子说明。两份语言补齐 `message.mcfloatingbackpack.oxygen.*` 与 `item.mcfloatingbackpack.oxygen_pipe.tooltip`（键名见 [contracts/recipes-and-assets.md](./contracts/recipes-and-assets.md)）（依赖 T012）
- [X] T014 [US1] 新增 `…test/resources/OxygenWiringTest.java`：源码断言 `OxygenPipeItem` 调 `OxygenActions`；`acquire` / `resolve`；`setAirSupply`；协议仍 `"26"`；无新 Payload TYPE；`DataRevision.CURRENT = 9`（依赖 T012、T013）
- [X] T015 [US1] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.oxygen.*' --tests 'pnnh.mcfloatingbackpack.resources.Oxygen*'`

**Checkpoint**: 有罐时可灌可用。下方互斥与计量条尚未做

---

## Phase 4: User Story 2 - 容量与罐生效条件 (Priority: P1)

**Goal**: 容量跟背包档；仅下方罐使管子可用；下方至多一件；取出罐保留氧量但管子不可用

**Independent Test**: 左区罐无效；下方第二件被拒；皮/下界合金容量 8/128；取出罐后管子提示无罐。相关单测与接线通过

### Implementation for User Story 2

- [X] T016 [US2] `…/client/panel/FloatingPanelInput.java` 的 `refusedByLimit` 与 `…/network/BackpackClickPayload.java` 各加一处 `ToolSingleRules.check(BOTTOM, …, isOxygenTank)`。`DUPLICATE` 提示 `message.mcfloatingbackpack.limit.oxygen_tank`（客户端聊天、服务端快捷栏上方，与快捷访问同一呈现方式）。不要改 `…/inventory/ToolSingleRules.java` 的签名。确认 `OxygenActions` / `hasOxygenTank` 只认下方区（左/右有罐不算）
- [X] T017 [P] [US2] 两份语言文件写入 `limit.oxygen_tank` 与罐的 tooltip（`item.mcfloatingbackpack.oxygen_tank.tooltip`）
- [X] T018 [US2] 扩展 `…test/resources/OxygenWiringTest.java`：两处放入走 `ToolSingleRules` 且目标区是下方；`hasOxygenTank` 只扫下方。若有纯逻辑需要，可加对「残留氧 + 无罐 → Planner 仍 NO_TANK」的断言（依赖 T016）
- [X] T019 [US2] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.oxygen.*' --tests 'pnnh.mcfloatingbackpack.resources.Oxygen*'`

**Checkpoint**: 放入互斥与「仅下方生效」就绪。物品栏量条尚未画

---

## Phase 5: User Story 3 - 管子计量条 (Priority: P2)

**Goal**: 物品栏/快捷栏氧气管左侧竖条；禁用时灰色空条；不依赖浮动面板

**Independent Test**: 有罐半满见半条；无包/无罐见灰空条；面板开关均可见。`OxygenBarTest` 通过

### Implementation for User Story 3

- [X] T020 [P] [US3] 新增 `…/oxygen/OxygenBar.java`：几何对齐 `TankBar`（宽 3、高 16、OFFSET 1、底色同）；`fillPixels`；状态 `ENABLED` / `DISABLED`（灰空条约定见 data-model）
- [X] T021 [P] [US3] 新增 `…test/oxygen/OxygenBarTest.java`（依赖 T020）
- [X] T022 [US3] 新增 `…/client/oxygen/OxygenPipeDecorator.java`（`IItemDecorator`）：`BackpackRef.resolve` 读栈上 `BACKPACK_CONTENTS` 的 oxygen + 下方是否有罐 + `OxygenCapacity.forTier`；无包/无罐 → 禁用灰空条；有罐 → 按量填充。在 `…/client/ClientSetup.java`（或同等客户端 mod bus 入口）监听 `RegisterItemDecorationsEvent` 注册到 `OXYGEN_PIPE`。**禁止**在 `FloatingPanelRenderer` 里给氧气罐格画条（依赖 T020）
- [X] T023 [US3] 更新 `OxygenWiringTest`：断言装饰器注册与 `IItemDecorator`；断言面板渲染路径不出现给氧气罐画条的新逻辑（依赖 T022）
- [X] T024 [US3] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.oxygen.*' --tests 'pnnh.mcfloatingbackpack.resources.Oxygen*'`

**Checkpoint**: 量条逻辑与接线完成；游戏内像素对齐留到 Polish

---

## Phase 6: User Story 4 - 命名、合成与可达性 (Priority: P3)

**Goal**: 显示名无档前缀；配方约金水罐/水管难度；五档背包均可放入（放入规则已无罐档限制，本阶段用配方与资源测试收口）

**Independent Test**: JEI/配方书见两配方；物品名为「氧气罐」「氧气管」；`OxygenResourcesTest` 通过

### Implementation for User Story 4

- [X] T025 [US4] 按 [contracts/recipes-and-assets.md](./contracts/recipes-and-assets.md) 新增 `…data/recipe/oxygen_tank.json`（8 金锭 + 中心玻璃瓶）与 `…data/recipe/oxygen_pipe.json`（铁锭 / 玻璃瓶 / 金锭）。不加进度文件
- [X] T026 [P] [US4] 新增 `…test/resources/OxygenResourcesTest.java`：2 物品、2 模型、2 贴图、2 配方形状与材料、语言键、`never_trash` 含两者；物品显示名键无档位前缀词（依赖 T025、T006）
- [X] T027 [US4] 运行 `./gradlew test --offline --console=plain --tests 'pnnh.mcfloatingbackpack.resources.Oxygen*'`

**Checkpoint**: 合成与命名契约满足

---

## Phase 7: Polish

**Purpose**: 全量测试、图集度量、游戏内核对、文档

- [X] T028 运行全量 `./gradlew test --offline --console=plain`，把类数、用例数、失败数补进 `specs/069-oxygen-tank/DELIVERY.md`。再跑 `design/demo/tools/check_atlas_budget.sh`，对比 T001 前后宽高（须 ≤ 2048）
- [X] T029 按 `specs/069-oxygen-tank/quickstart.md` 的 B1–B12 进游戏核对。已有 `runClient` 时不要再开一个。没实际看过的步骤写成未验证，不要写成已完成（宪法 V）
- [X] T030 [P] 把实现状态写进 `README.md`、`README_CN.md`、`docs/plan/oxygen-tank.md` 和 `docs/plan/README.md`。`DELIVERY.md` 写明哪些步在游戏里看过；规格状态可改为 Implemented（若游戏内未全过则保持部分未验证说明）

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 无依赖
- **Foundational (Phase 2)**: 依赖 T001 — 阻塞全部用户故事
- **US1 (Phase 3)**: 依赖 Phase 2。不依赖 US2/US3/US4
- **US2 (Phase 4)**: 依赖 Phase 2；实际灌/用提示依赖 US1 的 Actions，建议 US1 之后做（互斥本身可先接线）
- **US3 (Phase 5)**: 依赖 Phase 2 的物品与 oxygen 字段；量条读数依赖 `hasOxygenTank`（T003）与 Capacity（T009）— 建议 US1 的 Capacity 已存在
- **US4 (Phase 6)**: 依赖 Phase 2 的注册名；可与 US3 并行
- **Polish (Phase 7)**: 依赖拟交付的故事；全量交付时依赖 US1–US4

### User Story Dependencies

- **US1 (P1)**: 基础之后即可；单独完成时无下方互斥、无量条，但灌/用闭环可用
- **US2 (P1)**: 建议接在 US1 后，保证「无罐/左区罐」与管子提示一致
- **US3 (P2)**: 依赖 oxygen 字段与罐判定；不依赖配方
- **US4 (P3)**: 只依赖物品 id；与 US3 可并行

### Within Each User Story

- 纯逻辑先于单测（T009/T010 → T011；T020 → T021）
- Actions 先于 Item.use（T012 → T013）
- 接线测试在对应源码之后（T014、T018、T023、T026）
- 故事内 `./gradlew test` 放该故事最后

### Parallel Opportunities

- T004、T005、T007 可与 T002/T003 部分并行（不同文件；T007 依赖 T002 编解码）
- T009 与 T010 可并行
- T017 可与 T016 并行
- T020 与 T021 可并行写测（测依赖类）
- T025 与 T026 中资源断言可分文件；US3 与 US4 可并行
- T030 可与 T029 部分并行（文档骨架）

---

## Parallel Example: US1 起步

```text
# Phase 2 完成后：
T009  OxygenCapacity + OxygenOps
T010  OxygenPlanner

# 随后：
T011  单测
T012  OxygenActions
T013  OxygenPipeItem.use + 语言
T014  OxygenWiringTest
T015  故事内 gradle test
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. 完成 Phase 1 与 Phase 2
2. 完成 Phase 3（US1）
3. **停下来核对**：陆上灌、水下用、空气满不扣；全量相关测试 0 失败
4. 互斥与量条可稍后

### Incremental Delivery

1. 基础：字段 + 修订/协议 + 两物品
2. US1：灌/用闭环
3. US2：下方互斥与仅下方生效
4. US3：管子计量条
5. US4：配方与资源测试
6. Phase 7：游戏内 B1–B12 与文档

### Parallel Team Strategy

1. 一起做完 Phase 2
2. 一人 US1→US2，另一人在 Capacity 就绪后做 US3，第三人做 US4
3. 最后一起 Polish

---

## Notes

- [P] 表示不同文件、且不依赖本阶段里还没做完的任务
- 故事标签只用于 US1–US4
- 协议升到 26；修订升到 9；**不要**新加氧量同步 Payload
- 不要改 `ToolSingleRules` 签名；不要改现有 `PipeItem` / `FluidStore` / `TankPlacement` 行为
- 不要引入世界氧气流体；氧气管不做左键放置
- 游戏内没看过的步骤保持未验证
