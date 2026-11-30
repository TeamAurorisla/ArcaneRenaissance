# 双轨魔力

稳态魔力可自然回复，涌态魔力通过符合条件的攻击或受击补充。法术按实际费用从两类魔力支付，缺口达到条件时允许超载。HUD 显示两类储量及各自上限。 [魔力](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/index.md) · [魔力超载](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/mana-overload.md)

## 建议实现

- 玩家持有独立的 NeoForge Data Attachment。它承载两类当前储量和超载所需状态。上限由配置、状态效果与超载修正推导。
- `mana` 提供费用判定、支付、回复和返还入口。施法先取得判定结果，确认成立时由 `mana` 完成一次写入。失败的请求保留原储量。
- 超载记录的时间表示由生命周期规则决定。需要持久化的字段使用 Attachment 序列化，登录和重生时按规则恢复状态后再同步。
- NeoForge 1.21.1 的玩家 Attachment 通过显式 Payload 同步。建议登录和重生后发送完整状态，运行中按实际变更同步。客户端依据最后收到的状态绘制 HUD。 [Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments/)

## 待定规则与验收

详细设计需确定费用单位和取整、两轨扣除顺序、命中返还去向与超载返还上限、回魔事件过滤、离线期间计时，以及死亡和换维度时的储量与惩罚处理。原型需覆盖费用刚好足够、超载边界、惩罚期间的正常支付、重复请求、重连和重生后的 HUD 一致性。
