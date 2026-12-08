# 档案台实现报告

本轮实现[档案台](../design/systems/workshop.md#档案台)：方块、图鉴与精进界面、服务端精进结算。设计依据为[档案台设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/archive.md)与[法术精进](../design/systems/spell-progression.md#精进)。

状态：方块、界面与服务端升级已实现，编译、DataGen 与专用服启动通过；界面交互与条件流程未实机验收。

## 方块与界面

- `arcane_renaissance:archive`，右键打开只含悬浮界面的 `ArchiveMenu`（无物品槽，打开时校验与方块的距离）。
- `ArchiveScreen` 左侧是已解锁法术列表（滚轮翻页、点击选中），右侧显示所选法术的名称、流派、当前精进等级、下一等级与材料清单。
- 材料按 `CountedIngredient` 显示「持有/需要」，满足为绿色、不足为红色；有 `Condition` 时额外显示「需要满足条件」或「可选条件」，并显示「条件已完成 / 条件未完成」。
- 条件已完成且是可选条件时，材料清单替换为 `materials_if_met` 并重新计数，与服务端结算口径一致。
- 底部按钮：编组（打开随身法术界面，复用同一份组数据）、精进（发送 `mastery_upgrade`）、关闭。

## 服务端精进

`SpellbookManager#upgrade` 的检查顺序：

1. 法术已解锁，且定义存在。
2. 下一阶段在 `mastery` 中声明；未声明视为已满级。
3. 阶段条件：`required` 未达成直接拒绝；`optional` 达成时用 `materials_if_met` 替换本次材料表。
4. 材料齐备（主背包 + 副手），然后一次性扣除并提升一级。

- 条件用 Saturn `EntityCondition.test(player, FormulaContext.of(player))` 求值，只读取玩家当前状态，不写入任何世界对象。
- 达成过的条件按「法术 + 阶段」记入 `SpellbookData.conditionsMet`，随存档持久化并包含在 `SpellbookSnapshot` 里同步给客户端（载荷版本 7）；死亡复制时一并保留；已记录的阶段不再重复求值，符合设计里「一次性门槛」的要求。
- 升级后把完整快照标脏，下一次玩家刻下发 `spellbook_state`，客户端界面与施法候选随之更新。

## 文件

- `block/utility/archive/`：`ArchiveBlock`、`ArchiveMenu`
- `client/ArchiveScreen`
- `network/MasteryUpgradePayload`
- `spellbook/{SpellbookData,SpellbookManager,MasteryResult}`
- 注册：`ARBlocks`、`ARItems`、`ARMenus`、`ARMenuScreens`、`ARPayloads`、`ARCreativeTabs`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过。
- `gradlew runServer`：`Done (5.427s)!`，其余启动日志正常。
- 修复记录：最初用「服务端发 `open_archive` 载荷 + 客户端 `setScreen`」实现，专用服在注册载荷时因引用 `Screen` 崩溃；改为打开空 `ArchiveMenu`、由 `RegisterMenuScreensEvent` 在客户端注册界面，符合客户端类不进入公共代码的约束。
- 未验证：界面布局与点击、材料计数刷新、条件求值（样本火球熟练级要求等级 ≥5）、升级后的法术数值变化。

## 未做

- 条件描述文本没有同步到界面：`StageCondition` 的数据格式里只有 `mode`、`predicate` 与 `materials_if_met`，没有可显示的描述字段。
- 图鉴筛选、法术详情页、材料 tooltip。
- 档案台配方与合成方式（目前创造栏）。
