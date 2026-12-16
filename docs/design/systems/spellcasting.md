# 施法与战斗

本页沿用《航迹》的法术组、候选和施法成立规则，记录服务端执行边界。 [法术机制](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mechanics.md) · [施法与伤害结算](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/combat-resolution.md)

## R2.2 施法原型

当前使用[施法测试器](../../implementation/casting.md)验证吟唱、目标、魔力支付、候选补位与效果。积势与符卡已接入。法杖、魔弹、正式战斗状态与命中返还留待后续。测试器不附带属性修正，涌态优先，稳态其次，最后尝试超载。输入方式及数值均为原型。

## 定义与会话

- **法术定义**、法系与法系属性遵循[法术数据契约](spell-data.md)。奥法负责释放与施法成立，Saturn 提供目标选择、条件和动作接口。
- **当前法术组**由[法术书系统](spell-progression.md)保存。**候选和预览**由施法会话生成。首抽最多放入四个不同法术，有剩余法术时生成一张预览。施法成立后按现行规则补位。取消选择或校验失败时保留原组。
- **施法来源**决定费用、冷却、属性修正与是否使用候选组。法杖、符卡和演示卷轴可共享效果执行层，分别调用各自的使用规则。 [法术物品](../content/spell-items.md)

## 执行边界

1. 客户端提交选法意图。建议以服务端提供的会话标识和候选槽定位本次请求。
2. 服务端校验会话、物品、候选、吟唱、目标、魔力和积势，计算本次施法结果。
3. 施法成立时只更新一次魔力、耐久、积势和候选组。随后执行即时效果或创建延迟效果。投射物落空仍按已成立的施法处理。
4. 命中逻辑处理伤害、状态和特定法术的返还。客户端显示服务端同步的状态及结果。

R2 在上述流程上补服务端时序。需明确进出战斗的判定、战斗状态由谁提供给 `spellbook` 校验编组、当前组变更如何通知 `spell` 重抽，以及施法成立时如何协调魔力支付、法杖耐久、积势和候选补位。时序应标明重复或过期请求在哪一步结束，以及延迟命中何时读取哪些属性。

建议使用游戏伤害流程和数据包 `DamageType` 表达伤害类别。法术物理伤害和法术魔法伤害的护甲行为、法系抗性与积势修正由战斗系统统一维护。 [伤害类型设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/damage-types.md) · [NeoForge Damage Types](https://docs.neoforged.net/docs/1.21.1/resources/server/damagetypes/)

减伤顺序仍待原型确认。测试覆盖空组、四法术无预览、五法术有预览、重复或过期请求、切杖取消和落空。
