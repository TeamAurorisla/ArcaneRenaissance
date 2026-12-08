# 铭刻仪实现报告

本轮实现[铭刻仪](../design/systems/workshop.md#铭刻仪)：单方块设备、模具、三种消耗物、燃料、宽松配方匹配与符卡产出。设计依据为[功能方块](../design/systems/workshop.md)与[铭刻仪设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/inscriber.md)。

状态：设备、配方、界面与符卡产出已实现，编译、DataGen 与专用服启动通过；界面交互与冲突场景未实机验收。

## 方块与槽位

- `arcane_renaissance:inscriber`，单方块，`lit` 状态表示运行中，破坏时掉落全部库存。
- 七个槽位：模具、三个消耗物、铭刻物、燃料、产物。燃料槽只接受单个岩浆桶。

## 模具

- `inscriber_mold` 用三个组件描述：`inscriber_pattern`（图纹 ID，符卡用对应法术 ID）、`inscriber_material`（木/泥/金属）、`inscriber_uses`（剩余次数）。
- 耐久 3 / 32 / 128，每次成功铭刻扣一次，扣到 0 时模具销毁。
- 创造栏为每个法术生成三种材质的模具；之后可换成配方产出。

## 配方

类型 `arcane_renaissance:inscriber`：

| 字段 | 说明 |
| --- | --- |
| `pattern` | 模具图纹 ID |
| `engraved` | 被铭刻物品的 Ingredient |
| `consumables` | 0–3 组 `ingredient` + `count`，槽位间宽松匹配：只要总数量满足即可，多余材料保留 |
| `time` | 铭刻耗时，tick |
| `result` | 产物物品栈，支持组件，因此符卡能携带 `spell_id` |

匹配顺序：图纹相同、铭刻物匹配、消耗物满足。同一组输入匹配到多条配方时判定**配方冲突**，停机并在 GUI 显示原因。

符卡配方目前是手写数据包（`data/arcane_renaissance/recipe/inscriber/`）：奥秘石板 + 4 张纸，200 tick，产出带对应法术 ID 的符卡。样本法术 `fireball` 与 `frost_shard` 各一条。

## 燃料与运行

- 内部岩浆槽 4,000 mB；岩浆桶放入后转成 1,000 mB 并留空桶。
- 运行时每 60 tick 消耗 5 mB；燃料不足 5 mB 时停机。
- 材料、燃料与产物空间都满足时自动连续运行，进度随方块实体存档。

## 文件

- `block/utility/inscriber/`：`InscriberBlock`、`InscriberBlockEntity`、`InscriberMenu`、`InscriberRecipe`、`InscriberInput`、`InscriberMoldMaterial`
- `item/InscriberMoldItem`、`client/InscriberScreen`
- 注册：`ARBlocks`、`ARItems`、`ARBlockEntities`、`ARMenus`、`ARMenuScreens`、`ARRecipeTypes`、`ARRecipeSerializers`、`ARDataComponents`
- 数据：`recipe/inscriber/spell_card_fireball.json`、`recipe/inscriber/spell_card_frost_shard.json`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过；DataGen 生成方块状态、模型、物品模型与中英文本。
- `gradlew runServer`：`Done (6.604s)!`，日志 `Loaded 2 inscriber recipe(s)`，配方解析无报错。
- 未验证：GUI 布局与点击、模具耐久提示、冲突提示、产物写入与掉落、存档恢复。

## 未做

- 符文与特殊材料的铭刻配方（设计里的另外两类产物）。
- 外部流体能力（管道/自动化输入）；目前只支持岩浆桶。
- JEI 配方展示。
- 模具与石板的获取配方（只有创造栏）。
