# 法术物品

已确认法术卷轴和符卡采用原版附魔书的物品栈变体思路。每种载体有一个基础注册物品，物品栈组件指定承载的法术。原版附魔书用同一个注册物品承载多种附魔内容，并从注册表构造创造栏变体。 [原版物品组件说明](https://feedback.minecraft.net/hc/en-us/articles/26136167989005-Minecraft-Java-Edition-1-20-5-Armored-Paws) · [NeoForge Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/)

## 物品与行为

下表的注册路径和 `arcane_renaissance:spell_id` 是候选命名。当前组件方案按每个物品栈承载一个法术设计，演示卷轴复用同一组件。

| 载体 | 候选注册路径 | 来源与行为 |
| --- | --- | --- |
| 法术卷轴 | `spell_scroll` | 编纂、探索或奖励产出，使用后发起对应法术的解锁 |
| 符卡 | `spell_card` | 铭刻仪对照卷轴的法术和玩家解锁状态，产出同法术的符卡。使用时按符卡规则施法，应用符卡冷却 |
| 演示卷轴 | `demonstration_scroll` | 创造栏提供，物品呈现附魔光效，使用时按演示规则施法 |

## 实例构造和显示

- `item` 按物品类型和法术 ID 构造物品栈。配方、战利品、创造栏和奖励都引用这一物品表示。
- 物品类型决定学习、刻印或施法入口。组件决定目标法术。精进等级和玩家解锁由法术书系统查询。
- 名称、法系和稀有度从法术定义读取。创造栏从可用定义构造卷轴与演示卷轴变体，符卡按可刻印范围构造。具体展示范围和渲染方案随内容设计确定。
- 使用或匹配配方时在服务端解析法术 ID。建议对空组件和已移除法术显示具体原因，并保留原物品栈用于后续恢复。

验收验证两种以上法术使用相同基础物品 ID，通过组件区分卷轴解锁、符卡匹配和效果。另需验证组件保存、发包、缺失定义和数据包新增法术后的创造栏变体。 [法术卷轴](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/tools-materials/法术卷轴.md) · [法术刻印](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/inscriptions.md)

## 实现状态

R1 已实现 `spell_scroll` 与 `arcane_renaissance:spell_id` 组件：组件持久化并网络同步，使用时解锁，已掌握时保留物品，创造栏按已同步定义构造变体。R2.1 已接入[演示卷轴](../../implementation/casting.md#演示卷轴)。R2.2 已接入[符卡与冷却](../../implementation/casting.md#符卡)，铭刻仪与法术图标待实现。卷轴模型暂用原版纸张贴图。见[法术数据实现报告](../../implementation/spell-data.md)。
