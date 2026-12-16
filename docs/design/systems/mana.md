# 双轨魔力

稳态魔力可自然回复，涌态魔力通过符合条件的攻击或受击补充。法术按实际费用从两类魔力支付，缺口达到条件时允许超载。HUD 显示两类储量及各自上限。 [魔力](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/index.md) · [魔力超载](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mana/mana-overload.md)

## 建议实现

- 玩家持有独立的 NeoForge Data Attachment。它承载两类当前储量和超载所需状态。上限由配置、状态效果与超载修正推导。
- `mana` 提供费用判定、支付、回复和返还入口。施法先取得判定结果，确认成立时由 `mana` 完成一次写入。失败的请求保留原储量。
- 超载记录的时间表示由生命周期规则决定。需要持久化的字段使用 Attachment 序列化，登录和重生时按规则恢复状态后再同步。
- 服务端同步玩家魔力视图。建议登录和重生后发送完整状态，运行中按实际变更同步。客户端依据最后收到的状态绘制 HUD。实现上 HUD 已改由 Saturn 的 `saturn:resource` 资源条渲染，数值经资源附件同步，见[实现报告](../../implementation/mana-tools.md)。基础实现的同步方案见 [Mana Plan](../../plan/mana.md)。

## 基础原型

两轨储量保存在同一个玩家 Attachment，由服务端 `ManaManager` 统一管理。死亡复活后稳态回满、涌态清零。稳态自然回复倍率默认 100%，乘以代码中的基础回复量，原型基础量为每秒 1 点。原型攻击基础获得量为 1 点涌态。需要开放调参时可由服务端 Config 覆盖基础值。原型的攻击判定、属性和事件方案见 [Mana Plan](../../plan/mana.md)。

已有单轨扣除 `deduct` 和双轨普通支付 `consume`。普通支付由调用方传入优先轨，足额时一次提交两轨，余额不足时保留两轨原值。施法先扣涌态，再扣稳态，仍有缺口时按已有超载规则判定。服务端在最终校验通过后调用一次 `consume`，传入 `ManaPool.DYNAMIC` 与 `OverloadPolicy.ALLOW_OVERLOAD`。 [ManaManager 方法列表](../../implementation/mana-tools.md#manamanager-方法列表)

超载与双轨储量共用 Mana Attachment。超载启动后，稳态上限先扣 4 点，保持 30 秒，再按秒回升，约 60 秒解除。离线暂停计时，换维度和死亡保留惩罚。`ManaManager.isOverloaded` 提供服务端状态，Mana HUD 同步显示超载剩余时间。 [魔力超载 Plan](../../plan/mana-overload.md)

## 待定规则与验收

详细设计需确定费用单位和取整、命中返还去向与超载返还上限，以及正式回魔事件过滤。后续施法验收覆盖支付与施法事务的接入、重复请求及 HUD 一致性。单独的 Mana 验收见 [实现及测试报告](../../implementation/mana-tools.md#测试报告)。
