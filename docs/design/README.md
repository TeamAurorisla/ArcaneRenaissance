# 奥法新生 Design

状态为 `in-design`。本版覆盖独立模组的整体技术设计，供系统详细设计和后续 Plan 使用。R1 数据层已按[法术数据契约](systems/spell-data.md)实现，记录见[法术数据实现报告](../implementation/spell-data.md)。

## 范围

奥法新生是《航迹》的核心魔法模组，也支持独立生存游玩。独立进程从初始法术与入门法杖开始，经由战斗、探索和材料加工，扩展到卷轴解锁、档案台精进和法杖强化。《航迹》通过配置、配方、战利品与联动安排整合包的章节节奏，承接顿悟和概率暴击等扩展。 [《航迹》法术系统](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/index.md)

平台基线为 Minecraft 1.21.1、NeoForge 21.1.268、Java 21，模组 ID 为 `arcane_renaissance`。仓库目前提供模组加载入口，并已配置客户端、独立服务器、DataGen 和 GameTest 启动入口。平台能力依据版本文档和已有源码核对，具体系统的验收由后续原型和测试完成。 [平台配置](../../gradle.properties) · [构建配置](../../build.gradle)

## 已确认的仓库决定

- 仓库 Design 记录技术方案和开发所需的内容明细。《航迹》的机制页和资料库继续提供玩法来源。
- Java 使用 `item`、`block` 包承载物品和方块，工坊设备放在 `block.utility`。 [架构](architecture.md)
- 注册集中在 `registry`，事件集中在 `event`，模块事件可放入 `event.mana` 等子包。语言文件由 DataGen 生成。 [架构](architecture.md)
- 法术卷轴与符卡沿用原版附魔书的物品栈变体思路。组件结构和演示卷轴的复用方案见[法术物品](content/spell-items.md)。

## 系统索引

| 设计 | 负责的问题 |
| --- | --- |
| [架构](architecture.md) | 包职责、系统依赖、存档、资源、网络和联动边界 |
| [施法与战斗](systems/spellcasting.md) | 战斗会话、候选补位、效果与伤害 |
| [法术、流派与流派属性](systems/spell-data.md) | 法术数据格式、Saturn 接入和施法样本 |
| [魔力](systems/mana.md) | 双轨储量、支付、超载、Attachment 与同步 |
| [法术成长](systems/spell-progression.md) | 解锁、精进、一次性条件与法术组 |
| [法杖与材料](systems/staff.md) | 法杖物品状态、材料数据与属性计算 |
| [功能方块](systems/workshop.md) | 工坊设备、配方、库存、容器与多方块 |
| [法术物品](content/spell-items.md) | 卷轴、符卡、演示卷轴及其变体的构造规则 |
| [建筑方块](content/building-blocks.md) | 方块系列、变体、注册 ID 与资源需求 |

## 进入 Plan 的条件

整体 Design Gate 当前为 `blocked`。各阶段可独立复审，通过后按依赖进入 Plan。R1 复审前需确认下列交付范围，以及[架构中列出的加载、存档和同步决策](architecture.md#r1-数据契约)。R1 数据契约已实现，并通过编译、DataGen 与专用服启动校验；Gate 结论仍待确认。 [RoadMap](../ROADMAP.md) · [Todo List](../TODO.md)

### 设计稿补齐

本目录的设计细节以[《航迹》文档](https://github.com/TeamAurorisla/BTW-Document)为准，同步版本 `9ea0cde`。上游与本地冲突时以上游为准；上游尚未确定的条目在本地写明「待确认」，本地自行引入的取值（例如原型恢复量、施法冷却）标注为本地实现约定。上游把具体法术、材料、附魔、状态效果与流派属性条目放在资料库，本目录只记录规则与数据格式。

已写死的规则（候选补位、吟唱、伤害公式、精进材料、设备槽位与配方、符卡与演示卷轴差异、法杖权重与组合参数）可直接进入实现；各页末尾的「待确认」列出仍需原型或数值验证的条目。 [法术机制](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mechanics.md) · [施法与伤害结算](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/combat-resolution.md)

## R1 范围与验收

R1 是首批开发候选。交付法术定义加载与 ID 查询、卷轴的物品栈组件，以及法术书和双轨魔力的最小可存储、可同步状态。拟用解锁记录、已保存法术组及当前组、两轨当前储量作为样本状态。卷轴实际解锁、玩家编组操作、候选补位、魔力支付与命中随 R2 验收，精进与工坊按 RoadMap 推进。

| 验收场景 | 预期结果 |
| --- | --- |
| 加载两个样本法术并分别构造卷轴 | 卷轴共用基础物品 ID，组件分别引用对应的法术。物品保存并重新读取后仍能解析到原法术 |
| 独立服使用两个玩家的不同样本状态 | 各自客户端收到对应的法术书和魔力视图。一名玩家的状态变更只更新该玩家的视图 |
| 重连与服务器重启 | 按已确认的生命周期规则恢复持久字段，再发送当前视图 |
