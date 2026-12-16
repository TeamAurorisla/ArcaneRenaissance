# Saturn 与奥法施法流程

适用版本为 Minecraft 1.21.1、NeoForge 21.1.268、Saturn 1.5.1。[Saturn 源码基线](https://github.com/IAFEnvoy/Saturn/tree/567981f45d3577b187b639b4baae032e64ffcff6) · [API 文档](https://github.com/IAFEnvoy/Saturn/blob/567981f45d3577b187b639b4baae032e64ffcff6/docs/API.md#L222) · [基础施法原型](casting.md)

## 新增法术时优先复用 Saturn

**推荐先查土星库（Saturn）已有的实现，再决定需要自己写哪些逻辑。** 判断能否复用时，重点核对目标筛选顺序、效果覆盖规则和执行时机。简单的一次性效果直接调用原版 API 即可。

1. **选择目标。** 用 `TargetSelector` 或 `Shape` 查询范围。若法术要求最近三个有效敌人，先过滤友军与不可见目标，再排序取三个，参考霜风。
2. **判断条件并执行效果。** 优先组合 `EntityCondition`、`EntityAction` 和 `BiEntityAction`。需要动态数值时再引入 `NumberProvider`。先确定条件在哪一刻检查，例如余晖在第二次治疗前才读取血量。
3. **安排延迟。** 固定延迟或周期任务优先用 `TickDispatcher`，有等待和分支的多段效果优先用 `TimelineRunner`。通过奥法的 `SpellEffects` 推进，明确哪些值在释放时保存，哪些在生效时重读。烬火印保存落点，爆发时才查询实体。
4. **验证结算。** 用[演示卷轴](casting.md#演示卷轴)单测法术效果，再用施法测试器验证取消、失败和成功路径。支付和候选补位由奥法统一提交，后续命中、分支和延迟动作都不能重复提交。

## 当前可以依赖什么

R2.1 已有一条可复用的服务端路径。测试器开始吟唱，服务端校验会话编号、槽位、20 tick 等待、目标与支付条件。成立时按涌态、稳态、超载的顺序支付，更新一次候选，再调用行为。每个新法术可以独立注册行为和数据，沿用这条路径。后续脉冲、命中与延迟爆发都不重入施法提交。

目前适合做法术内容原型。正式施法仍需处理法杖与其他来源、战斗状态、多人联机及操作手感。现有火球与落雷会在敌我过滤前截取一个目标。友军是否应遮挡锁定仍需决定。现有投射物的命中特效仍集中在种类分支，增加更多投射法术时建议由具体行为接收命中回调。

## 试用三个案例

在有权限的测试世界输入 `/ar cast examples`，主手拿施法测试器。按住右键，滚轮选法，松开确认。左键取消。命令会保存解锁记录并切到示例组，不覆盖已有组。空角色只解锁这三个，三个都在候选栏。已有其他法术时按 ID 顺序补满可用槽位，最多八个，想换候选可用 `/ar cast redraw`。用 `/ar cast select 1` 切回第一组。原来的 `/ar cast setup` 仍提供十个基础样本。

| 法术 | 消耗 | 怎么看效果 |
| --- | ---: | --- |
| 霜风 `frost_fan` | 4 | 面向多个生物平视释放。雪花标出前方锥形，最近三个有效目标受到 4 秒减速 III。把同队实体放在前面，观察它是否占用名额 |
| 烬火印 `ember_seal` | 6 | 对地施放，出现半径 3 格的火圈。立即转身离开，20 tick 后原地爆发。按爆发时位置判定，命中造成 5 点原型伤害，伤害生效后点燃 3 秒 |
| 余晖 `afterglow` | 5 | 先受伤再施放，立刻回复 3 点生命，20 tick 后再回复 3 点。第二次治疗前若生命值不超过 10 点，先获得 5 秒伤害吸收 I。切走测试器也会生效 |

效果、数值和粒子均用于机制验证。霜风与烬火印沿用奥法当前的攻击目标条件，中立生物也可能受影响。烬火印检查球形距离，未额外检查爆心与生物间的墙体。霜风空挥和烬火印落空都已经成立，仍然消耗魔力。

## 三种实现方式

### 霜风 · 先确定范围，再挑目标

[FrostFanBehavior](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/FrostFanBehavior.java) 在 AREA 行为里调用 `ConeTargetSelector`。半角 35°，长度 8，中心线遇墙时缩短。选择器的 `limit=0` 保留所有候选，也跳过排序。奥法再做生物类型、敌我、PvP、单体视线校验，按距离与实体 ID 排序，最后取三个。调用 Saturn 的 `ApplyEffectAction` 施加减速。这里的锥形查询发生在效果执行时，不改变初始锁定规则。

避免在有额外目标要求时过早截断。实测射线上前排友方、后排敌方时，`limit=1` 会只返回友方，过滤后火球退回普通投射。单改成零也不会自动得到最近目标。需要随机顺序时先过滤再抽样。

### 烬火印 · 固定落点，延迟一次执行

[EmberSealBehavior](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/EmberSealBehavior.java) 沿用 SUMMON 的落点检查，保存世界和坐标。烬火印用 `TickDispatcher.scheduleOnce` 安排一次任务，烬火迸发复用该行为安排三次。R2.2 通过 [SpellCastContext](casting.md) 在调度前固定伤害，爆发时查询目标。爆发时跳过未加载的中心区块，调用 `Shape.SPHERE.entities` 查询现场实体，再检查资格和伤害结果。Saturn 的 `AreaTargetSelector` 查询包围盒，不能直接代表球体。奥法的 `BurnAction` 保留更长的已有燃烧时间，直接使用 `SetOnFireAction` 可能缩短它。

### 余晖 · 延迟后重新判断条件

[AfterglowBehavior](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/AfterglowBehavior.java) 首次治疗直接用 `HealAction`。每次施法创建独立的 `TimelineRunner`，共享只读节点定义。时间轴先执行 `IdleEntry(20)`，再用 `BranchEntry` 与 `HealthCondition` 读取当下血量，高于阈值跳过护盾节点。两条路径最后都执行治疗。

[SpellEffects](../../src/main/java/net/aurorisla/renaissance/arcane/spell/cast/SpellEffects.java) 在本次施法提交前推进已有任务，新时间轴从下一 tick 开始。预算 8 足够同一 tick 完成等待、条件与两个动作。若首次调用为 T+1，第二段发生在 T+20。把预算降为 1 会推迟后续节点。这里按实际推进次数计时，固定截止时间优先选调度器。

已成立效果独立于手持物和选法会话，换物品不会撤销。任务不写入存档，进入新维度、重生或重新登录会清空。新效果若要求离线继续、跨维度生效或继承施法时的属性，需要先定义生命周期和快照字段。

## 复用取舍

| 需求 | 优先选择 | 奥法仍负责 |
| --- | --- | --- |
| 单次治疗、状态、粒子 | 原版调用或 Saturn Action | 条件、效果数值和业务语义 |
| 射线、扇形、球形查询 | Ray、Cone、Shape | 敌我、视线、排序、人数及释放回退 |
| 单次延迟或周期任务 | TickDispatcher | 推进时钟、取消、区块与维度 |
| 多段、分支、等待 | TimelineRunner | 每次施法的上下文、预算和生命周期 |
| 特殊投射物 | 奥法生成和跟踪 | 初始化目标、伤害、表现与命中回调 |
| 伤害与击退 | 奥法战斗结算及原版接口 | 直接伤害实体、施法者、流派和返还。通用 push 与生物击退语义不同 |

法术公共字段与精进覆盖规则见[法术数据契约](../design/systems/spell-data.md#法术行为的实现建议)。
