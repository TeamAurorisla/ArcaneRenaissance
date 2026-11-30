# Mana 基础实现 Plan

状态为已实现。本轮交付玩家双轨魔力的存储、服务端管理、最小回复原型、事件和自身状态同步。Mana 可以独立联调。法术支付、施法事务、超载、命中返还、正式回复规则和 HUD 随对应设计推进。 [魔力 Design](../design/systems/mana.md) · [R1 交付范围](../design/README.md#r1-范围与验收)

## 1. 先接通 Attachment 和 Manager

在 `mana` 内注册一个 `arcane_renaissance:mana` 玩家 Attachment，以 `Codec` 持久化 `stable`、`dynamic` 两轨当前储量。使用不可变数据，两轨统一由一个服务端 `ManaManager` 读写。建议储量使用 `double`，以支持倍率产生的小数收益。施法费用的精度和取整随施法设计确定。上限和回复倍率由属性读取，存档只存实际储量。 [NeoForge Attachment 源码](https://github.com/neoforged/NeoForge/blob/21.1/src/main/java/net/neoforged/neoforge/attachment/AttachmentType.java)

| 生命周期 | 计划行为 |
| --- | --- |
| 首次进服或旧存档缺少 Attachment | 建议初始化为稳态满、涌态 0 |
| 退出、重连、服务器重启 | 保存和恢复两轨储量，载入后按当前有效上限收敛。建议原型只累计在线游戏刻 |
| 死亡后复活 | 以复活玩家的有效上限填满稳态，涌态清零。重新开始自然回复计时 |
| 普通换维度、从末地返回 | 建议保留当前储量，按有效上限收敛，并重发当前快照 |

`copyOnDeath` 保持默认关闭。NeoForge 负责正常存取与末地返回时的非死亡复制。登录、重生和换维度事件标记需要刷新快照。用 `PlayerRespawnEvent` 区分死亡复活和末地返回。死亡后，在新玩家首个服务端 `PlayerTickEvent.Post` 读取装备修饰生效后的上限，先完成重置，再运行常规回复并发送首个快照。初始化和加载由 Manager 的生命周期入口处理。

`ManaManager` 对同事提供 `snapshot(ServerPlayer)` 和 `gain(ServerPlayer, ManaPool, amount, context)` 两个候选入口。调用时传入玩家，需要写入时通过 `ManaPool` 指定稳态或涌态。Manager 读取该玩家的 Attachment，统一处理校验、上限、写入和魔力事件。上限下降时削去超出部分，上限提高时保留当前储量。自然回复、攻击和玩家生命周期事件由各自的监听入口接到 Manager。

## 2. 注册玩家属性和回复钩子

建议通过 `RangedAttribute` 注册三个玩家属性，用 `EntityAttributeModificationEvent` 加入 `EntityType.PLAYER`。原型用玩法稿的两轨默认上限，使用以下候选 ID。总可用量在查询时由两轨当前值相加。

| 属性路径 | 原型基础值 | 用途 |
| --- | --- | --- |
| `mana.max_stable` | 10 点 | 稳态容量 |
| `mana.max_dynamic` | 10 点 | 涌态容量 |
| `mana.stable_regen_rate` | `1.0`（100%） | 稳态自然回复倍率，可由属性修饰器调整 |

代码提供稳态基础回复量每秒 1 点，以及涌态每次有效命中的基础获得量 1 点。需要开放调参时，可由服务端 Config 覆盖这些基础值。装备或药剂通过属性修饰器调整容量和稳态回复倍率。环境、命中目标等临时条件可通过单次事件调整本次申请量。 [玩家属性注册事件](https://github.com/neoforged/NeoForge/blob/21.1/src/main/java/net/neoforged/neoforge/event/entity/EntityAttributeModificationEvent.java)

| 建议事件 | 触发位置和约定 |
| --- | --- |
| `ManaGainEvent.Pre` | `gain` 写入前，在 NeoForge 游戏事件总线上触发。包含玩家、魔力轨、来源与本次申请量，攻击来源可附目标和伤害来源。监听器可改写申请量或取消，Manager 在事件返回后按当前储量和上限计算实际增加量。只结算有限且大于零的申请量 |
| `ManaChangedEvent` | Manager 提交实际储量变化后触发一次，提供前后快照和变化原因。用于观察真实结算结果，事件不可取消。无变化的请求、存档载入和客户端同步不触发 |

## 3. 接上两个可替换的原型来源

| 来源 | NeoForge 入口和最小规则 |
| --- | --- |
| 自然回复 | `PlayerTickEvent.Post` 只处理活着的 `ServerPlayer`。每累计 20 个在线游戏刻，以 `基础每秒回复量 × mana.stable_regen_rate 的有效倍率` 向 Manager 申请稳态回复。100% 时申请 1 点，50% 时申请 0.5 点。稳态已满时跳过申请，满值期间不积攒回复次数 |
| 攻击回魔 | 建议原型监听 `LivingDamageEvent.Post`。当 `ServerPlayer` 以原版 `PLAYER_ATTACK` 直接造成另一生命实体损失生命时，向攻击者申请 1 点涌态。原型按实际受伤目标计次，横扫可对多个目标分别计次。正式攻击与受击的触发范围留待后续规则 |

两条监听器只判断触发并请求 `gain`，可在正式回复规则确定后替换。自然回复按基础量、倍率、单次事件、容量裁剪的顺序结算，原型时间间隔为游戏时间 20 刻。 [NeoForge 伤害事件](https://github.com/neoforged/NeoForge/blob/21.1/src/main/java/net/neoforged/neoforge/event/entity/living/LivingDamageEvent.java)

## 4. 同步和验收

建议用一个仅发给玩家本人的 S2C Payload 同步两轨当前量和有效上限。登录、复活、换维度发送完整快照。其余时间在服务端玩家刻结束时比较四个字段，只发送变化后的快照，同一刻的多次更新合并。客户端只持有显示用副本，在离开连接时清除。本项目锁定的 NeoForge 21.1.268 也支持 Attachment 内置同步。这次使用单个 Payload 同时发送储量和属性推导出的上限，可以用同一份快照验收两者。DataGen 和可选依赖在本轮无需求。 [Payload 注册](https://docs.neoforged.net/docs/1.21.1/networking/payload/) · [Attachment 同步源码](https://github.com/neoforged/NeoForge/blob/21.1/src/main/java/net/neoforged/neoforge/attachment/AttachmentType.java)

1. Java 21 构建，启动开发客户端和独立服。用开发测试夹具设置不同的双轨储量，验证上限限制和序列化往返。
2. 从低于上限的稳态开始，验证默认倍率 100% 时每 20 刻回复 1 点。通过 `/attribute` 添加修饰器，把有效倍率分别改为 50%、150% 和 0%，核对每次分别回复 0.5、1.5 和 0 点。再用临时测试监听器修改和取消一次 `ManaGainEvent.Pre`，核对最终储量与收到的事件。
3. 近战实际造成生命伤害，攻击者获得 1 点涌态。空挥、零生命伤害和远程攻击均不触发本轮原型。测试涌态满值和横扫多个目标。
4. 独立服双玩家检查彼此只能收到自己的快照。重连和重启保留当前量。从末地返回以及普通换维度都保留当前量。持有改变上限的修饰器时分别验证死亡后按复活时有效上限填满稳态，涌态归零，以及存活时上限变化后的快照。

## 实测结果

2026-11-30，在 Minecraft 1.21.1、NeoForge 21.1.268、Java 21 的开发环境验收。离线构建通过，临时测试夹具仅加入开发启动类路径。

- 独立服双客户端只收到各自快照。有效近战获得 1 点涌态，横扫两个目标获得 2 点，空挥、远程和零生命伤害保持原值。涌态达到上限后保持满值。
- 0%、50%、100% 和 150% 的回复倍率分别得到 0、0.5、1 和 1.5 点。事件可改写或取消单次回复，非有限量不会写入状态。降低上限会裁剪储量，抬高上限时保留原有储量。
- 普通换维度、末地返回、重连和服务器重启保留两轨数值。断开后，客户端清除缓存的快照。
- 设稳态基础上限 20，持有提供 4 点容量的装备。死亡重生后，服务端和客户端均观测到稳态 `24/24`、涌态 `0/10`。

后续加入的指令、临时 HUD 和注册重组见 [实现及测试报告](../implementation/mana-tools.md)。
