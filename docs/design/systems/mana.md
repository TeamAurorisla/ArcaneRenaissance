# 双轨魔力

稳态魔力可自然回复，涌态魔力通过符合条件的攻击或受击补充。法术按实际费用从两类魔力支付，缺口达到条件时允许超载。HUD 显示两类储量及各自上限。 [魔力](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/index.md) · [魔力超载](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/mana-overload.md)

## 建议实现

- 玩家持有独立的 NeoForge Data Attachment。它承载两类当前储量和超载所需状态。上限由配置、状态效果与超载修正推导。
- `mana` 提供费用判定、支付、回复和返还入口。施法先取得判定结果，确认成立时由 `mana` 完成一次写入。失败的请求保留原储量。
- 超载记录的时间表示由生命周期规则决定。需要持久化的字段使用 Attachment 序列化，登录和重生时按规则恢复状态后再同步。
- 服务端同步玩家魔力视图。建议登录和重生后发送完整状态，运行中按实际变更同步。客户端依据最后收到的状态绘制 HUD。基础实现的同步方案见 [Mana Plan](../../plan/mana.md)。

## 基础原型

两轨储量保存在同一个玩家 Attachment，由服务端 `ManaManager` 统一管理。死亡复活后稳态回满、涌态清零。稳态自然回复倍率默认 100%，乘以代码中的基础回复量，原型基础量为每秒 1 点。原型攻击基础获得量为 1 点涌态。需要开放调参时可由服务端 Config 覆盖基础值。原型的攻击判定、属性和事件方案见 [Mana Plan](../../plan/mana.md)。

已有单轨扣除 `deduct` 和双轨普通支付 `consume`。普通支付由调用方传入优先轨，足额时一次提交两轨，余额不足时保留两轨原值。施法可先通过 `canConsume` 预查，再在确认成立时用 `consume` 重新校验并提交。 [ManaManager 方法列表](../../implementation/mana-tools.md#manamanager-方法列表)

## 待定规则与验收

详细设计需确定费用单位和取整、两轨扣除顺序、命中返还去向与超载返还上限、正式回魔事件过滤、离线期间计时、换维度时的储量，以及死亡和换维度时的超载惩罚处理。后续施法验收覆盖费用刚好足够、超载边界、惩罚期间的正常支付、重复请求及 HUD 一致性。基础原型的存档、重连和重生验收见 [Mana Plan](../../plan/mana.md#4-同步和验收)。
