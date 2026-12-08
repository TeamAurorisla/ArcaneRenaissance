# 技术架构

`item` 与 `block` 的组织方向已确认，工坊设备归入 `block.utility`。注册集中在 `registry`，按注册内容使用 `AR` 前缀命名，例如 `ARBlocks` 和 `ARItems`。事件集中在 `event`，语言资源由 DataGen 生成。其余包边界、状态归属和技术选型随系统细化。工程以现有单 NeoForge 项目及 `net.aurorisla.renaissance.arcane` 根包为基线。 [构建配置](../../build.gradle)

## 代码职责

| 包 | 职责 |
| --- | --- |
| `registry` | 注册定义和接线，包括方块、物品、属性、Attachment、Payload、命令、客户端图层和 DataGen Provider |
| `event`、`event.mana` | NeoForge 事件订阅、自定义事件和各系统的事件转接 |
| `command` | 命令树、权限、参数和指令反馈 |
| `item` | `Item` 实现和物品交互入口。包括卷轴、符卡、法杖物品、材料和 `BlockItem` |
| `block` | 建筑方块及公共方块逻辑 |
| `block.utility` | 功能方块的 `Block` 与 `BlockEntity` 实现、配方处理、容器和多方块控制 |
| `spell` | 法术定义、施法入口、候选与预览会话、效果执行 |
| `mana` | 双轨魔力状态、回复、支付、返还与超载 |
| `spellbook` | 解锁、精进、条件进度、保存的法术组和当前组 |
| `combat` | 伤害、抗性、积势与命中结算 |
| `staff` | 法杖组件的数据模型、材料属性、配装计算和强化规则 |
| `network` | Payload、同步与请求分发 |
| `client` | 客户端入口、输入、HUD、Screen、渲染和本地显示状态 |
| `compat` | 可选模组联动及其入口 |
| `datagen` | 语言、配方、标签、模型和其他生成资源的 Provider |

新类按职责归属。例如，铜系列方块和对应的 `BlockItem` 分别归 `block` 和 `item`。编纂仪的交互、结构检查、配方处理和库存管理归 `block.utility`。法杖物品在 `item` 接收使用操作，由 `staff` 提供装备属性，再由 `spell` 发起施法。

主入口把注册交给 `registry`，各事件订阅集中在 `event`。`network` 将请求交给领域系统，领域系统持有状态与校验规则。`client` 依赖共享的数据表示，客户端图层由客户端事件注册。联动通过已有领域入口接入，缺少可选模组时使用独立模组的默认行为。 [NeoForge 运行侧](https://docs.neoforged.net/docs/1.21.1/concepts/sides/) · [NeoForge 网络](https://docs.neoforged.net/docs/1.21.1/networking/payload/)

`ARCreativeTabs` 按法术、材料、工具、建筑方块的顺序注册创造栏标签。功能方块及其插件归入工具，原料与加工材料归入材料，建筑方块按系列排列。法术标签从可用法术定义构造符卡和卷轴等物品栈。空标签随首批内容一起出现在创造栏。

## 状态与数据

| 状态 | 建议载体 | 主写入方 |
| --- | --- | --- |
| 解锁、精进、已保存法术组、条件记录 | 可序列化的玩家 Attachment | `spellbook` |
| 当前魔力与超载进度 | 独立的玩家 Attachment，按生命周期决定持久化字段 | `mana` |
| 吟唱、候选、预览与本次施法校验状态 | 服务端战斗会话 | `spell` |
| 法术物品承载的法术、法杖部件与附加属性 | `ItemStack` Data Components | 对应物品或工作台通过系统入口构造 |
| 功能方块库存与加工进度 | 对应的 `BlockEntity` | `block.utility` |
| HUD、菜单与法术图鉴的显示状态 | 服务端同步给客户端的视图 | 对应服务端系统 |

玩家存档和物品组件引用稳定的带命名空间 ID。对缺失定义的建议是保留原 ID，暂停对应施法、解锁或配方操作，向玩家显示不可用原因。恢复数据包后可重新解析原 ID。具体兼容策略随数据格式在 Gate 前确认。 [Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments/) · [Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/) · [Block Entities](https://docs.neoforged.net/docs/1.21.1/blockentities/)

### R1 数据契约

| 数据 | R1 已有设计依据 | Gate 前待确认 |
| --- | --- | --- |
| 法术定义 | [法术数据契约](systems/spell-data.md)确定注册表 ID、字段及世界加载同步规则。卷轴和玩家记录引用该 ID | 按契约实施并验证独立服加载与同步 |
| 卷轴组件 | `item` 通过组件构造不同法术的卷轴，使用时由服务端解析 | 组件 ID，以及空组件或定义缺失时的显示和操作结果 |
| 法术书与双轨魔力 | 各系统负责自己的玩家数据，服务端写入并提供客户端视图 | 首次登录的初始值，死亡、换维度、重连和重启时各字段的保留或重置规则。法术组遇到缺失定义时的处理。同步字段、时机和接收方 |

## 内容定义与资源

- 方块、物品与流派通过游戏注册流程登记。法术定义由数据包注册表在世界加载时读取并同步。Saturn 提供施法使用的目标选择、条件与动作类型，奥法 Java 行为负责法术机制与结算。 [法术数据契约](systems/spell-data.md) · [注册表](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- 配方使用 `RecipeManager`。法术解锁名单和策略参数由服务端配置提供。物品与标签形式的材料属性有独立的数据来源，由法杖系统负责解释。 [配方](https://docs.neoforged.net/docs/1.21.1/resources/server/recipes/) · [配置与技术约定](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/technicality.md)
- 手工维护的资产和定义放在 `src/main/resources`，生成资源放在 `src/generated/resources`。语言条目由 DataGen 维护。每个输出路径由一个来源维护。材料资料库提供材料 ID 和设计说明，运行时按明确的物品、标签与结构化配方工作。 [构建配置](../../build.gradle) · [材料维护说明](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/guidelines/document/materials.md)

## 配置与统计

- 初始解锁名单以法术 ID 指定，由服务端配置提供；魔力容量、恢复速率、超载与积势参数、法杖平衡数值先作为默认值或原型测试值记录在各系统页，机制稳定后再补独立参数表，记录键名、默认值、取值范围与生效时机。
- 法术的精进材料、工坊配方、材料与符文属性继续由数据包定义，不走配置。
- 新增法术使用数量与精进次数的统计项，在施法成立与精进成功时按法术 ID 累计，供后续数据分析。统计只记录成功结算，失败、取消与过期请求不计数。
- 材料、模具、符文、法杖效果与工坊配方均为数据驱动：运行时按物品、标签与结构化数据工作，Java 侧只保留匹配与结算逻辑。 [配置与技术约定](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/technicality.md)

## 独立模组与《航迹》

| 内容 | 独立模组职责 | 《航迹》接入方式 |
| --- | --- | --- |
| 初始法术与玩法参数 | 提供独立游玩默认值，初始名单使用法术 ID。R1 确认样本默认值和生效时机 | 使用服务端配置调整默认名单及参数 |
| 获取与成长 | 提供独立生存所需的配方与战利品 | 通过配方、战利品和任务奖励安排章节进度。具体接入点随对应系统确认 |
| 顿悟与概率暴击 | 提供独立模式的成长与伤害结算 | 通过可选联动接入。触发与回退细节随联动设计确认 |
