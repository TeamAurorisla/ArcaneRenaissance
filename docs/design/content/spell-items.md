# 法术物品

已确认法术卷轴和符卡采用原版附魔书的物品栈变体思路。每种载体有一个基础注册物品，物品栈组件指定承载的法术。原版附魔书用同一个注册物品承载多种附魔内容，并从注册表构造创造栏变体。 [原版物品组件说明](https://feedback.minecraft.net/hc/en-us/articles/26136167989005-Minecraft-Java-Edition-1-20-5-Armored-Paws) · [NeoForge Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/)

## 物品与行为

下表的注册路径和 `arcane_renaissance:spell_id` 是候选命名。当前组件方案按每个物品栈承载一个法术设计，三种载体复用同一组件。

| 载体 | 候选注册路径 | 来源 | 使用时 |
| --- | --- | --- | --- |
| 法术卷轴 | `spell_scroll` | 编纂仪按配方产出；探索、战斗、任务与精进奖励也可直接给出 | 解锁对应法术，消耗卷轴 |
| 符卡 | `spell_card` | 铭刻仪刻印 | 直接释放法术，不消耗魔力，按符卡冷却 |
| 演示卷轴 | `demonstration_scroll` | 仅创造栏 | 直接释放法术，不消耗魔力，无冷却 |

## 法术卷轴

- 卷轴是进入正式法术研究后的标准产物。编纂仪建成前，玩家只能通过探索、战斗与任务接触少量法术。
- 使用卷轴即解锁对应法术，并把该法术记为初识等级。相同配方可以重复产出同一法术的卷轴。
- 已经掌握该法术时，卷轴保留在物品栏，不消耗。

## 符卡

- 符卡是法术刻印的产物，以奥秘石板为基础材料。制作还要求玩家持有对应法术的卷轴并已解锁该法术，另需大量对应流派的材料。刻印由铭刻仪完成，规则见[铭刻仪](../systems/workshop.md#铭刻仪)。
- 符卡可以在战斗中快速释放，不消耗魔力，但拥有较长的冷却时间。冷却时长与存放位置待定，普攻、魔弹与其他法术不共享该冷却。
- 符卡效果与原法术相同，但不受玩家属性和法术精进影响，按初识等级结算。
- 视觉上符卡是一块石板，表面为符文图案。图案颜色对应法术流派，石板底纹对应稀有度。
- 符卡与演示卷轴的分界：符卡是生存玩法的一部分，有冷却且不吃属性；演示卷轴只是创造模式的试用载体，受属性影响且无冷却。

## 演示卷轴

- 演示卷轴只在创造模式物品栏中出现，不能合成、掉落或由奖励获得。
- 使用时不消耗魔力，受玩家属性影响，没有冷却。用于展示与试玩法术。
- 纹理与普通法术卷轴相同，额外带附魔光效。

## 实例构造和显示

- `item` 按物品类型和法术 ID 构造物品栈。配方、战利品、创造栏和奖励都引用这一物品表示。
- 物品类型决定学习、刻印或施法入口。组件决定目标法术。精进等级和玩家解锁由法术书系统查询。
- 名称、流派和稀有度从法术定义读取。创造栏从可用定义构造卷轴与演示卷轴变体，符卡按可刻印范围构造。
- 使用或匹配配方时在服务端解析法术 ID。对空组件和已移除法术显示具体原因，并保留原物品栈用于后续恢复。

验收验证两种以上法术使用相同基础物品 ID，通过组件区分卷轴解锁、符卡匹配和效果。另需验证组件保存、发包、缺失定义和数据包新增法术后的创造栏变体。 [法术卷轴](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/tools-materials/法术卷轴.md) · [符卡](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/tools-materials/符卡.md) · [演示卷轴](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/tools-materials/演示卷轴.md) · [法术刻印](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/inscriptions.md)

## 实现状态

`spell_scroll`、`staff`、`demonstration_scroll` 与 `spell_card` 都已注册，共用 `arcane_renaissance:spell_id` 组件：组件持久化并网络同步，创造栏为每个定义生成三种载体。卷轴使用时解锁，已掌握时保留物品；演示卷轴不耗魔力、无冷却；符卡不耗魔力、按初识结算、共享 1200 tick 冷却。符卡可由铭刻仪以「奥秘石板 + 模具图纹 + 纸」刻印产出，模具为创造栏物品。法术图标与正式模型未实现，三种物品暂用纸张贴图。见[法术数据实现报告](../../implementation/spell-data.md)、[施法链实现报告](../../implementation/spell-casting.md)与[铭刻仪实现报告](../../implementation/inscriber.md)。
