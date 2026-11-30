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

编纂仪作为首个多方块案例，建议由主控方块统一拥有结构状态、库存与输出，其他结构部件转发交互。编纂仪按配方产出带法术 ID 的卷轴。需验证结构跨区块卸载、部件移除、加工恢复和重复交互。 [编纂仪](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/codifier.md) · [法术物品](../content/spell-items.md)
