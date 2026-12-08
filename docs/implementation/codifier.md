# 编纂仪实现报告

本轮实现[编纂仪](../design/systems/workshop.md#编纂仪)：7×2×3 多方块结构、核心槽/试剂槽/书页槽、直接交互与配方编纂。设计依据为[功能方块](../design/systems/workshop.md)与[编纂仪设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/codifier.md)。

状态：结构校验、槽位投料、配方匹配与消耗、8 秒运行、错误回落与产物输出已实现，编译、DataGen 与专用服启动通过；结构成型与投料流程未实机验收。

## 结构

- 结构尺寸 7 格宽（X）×2 格深（Z）×3 格高（Y），采用核心方块的前向为基准。
- 核心 `arcane_renaissance:codifier` 位于底层前排中央，其余 21 格为 `arcane_renaissance:codifier_frame`：后排 `x=-2..2`、前排两端 `x=±3`，每层一致。
- `CodifierStructure.isValid` 逐格检查框架方块；结构不成立时核心不再接受加工。
- 核心带两个方块状态：`open`（玻璃罩开合）与 `lit`（运行中）。`open` 为真时处于待机，关闭后才检查配方。

## 槽位与交互

- 八个槽位：核心槽 1、试剂槽 6、书页槽 1。没有 GUI，全部通过直接点击核心方块操作。
- 手持物品点击：核心材料进入核心槽（只接受 `#arcane_renaissance:codifier_core` 标签，当前含三种源质盐）；墨晶书页进入书页槽；其余物品依次填入试剂槽 1–6。
- 空手点击切换玻璃罩；潜行空手点击弹出全部库存；破坏核心时弹出全部库存。
- 设计稿的「普通试剂槽 4 / 特殊试剂槽 2」在实现中合并为 6 个无序试剂槽（**本地实现约定**），因为设计未给两类槽位的匹配差异以机器可判定的规则。

## 配方

类型 `arcane_renaissance:codifier`：

| 字段 | 说明 |
| --- | --- |
| `core` | 核心材料的 Ingredient |
| `reagents` | 0–6 组 `ingredient` + `count`，槽位间无条件匹配：总数量满足即可，多余材料保留 |
| `pages` | 需要的墨晶书页数量，默认 1 |
| `time` | 编纂耗时，默认 160 tick（8 秒） |
| `result` | 产物物品栈，支持组件，因此卷轴能携带 `spell_id` |

匹配顺序：核心材料匹配、书页数量足够、试剂总数量满足。同一组输入匹配到多条配方时判定**配方冲突**，与不合法配方同样按错误处理（不消耗材料、重新打开玻璃罩）。「多余试剂保留」是**本地实现约定**，与铭刻仪的宽松匹配保持一致。

样本配方为 `data/arcane_renaissance/recipe/codifier/` 下的卷轴配方，产出带 `arcane_renaissance:spell_id` 组件的法术卷轴。

## 运行

- 关闭玻璃罩后每 tick 校验结构与配方；合法时把 `lit` 置真并累计进度，进度存入方块实体。
- 达到 `time` 后消耗核心材料一份、书页 `pages` 份与配方所需的试剂，把产物掉落在核心上方，随后重新打开玻璃罩。
- 结构不成立或配方不合法：清空进度并重新打开玻璃罩，不消耗任何材料；重复打开有 20 tick 的抑制窗口，避免每 tick 改写方块状态。

## 文件

- `block/utility/codifier/`：`CodifierCoreBlock`、`CodifierFrameBlock`、`CodifierBlockEntity`、`CodifierStructure`、`CodifierRecipe`、`CodifierInput`
- 注册：`ARBlocks`、`ARItems`、`ARBlockEntities`、`ARRecipeTypes`、`ARRecipeSerializers`、`ARCraftingTabs`（创造栏）
- 标签与数据：`tags/item/codifier_core.json`、`recipe/codifier/scroll_fireball.json`、`recipe/codifier/scroll_frost_shard.json`
- 资源：`WorkshopModels.codifier()` 生成框架/核心模型与四种物品模型，`ArcaneLanguageProvider` 提供中英文名称

## 验证

- `gradlew compileJava`、`gradlew runData` 通过；DataGen 生成 `codifier`/`codifier_frame` 的方块状态、方块模型、物品模型与方块掉落表，配方与标签文件无报错。
- `gradlew runServer`：`Done (4.114s)!`，`Loaded 1312 recipes`，无配方解析错误；`Validated 2 spell definition(s)`、`Loaded 2 inscriber recipe(s)`、`Staff material map bound: true`、`Loaded 5 rune(s)` 与上一轮一致。
- 未验证：多方块搭建成型、投料与玻璃罩状态、8 秒进度与产物掉落、冲突与不合法配方的错误回落、存档恢复。

## 未做

- 观察窗粒子、齿轮转速与红色错误状态纹理（美术资源与客户端表现）。
- 三种源质盐与墨晶书页的获取配方（目前只有物品定义与创造栏条目）。
- 编纂仪的方块合成配方（与其它工坊设备一致，当前只有创造栏；见[功能方块](../design/systems/workshop.md#实现状态)）。
- JEI 配方展示。
