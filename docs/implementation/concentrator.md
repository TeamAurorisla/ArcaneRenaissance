# 凝练仪实现报告

本轮实现[凝练仪](../design/systems/workshop.md#凝练仪)的**自动挡**：方块、两个同心圆的界面、按角色固定的四个输入槽、岩浆燃料与连续合成。设计依据为[功能方块](../design/systems/workshop.md)与[凝练仪设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/concentrator.md)。

状态：方块、菜单与界面、配方类型、岩浆燃料、自动合成、进度与存档已实现，编译、DataGen、专用服启动与构建通过；手动节奏小游戏与熟练度按你的决定暂不实现。界面交互未实机验收。

## 范围

- 设计稿里凝练仪有手动与自动两挡，本轮按「只做自动模式」实现：拉杆、节奏小游戏、熟练度、完美奖励与累计奖励都不做，设备只有自动挡。
- 自动挡的数值是设计稿写明的：燃料槽容量 4 B（4,000 mB）、运行时每 40 tick 消耗 5 mB、不产出熟练度，因此不会触发熟练度累计奖励。
- 设计稿只说自动用时是节奏游戏的 1.5 倍，而节奏游戏时长尚未定义，所以配方直接给自动用时 `time`（默认 200 tick），这是**本地实现约定**。

## 方块与界面

- `arcane_renaissance:concentrator`，单方块，`lit` 状态表示正在运行；破坏时掉落库存。
- 右键打开界面，界面上绘制外圆与内圆两圈装饰环，四个输入槽按菱形排布在内圆上：中心是主体材料，上、左、右分别是引导介质、稳定剂、激发剂。
- 右侧是产物槽与岩浆槽；下方是进度条，右下是岩浆刻度。界面为代码绘制，没有贴图资源。

## 槽位与配方

六个槽位：主体材料、引导介质、稳定剂、激发剂、产物、燃料。

配方类型 `arcane_renaissance:concentrator`：

| 字段 | 说明 |
| --- | --- |
| `core` | 主体材料的 Ingredient |
| `guide` | 引导介质的 Ingredient |
| `stabilizer` | 稳定剂的 Ingredient |
| `activator` | 激发剂的 Ingredient |
| `result` | 产物物品栈，支持组件 |
| `time` | 自动挡用时，默认 200 tick |
| `experience` | 预留字段，当前未结算经验 |

匹配规则是**逐槽位**精确匹配：每个角色槽的物品必须分别满足同名 Ingredient，四个槽都非空才检查配方。这与设计稿「只有位置与材料完全匹配才能开始」一致；上游没有给出内圆三个位置的具体坐标，所以实现以「角色槽」代替「坐标」，并把这些位置画在界面的固定位置上（**本地实现约定**）。

设计稿的「凝练不能凭空赋予主体材料不存在的性质」属于内容侧约束（配方怎么写），实现不做额外校验。

## 运行

- 每 tick 把燃料槽的岩浆桶转成 1,000 mB 并留下空桶；燃料上限 4,000 mB。
- 配方匹配、产物槽可容纳、燃料不少于 5 mB 时开始计时；每 40 tick 扣 5 mB，进度达到 `time` 时每个输入槽扣 1 件并写入产物。
- 配方不匹配、燃料不足或产物槽阻塞时停机，进度清零；进度、燃料与槽位内容随方块实体存档。
- 产物槽只出不进，快捷移动会把非燃料物品优先填进四个输入槽。

## 文件

- `block/utility/concentrator/`：`ConcentratorBlock`、`ConcentratorBlockEntity`、`ConcentratorMenu`、`ConcentratorRecipe`
- `client/ConcentratorScreen`
- 注册：`ARBlocks`、`ARItems`、`ARBlockEntities`、`ARMenus`、`ARMenuScreens`、`ARRecipeTypes`、`ARRecipeSerializers`、`ARCreativeTabs`
- 数据与资源：`WorkshopData`（挖掘标签、掉落表）、`WorkshopModels`（方块与物品模型）、`ArcaneLanguageProvider`（中英文）、JEI 分类 `concentrator`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过；DataGen 生成方块状态、方块与物品模型、掉落表、挖掘标签与中英文本。
- `gradlew runServer`：`Loaded 1313 recipes`（比上一轮多一条临时验证配方），无配方解析错误，`Loaded 1 concentrator recipe(s)`；随后移除临时配方，仓库中不留样本内容。
- 未验证：界面布局与实际点击、岩浆桶转换、连续合成与产物阻塞、进度与燃料的存档恢复、JEI 分类显示。

## 未做

- 手动挡的节奏小游戏、拉杆切换、熟练度与完美/累计奖励。
- 凝练仪配方内容：设计稿要求的高级与终极材料还没有物品定义，因此仓库里没有样本配方，设备在数据包给出配方前不会工作。
- 凝练仪的方块合成配方（与其它工坊设备一致，当前只有创造栏）。
- 流体能力（管道输入岩浆）。
