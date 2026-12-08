# 法杖系统实现报告

本轮实现法杖的材料数据、属性计算、装配台、持有属性、元素符文、近战、魔弹与受损拆解。设计依据为[法杖设计](../design/systems/staff.md)与[材料与部件](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/staff/material.md)。

状态：材料与属性、装配台、耐久、施法属性、三槽元素符文、近战与魔弹攻击、受损法杖与拆解已实现，编译、DataGen 与专用服启动通过；组合参数、卢恩符文与附魔未做。

## 材料

- 新增数据映射 `arcane_renaissance:staff_material`（物品 → 材料属性），条目写在 `data/arcane_renaissance/data_maps/item/staff_material.json`。
- 字段：`tier`、`durability`、`melee`、`missile`、`spell_power`、`efficiency`、`attack_speed`、`affinities`、`activity`、`parts`（允许的部件）。
- 首批 8 个原版材料覆盖杖身、核心、杖芯、绑定结四类；标签继承与「物品优先」规则未实现。

## 属性计算

[StaffMaterials](../../src/main/java/net/aurorisla/renaissance/arcane/staff/StaffMaterials.java) 按设计执行：

1. 每个部件按 `StaffPart` 的权重对材料数值加权求和；同一属性的权重和为 1，因此结果是加权平均。
2. 耐久、近战线性；魔弹取 `x + 1`。
3. 法术强度：负段 `-m²`，正段线性。
4. 魔导效能与流派亲和：负段 `-m²`，正段软上限 `1.5·m/(1+m)`。
5. 攻击速度：评分 0–100 线性映射到 0.6–2.6。
6. 结果存为 `StaffAttributes`（法强、效能、亲和为小数）。

组合参数（稳定度、耦合度、熟练度）与暴击率未参与计算。

## 装配台

- `arcane_renaissance:staff_assembler`，四格分别接受杖身、核心、杖芯、绑定结材料，产出预览格。
- 四个槽都有效时在预览格生成法杖；取走时扣每个部件 1 件。破坏方块掉落库存。
- 界面为无纹理绘制：四个部件标签、预览槽与玩家背包。

## 法杖物品

- 成品法杖存 `staff_parts`（四个部件栈）、`staff_attributes`（冻结属性）、`max_damage` 与 `attribute_modifiers`。
- 持有（主手）时提供近战攻击力、攻击速度、法术强度、魔导效能与五个流派亲和的属性修饰；施法伤害、近战伤害与费用随之变化。
- 攻击速度为「每秒次数」，写入时减去玩家基础 4.0，使最终值为计算值（0.6–2.6）。
- 工具提示列出耐久、近战、魔弹、法强、效能、攻速、亲和与四个部件。

## 近战与魔弹

- 左键近战：伤害来自攻击力修饰，命中消耗 2 点耐久；`hurtEnemy` 返回真以计入原版统计。
- 魔弹：`StaffMissile` 弹射物，伤害取法杖的魔弹属性，不消耗魔力，消耗 1 点耐久，冷却 20 tick（设计只写「短暂冷却」，数值为本地实现约定）。
- 触发方式为按住 ALT 左键，或左键瞄准近战距离之外的目标（**本地实现约定**：设计写「ALT 键手动切换，或根据距离动态切换」）。
- 有流派符文时魔弹按该流派的魔法伤害结算，乘 `1 + 流派亲和`，并走目标流派抗性；无流派时用 `minecraft:magic`。
- 施法、近战、魔弹统一走 `StaffItem.damageStaff`，因此都能触发下面的受损转换。

## 费用

`SpellCasting` 现在先按魔导效能换算费用：`E ≥ 0` 时 `B/(1+E)`，`E < 0` 时 `B(1-E)`，再进入支付预查。取整规则仍待设计确认。

## 符文与强化

- 新增数据包注册表 `arcane_renaissance:rune`，字段为可选 `school` 与 `spell_power`、`efficiency`、`durability`、`attack_speed`、`affinities`（百分比点数）。
- 生成五个元素符文：炽焰、寒冰、风暴、磐石、神圣，各带对应流派、法强 +5%、效能 +5%、亲和 +10%。
- `rune` 物品用 `rune_id` 组件引用注册表条目，创造栏提供五种。
- 装配台改为双模式：放成品法杖进入强化模式，出现三个符文槽；无杖时仍是四部件装配。
- 强化时以部件重算基础属性，再叠加符文：法强/效能/攻速加算、耐久乘算、亲和加算，重新写入 `staff_attributes`、`max_damage` 与属性修饰，并记录 `staff_runes` 与 `staff_school`。
- 符文不可卸下：已有符文的法杖不再接受强化。两个流派符文指向不同流派时拒绝合成。
- 取走强化后的法杖会消耗原法杖与每个已放符文各一件。

## 受损法杖与拆解

- 耐久耗尽时法杖不再消失：`StaffItem.brokenStaff` 复制全部组件生成 `damaged_staff`，并移除 `max_damage`、`damage`、`attribute_modifiers` 与 `repair_cost`，因此无法在铁砧修复，也不再提供属性修饰。
- 受损法杖保留部件、符文与流派组件，只能查看。
- 装配台把受损法杖放进法杖槽即进入拆解模式，预览格产出 `staff_remnant`（法杖残件，纪念品）。
- 取走时回收杖身材料 1 件（进入背包，满则掉落）、按部件平均材料品阶给经验（Tier 1 5–6 / 2 10–12 / 3 17–20 / 4 30–35 / 5 50–80 / 6 120–150），并消耗受损法杖。
- **本地实现约定**：设计说「是否可以拆解出材料主要由标签约定，标签按照部件划分」，实现未引入部件标签，固定回收杖身 1 件；符文以 ID 记录而非物品，无法返还。

## 文件

- `staff/{StaffPart,StaffMaterial,StaffAttributes,StaffMaterials,RuneDefinition,RuneDefinitions}`
- `item/{StaffItem,DamagedStaffItem,StaffMissile,RuneItem}`
- `block/utility/assembler/{StaffAssemblerBlock,StaffAssemblerBlockEntity,StaffAssemblerMenu}`、`client/{StaffAssemblerScreen,CastInput}`
- `network/StaffMissilePayload`
- 注册：`ARDataMaps`、`ARDataComponents`、`ARAttributes`、`ARSpellRegistries`、`ARBlocks`、`ARItems`、`AREntities`、`AREntityRenderers`、`ARBlockEntities`、`ARMenus`、`ARMenuScreens`、`ARCreativeTabs`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过。
- `gradlew runServer`：`Done (3.755s)!`，日志 `Staff material map bound: true`、`Loaded 5 rune(s)`、`Loaded 1312 recipes`，无实体或物品注册报错。
- 未验证：装配台界面与交换逻辑、材料数据映射的实际数值表现、工具提示排版、近战与魔弹的实际手感、ATTACK_SPEED 负向修饰在属性面板的显示、受损转换与拆解结算、存档恢复。

## 未做

- 卢恩符文（设计里数值未定）与附魔。
- 法杖效果、组合参数（稳定度、耦合度、熟练度）。
- 标签形式的材料属性、材料 tooltip 的 Shift/Ctrl 展开。
- 符文槽数量配置化（当前固定 3 个）。
- 拆解按部件标签决定回收物（当前固定回收杖身 1 件）。
