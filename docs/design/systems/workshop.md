# 功能方块

功能方块放在 `block.utility`。工坊设备包含研钵、窑炉、蒸馏器、铭刻仪、凝练仪、蕴仪、档案台、编纂仪和法杖装配台。 [技术架构](../architecture.md) · [功能方块玩法设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/index.md)

| 设备职责 | 实现归属 |
| --- | --- |
| 放置、方块状态、玩家使用入口 | `block.utility` 中的方块类 |
| 输入、输出、加工进度和持久化 | `block.utility` 中对应的 `BlockEntity` |
| 数据包配方的匹配与产出 | `block.utility` 在服务端读取 `RecipeManager` |
| 容器槽位和服务端校验 | `block.utility`，客户端界面在 `client` |
| 对应的 `BlockItem` | `item` |
| 玩家精进与法杖装配 | 设备分别调用 `spellbook` 与 `staff` |

## 加工边界

开始加工时校验输入、配方与设备状态。提交产出时保证一次加工只扣除一份输入并写入一次结果。设备的输出阻塞、结构失效、卸载、拆除和配方重新加载行为由设备详细设计确定。支持自动化的设备再按方向开放对应的物品处理能力。 [配方](https://docs.neoforged.net/docs/1.21.1/resources/server/recipes/) · [Capabilities](https://docs.neoforged.net/docs/1.21.1/inventories/capabilities/)

### 窑炉

- 原版熔炉在下、窑室在上时组成窑炉。成型后两格打开同一菜单，下半部持有全部库存和加工状态。成型沿用朝向、库存和已点燃燃料，原版熔炉的已产出经验在转换时结算。破坏一半时，另一半恢复为独立方块，窑炉库存随解体掉落。
- 四个通用插件槽从五种插件中选装。手持插件对任一半蹲下右键即可安装。菜单右侧按钮展开和收起插件槽。坩埚开启两个扩展输入槽，清空扩展输入后可取出坩埚。
- 数据包以 `arcane_renaissance:kiln` 声明配方。一项原料要求匹配一个输入槽，顺序任意，多余的非空输入槽使配方失配。各产物按配方顺序进入各自的产物槽。燃烧中输出受阻时，进度归零，已点燃的燃料继续消耗。两路产物可同时写入时才消耗原料。
- 首批配方为紫铜、琉璃和玄武锭。玄武锭在 `c:dusts/sulfur` 有可用物品时加载。观察窗由配方声明为所需插件。炉衬初始数值为加工时间缩短约 25%，新燃料燃烧时间增加约 25%。
- 配方的 `experience` 是每批经验，默认为 0。紫铜、琉璃和玄武锭分别为 0.7、0.1 和 1.0。窑炉保存累计经验，取出任一路产物时将累计经验结算成经验球，拆炉时在炉底结算剩余经验。结算时先取整数部分，再按小数部分的概率多给 1 点。风箱倍产和双产物共用同一批经验。

### 编纂仪

建议由主控方块统一拥有结构状态、库存与输出，其他结构部件转发交互。编纂仪按配方产出带法术 ID 的卷轴。需验证结构跨区块卸载、部件移除、加工恢复和重复交互。 [编纂仪](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/codifier.md) · [法术物品](../content/spell-items.md)
