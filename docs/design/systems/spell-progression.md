# 法术成长与法术书

法术书系统负责玩家的解锁、精进、一次性条件完成记录、法术组及当前组。档案台和随身界面提供同一份玩家状态的不同入口。 [法术获得](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/acquisition.md) · [法术精进](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mastery.md) · [法术界面](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/gui/spell-ui.md)

## 建议实现

- 使用玩家持久化 Attachment，按法术 ID 保存解锁与等级，另存条件记录、法术组和当前组。每组固定八槽，提交时校验解锁资格、重复法术和已解锁数量对应的编组规则。
- 初始解锁、卷轴获取和整合包奖励进入同一个解锁入口，避免同一资格由不同来源重复写入。法术卷轴由物品栈组件提供目标法术 ID。 [法术物品](../content/spell-items.md)
- 档案台在服务端重新检查下一精进等级、材料和必需条件。成功时消耗材料并提升一级。同一份输入的重复请求只允许一次结算。
- 精进阶段使用固定的 `SpellMastery` 枚举。材料、阶段覆盖与 Saturn 条件读取自[法术定义的 `mastery`](spell-data.md#精进-mastery)，一次性达成记录由法术书维护。
- 法术书系统提供当前编组读取和战斗期间的编辑校验入口。施法系统使用编组变化更新候选会话。

详细设计需确定初始资格发放时机、重复卷轴的消耗行为、可选条件的补领规则，以及已保存法术被数据包移除时的显示和编组校验。验收覆盖两入口的状态一致性、精进失败的资源保留和重连后的存档恢复。
