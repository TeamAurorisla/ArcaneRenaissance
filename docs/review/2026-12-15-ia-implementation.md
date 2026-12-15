# 奥法新生 · IA 更新实现清单

2026-12-15 · `2769289..f3f1c6e` · [审查结论、优先级与验证](2026-12-15-ia-review.md)

这份清单记录当前代码怎样运行。下文省略的模组命名空间统一为 `arcane_renaissance:`。样本值用于说明当前实现，正式机制以对应设计页为准。

## 1. 从火球术看一条法术如何流转

| 问题 | 火球术的实例 | 去哪里找 |
| --- | --- | --- |
| 它是什么 | `arcane_renaissance:fireball` 是法术 ID，文件声明流派、费用、行为、释放方式和精进材料。 | [生成的 fireball.json](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/spell/fireball.json) · [SpellDefinition 14–32](../../src/main/java/net/aurorisla/renaissance/arcane/spell/SpellDefinition.java#L14-L32) |
| 它能做什么 | 同名 `behavior` 指向 Java 注册的 `FireballBehavior`，负责生成投射物、伤害与点燃。定义 ID 和行为 ID 可以不同，多个定义可共用行为。 | [ARSpellBehaviors 10–19](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellBehaviors.java#L10-L19) · [FireballBehavior 27–76](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/FireballBehavior.java#L27-L76) |
| 卷轴上存什么 | 物品是 `spell_scroll`，组件 `spell_id` 的值是 `arcane_renaissance:fireball`。符卡和演示卷轴也采用这个组件。 | [ARDataComponents 24–27](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARDataComponents.java#L24-L27) · [SpellItemStacks 23–31](../../src/main/java/net/aurorisla/renaissance/arcane/item/SpellItemStacks.java#L23-L31) |
| 玩家会不会、会到哪一级 | 服务端玩家附件 `spellbook.unlocks` 按法术 ID 记录等级。成功使用卷轴写入 `novice`，使用重复卷轴保留物品。 | [SpellScrollItem 49–70](../../src/main/java/net/aurorisla/renaissance/arcane/item/SpellScrollItem.java#L49-L70) · [SpellbookManager 36–58](../../src/main/java/net/aurorisla/renaissance/arcane/spellbook/SpellbookManager.java#L36-L58) |
| 玩家现在能选什么 | 法术书保存当前组。施法会话从该组取出候选和一张预览，另发 `cast_state`。 | [SpellbookManager 99–106](../../src/main/java/net/aurorisla/renaissance/arcane/spellbook/SpellbookManager.java#L99-L106) · [CastSession 78–129](../../src/main/java/net/aurorisla/renaissance/arcane/spell/cast/CastSession.java#L78-L129) |
| 何时产生效果 | 当前法杖右键直接支付并调用行为，创建 `spell_projectile`。命中生物后按 ID 找法术，结算伤害并调用 `onHit`。 | [SpellCasting 84–131](../../src/main/java/net/aurorisla/renaissance/arcane/spell/cast/SpellCasting.java#L84-L131) · [SpellProjectile 90–114](../../src/main/java/net/aurorisla/renaissance/arcane/spell/entity/SpellProjectile.java#L90-L114) |

**法杖从玩家当前组取法术。** 使用学习卷轴会更新法术书，不会把法术写进法杖。编纂仪的 `result` 只构造卷轴，解锁发生在玩家随后使用卷轴时。目前两条编纂配方互相冲突，验证后半段可用创造栏中自带 ID 的卷轴。

## 2. 注册、文件位置和数据边界

[@Mod 入口](../../src/main/java/net/aurorisla/renaissance/arcane/ArcaneRenaissance.java) 挂接 DeferredRegister 和服务器配置。[ArcaneEvents](../../src/main/java/net/aurorisla/renaissance/arcane/event/ArcaneEvents.java) 接受注册表、Data Map、玩家属性、网络、命令及 DataGen 事件。[ArcaneClientEvents](../../src/main/java/net/aurorisla/renaissance/arcane/event/ArcaneClientEvents.java) 单独挂接屏幕、按键、渲染与 HUD。[构建依赖](../../build.gradle)与[模组声明](../../src/main/templates/META-INF/neoforge.mods.toml)中 Saturn 1.5.1 为必需依赖，JEI 19.76.1.484 是开发环境的可选联动。

| 数据 | 注册与读取 | 当前内容 |
| --- | --- | --- |
| 法术 `spell` | [ARSpellRegistries 20–47](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellRegistries.java#L20-L47) 通过 `DataPackRegistryEvent.NewRegistry` 声明数据包注册表，磁盘和客户端同步共用 `SpellDefinition.CODEC`。[SpellDefinitions 25–35](../../src/main/java/net/aurorisla/renaissance/arcane/spell/SpellDefinitions.java#L25-L35) 通过当前世界注册表按 ID 查询。 | [火球术](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/spell/fireball.json)、[寒霜碎片](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/spell/frost_shard.json) |
| 符文 `rune` | 同一事件注册，使用 `RuneDefinition.CODEC`。物品以 `rune_id` 引用。 | [五个元素符文](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/rune/) |
| 行为 `spell_behavior`、流派 `spell_school` | `NewRegistryEvent` 建 Java 注册表，`RegisterEvent` 填入实现。新增释放逻辑或流派要有代码支持。 | [两种行为](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/)和 [ARSpellSchools 13–30](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellSchools.java#L13-L30) 的 `blaze / frost / storm / geo / divine` |
| 目标、条件、动作 | 目标选择使用 Saturn `TargetSelector`，精进用 `EntityCondition`。[ARSpellEffects](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellEffects.java) 向 Saturn 双实体动作表注册 `burn`。 | 火球用 `saturn:ray` 和 `saturn:experience_level`。行为直接构造 [BurnAction](../../src/main/java/net/aurorisla/renaissance/arcane/spell/effect/BurnAction.java)，当前法术 JSON 没有通用动作列表。 |
| 玩家属性与伤害 | [ARAttributes 21–46](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttributes.java#L21-L46)、[ARAttributes 92–102](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttributes.java#L92-L102) 给玩家挂接法强、魔力修正、魔导效能、通用法抗、五种亲和与五种流派抗性。 | [十种伤害](../../src/generated/resources/data/arcane_renaissance/damage_type/)按五流派 × 魔法/物理生成。[魔法伤害标签](../../src/generated/resources/data/minecraft/tags/damage_type/bypasses_armor.json)使魔法类绕过护甲。当前两个行为均使用魔法类。 |
| 法杖材质 | [ARDataMaps 30–32](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARDataMaps.java#L30-L32) 在物品注册表上注册 `staff_material`，用物品 Holder 取值。 | [8 项手写材料映射](../../src/main/resources/data/arcane_renaissance/data_maps/item/staff_material.json)，当前未声明网络同步。 |
| 配方 | [ARRecipeTypes](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARRecipeTypes.java)、[ARRecipeSerializers](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARRecipeSerializers.java) 各注册 3 个新条目。各配方用 `MapCodec` 解 JSON，网络用 `ByteBufCodecs.fromCodecWithRegistries`。 | [手写配方](../../src/main/resources/data/arcane_renaissance/recipe/)新增铭刻 2、编纂 2、凝练 0。装配和精进各自走专用逻辑。 |

**内置文件路径**由注册表决定。内置定义由 [ArcaneSpellProvider](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneSpellProvider.java) 写入 `src/generated/resources/data/arcane_renaissance/arcane_renaissance/spell/`。前一个命名空间属于条目，后一个属于注册表。数据包新建 `example:spark` 应放在 `data/example/arcane_renaissance/spell/spark.json`。法术和符文在世界加载时绑定，检查变更时重新打开世界或重启服务端。普通配方使用 `data/<命名空间>/recipe/`。修改内置生成内容应改 Provider。

## 3. 法术格式与行为

### 火球术的现有定义

以下将[原文件](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/spell/fireball.json)压缩排版，字段和值保持一致。

```json
{
  "school": "arcane_renaissance:blaze",
  "category": "attack",
  "rarity": "common",
  "mana_cost": 6.0,
  "strength_scale": 0.5,
  "behavior": "arcane_renaissance:fireball",
  "release": {
    "type": "homing",
    "target_selector": {
      "type": "saturn:ray",
      "length": {"type": "saturn:constant", "value": 12.0},
      "radius": {"type": "saturn:constant", "value": 0.0},
      "limit": 1
    }
  },
  "mastery": {
    "adept": {
      "materials": [{"ingredient": {"item": "minecraft:paper"}, "count": 2}],
      "condition": {
        "mode": "required",
        "predicate": {"type": "saturn:experience_level", "compare_to": 5.0, "comparison": ">="}
      }
    }
  }
}
```

| 字段 | Codec 规则与实际用途 |
| --- | --- |
| `school / behavior` | 必填资源 ID。流派用于属性、伤害与显示，行为决定执行的 Java 逻辑。跨注册表的错误目前主要在启动时告警。 |
| `category / rarity / visibility` | 类别为 `attack / defense / buff / summon`。稀有度为 `common / rare / epic`。可见性为 `visible / obscured / hidden`，默认 `visible`。当前图鉴只列已解锁，尚未完整使用可见性。 |
| `release` | [SpellRelease 13–37](../../src/main/java/net/aurorisla/renaissance/arcane/spell/SpellRelease.java#L13-L37) 定义 `projectile / homing / summon / targeted / self / area`。只有 `homing` 和 `targeted` 要求且允许 `target_selector`。现有行为仅覆盖投射与跟踪。 |
| `mana_cost / strength_scale` | 费用必填且非负，强度倍率默认 0。[SpellDefinition 51–86](../../src/main/java/net/aurorisla/renaissance/arcane/spell/SpellDefinition.java#L51-L86) 按阶段向前查找最近覆盖。实际伤害计算仍读顶层强度倍率。 |
| `mastery` | 默认空。初识 `novice` 使用顶层字段，其后只能连续写 `adept → expert → resonant → harmonious`，即熟练、掌握、共鸣、谐律。每阶段必填 `materials`（0–64 项），可覆盖费用、释放和强度倍率。 |
| `condition` | [StageCondition 15–33](../../src/main/java/net/aurorisla/renaissance/arcane/spell/StageCondition.java#L15-L33) 支持 `required` 硬门槛和 `optional` 可选条件。只有可选条件可以配 `materials_if_met`，满足时整张替换材料表。条件不是额外经验消耗。 |

| 样本 | 数据包提供 | Java 行为提供 |
| --- | --- | --- |
| 火球术 `fireball` | 普通、炽焰、费用 6、倍率 0.5。12 格射线，最多 1 个目标。熟练需等级 ≥5、纸 ×2，当前最高熟练。 | 基础伤害五档 16/20/24/32/40，点燃概率 20/40/60/80/100%，燃烧 120 tick。目标为空时直射。命中主目标后，对其包围盒向外扩 1 格内符合条件的生物分别判定点燃。后三档目前没有内置升级材料阶段。 |
| 寒霜碎片 `frost_shard` | 普通、寒冰、费用 4、倍率 0.3、直射，无精进阶段。 | [FrostShardBehavior 17–35](../../src/main/java/net/aurorisla/renaissance/arcane/spell/behavior/FrostShardBehavior.java#L17-L35) 固定基础伤害 2.5、速度 1.2，未附带减速或冻结。 |

[SpellProjectile 61–86](../../src/main/java/net/aurorisla/renaissance/arcane/spell/entity/SpellProjectile.java#L61-L86) 创建时保存法术 ID、已计算的发射伤害、精进阶段和伤害类别。跟踪目标用 UUID，失去目标后保留当前飞行方向。命中时重新查定义和受击抗性。[SpellDamage 31–84](../../src/main/java/net/aurorisla/renaissance/arcane/spell/combat/SpellDamage.java#L31-L84) 的亲和、通用增伤和法强先除以 100，受击抗性直接用小数。当前通用和流派抗性只对玩家读取。具体数值问题见[审查报告](2026-12-15-ia-review.md)。

## 4. 玩家数据和三种施法来源

### 存在哪里

[ARAttachments 20–39](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttachments.java#L20-L39) 注册四个玩家附件。下表前三项为新增。

| 状态 | 持久字段与生命周期 | 同步和用途 |
| --- | --- | --- |
| `spellbook` | [SpellbookData 18–53](../../src/main/java/net/aurorisla/renaissance/arcane/spellbook/SpellbookData.java#L18-L53) 保存 `unlocks`、`groups`、`current_group`、`conditions_met`、`initial_granted`。死亡时手动复制，`lastSent` 只在内存。 | [SpellbookStatePayload 23–51](../../src/main/java/net/aurorisla/renaissance/arcane/network/SpellbookStatePayload.java#L23-L51) 给本人发送解锁、编组、当前组和已满足条件。初始发放标记只由服务端使用。 |
| `momentum` | [MomentumData](../../src/main/java/net/aurorisla/renaissance/arcane/momentum/MomentumData.java) 保存 `value / idle_ticks / decay_ticks`。范围 0–20。 | 放入 `cast_state`。普通施法后 +1，史诗要求大于 4，使用后归零。现用 12 为中性点，闲置 100 tick 后每 40 tick 减 1，属于原型规则。 |
| `spell_stats` | [SpellStatsData](../../src/main/java/net/aurorisla/renaissance/arcane/spellstats/SpellStatsData.java) 按 ID 存 `casts`、`mastery` 两张次数表。退出重进可随附件保存，当前死亡不复制。 | 法杖、符卡、演示卷轴的成功路径计施法，精进成功计升级。用 `/arcane stats [玩家]` 查询，未接原版统计页。 |
| `mana` | 原有双轨储量、超载剩余 tick、重生回填标志。 | 仍发 `mana_state`，新增 Saturn 资源条投影。 |
| 临时施法会话 | [SpellCasting 28–60](../../src/main/java/net/aurorisla/renaissance/arcane/spell/cast/SpellCasting.java#L28-L60) 的静态 `Map<UUID, CastSession>`，含会话号、法术池、候选、预览、选中位、冷却和上次发送值。退出、重生、换维度时重建。 | [SpellEvents 37–88](../../src/main/java/net/aurorisla/renaissance/arcane/event/spell/SpellEvents.java#L37-L88) 在服务端玩家刻更新，`cast_state` 发送会话号、候选、预览、选中位、积势。当前没有吟唱时间或实际费用。 |

初始发放由服务器配置 `[spells] initial_spells` 控制，默认空。首次登录就将 `initial_granted` 置真，后来改名单不会自动补给老玩家。按 **B** 打开随身法术书。每组 8 槽，最多 64 组。[SpellGroup 16–56](../../src/main/java/net/aurorisla/renaissance/arcane/spellbook/SpellGroup.java#L16-L56) 用槽号到法术 ID 的稀疏映射保存空位，持久化键为数字字符串。新建组按 ID 排序取前八，候选读取当前组的槽位顺序。下列为隔离测试中火球升至熟练后的合法附件内容，默认值省略。

```json
{
  "unlocks": {"arcane_renaissance:fireball": "adept"},
  "groups": [{"0": "arcane_renaissance:fireball"}],
  "conditions_met": {"arcane_renaissance:fireball": ["adept"]}
}
```

### 物品和玩家操作

| 物品 | 法术及等级来自哪里 | 当前使用结果 |
| --- | --- | --- |
| [法术卷轴](../../src/main/java/net/aurorisla/renaissance/arcane/item/SpellScrollItem.java) `spell_scroll` | `spell_id` | 解析定义，未学会时解锁为初识，正常生存消耗 1 张。空 ID、定义缺失、重复学习不消耗。 |
| [法杖](../../src/main/java/net/aurorisla/renaissance/arcane/item/StaffItem.java) `staff` | 当前组选中的候选，读取玩家精进 | 主手持杖显示 HUD，滚轮切换，右键立即尝试释放。成功路径扣魔、变更积势、记统计、轮转候选、设置 10 tick 会话冷却，回到物品扣 1 耐久。法杖本身没有绑定单个 `spell_id`。 |
| [符卡](../../src/main/java/net/aurorisla/renaissance/arcane/item/SpellCardItem.java) `spell_card` | `spell_id`，固定初识 | `castItem` 直接释放，不消耗物品或魔力，不用候选，也不检查史诗积势。所有变体共享 1200 tick 物品冷却。当前还会吃玩家属性。 |
| [演示卷轴](../../src/main/java/net/aurorisla/renaissance/arcane/item/DemonstrationScrollItem.java) `demonstration_scroll` | `spell_id`，已学会取玩家等级，未学会回退初识 | 共用 `castItem`，无魔耗、无冷却、保留物品，读取玩家属性。仓库仅提供创造栏获取，使用方法本身不要求创造模式。 |

[ARCreativeTabs 29–38](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARCreativeTabs.java#L29-L38) 枚举已加载法术生成三类物品变体。两条定义各有一套。工具页还按每个法术 × 三种材质生成模具。符文变体另按五个固定 ID 列出。

## 5. 新工坊和配方格式

### 仓库实际带了什么

| 设备 | 默认规则或配方 | 结果与实际可用性 |
| --- | --- | --- |
| 铭刻仪 `inscriber` | [火球术](../../src/main/resources/data/arcane_renaissance/recipe/inscriber/spell_card_fireball.json)、[寒霜碎片](../../src/main/resources/data/arcane_renaissance/recipe/inscriber/spell_card_frost_shard.json)。对应图纹模具、奥秘石板 ×1、纸 ×4、200 tick。 | `spell_card` ×1，`spell_id` 分别为 `fireball`、`frost_shard`。图纹能区分两条。无符文与其他特殊材料配方。 |
| 编纂仪 `codifier` | [火球术](../../src/main/resources/data/arcane_renaissance/recipe/codifier/scroll_fireball.json)、[寒霜碎片](../../src/main/resources/data/arcane_renaissance/recipe/codifier/scroll_frost_shard.json)。两条均为平凡之盐 ×1、纸 ×4、墨晶书页 ×1、160 tick。 | 各自声明 `spell_scroll` ×1，携带对应 `spell_id`。**同时命中两条，默认实际产出为零。** |
| 凝练仪 `concentrator` | 只有自动模式和配方类型，打包配方数为 0。 | 产物完全由 `result` 提供，仓库未指定高级或终极材料。 |
| 装配台 `staff_assembler` | 无独立 RecipeType，检查四部件、成品加符文或受损法杖。 | `staff`、附带符文的新法杖或 `staff_remnant`。拆解另返杖身与经验。 |
| 档案台 `archive` | 无独立 RecipeType。读取目标法术下一阶段的 `mastery`。 | 改玩家等级和统计，不产出物品。火球可从初识升至熟练，寒霜无下一阶。 |

打包 JAR 中原有 11 条原版有序合成和 8 条旧设备加工配方。本批新增以上 4 条加工配方。五台新设备、框架、墨晶书页、源质盐、模具和石板没有随包的生存合成配方。创造栏能拿到测试件，完整生存获取链仍缺内容。

### 通用编码

`Ingredient` 匹配物品、标签或候选集合。[CountedIngredient 11–15](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/CountedIngredient.java#L11-L15) 在其外层增加 `count`，范围 1–99，默认 1。三套新配方用 `ItemStack.STRICT_CODEC` 读取 `result`，允许 `id`、`count` 和 `components`。产物的 `spell_id` 由结果显式给出，机器没有从配方文件名、图纹或盐反推法术。`time` 均为正整数，单位为游戏刻。

### 铭刻仪

[火球符卡原文件](../../src/main/resources/data/arcane_renaissance/recipe/inscriber/spell_card_fireball.json)按以下字段写入。

```json
{
  "type": "arcane_renaissance:inscriber",
  "pattern": "arcane_renaissance:fireball",
  "engraved": {"item": "arcane_renaissance:arcane_slate"},
  "consumables": [{"ingredient": {"item": "minecraft:paper"}, "count": 4}],
  "time": 200,
  "result": {
    "id": "arcane_renaissance:spell_card",
    "components": {"arcane_renaissance:spell_id": "arcane_renaissance:fireball"}
  }
}
```

- [InscriberRecipe 30–73](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/inscriber/InscriberRecipe.java#L30-L73) 要求图纹 ID 与铭刻物相符。`consumables` 可省略，允许 0–3 项，按槽分摊，允许余料。唯一匹配才运行，冲突标志传给菜单。`time` 默认 200。
- [InscriberMoldItem 28–61](../../src/main/java/net/aurorisla/renaissance/arcane/item/InscriberMoldItem.java#L28-L61) 在 `inscriber_mold` 上存 `inscriber_pattern / inscriber_material / inscriber_uses`。木 `wood` 3 次、泥 `clay` 32 次、金属 `metal` 128 次。成功后消耗一次，归零销毁。
- [InscriberBlockEntity 62–112](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/inscriber/InscriberBlockEntity.java#L62-L112) 有 7 个物品槽，另存 4000 mB 岩浆量。每 60 个运行 tick 扣 5 mB。完成时扣载体一件及命中的材料，写入产物槽并磨损模具。存档含 `Items / LavaMb / Progress / FuelTicks / Recipe`。

### 编纂仪

[火球卷轴原文件](../../src/main/resources/data/arcane_renaissance/recipe/codifier/scroll_fireball.json)使用以下字段。当前 JAR 还包含与它冲突的寒霜碎片配方。

```json
{
  "type": "arcane_renaissance:codifier",
  "core": {"item": "arcane_renaissance:mana_salt_common"},
  "reagents": [{"ingredient": {"item": "minecraft:paper"}, "count": 4}],
  "pages": 1,
  "time": 160,
  "result": {
    "id": "arcane_renaissance:spell_scroll",
    "components": {"arcane_renaissance:spell_id": "arcane_renaissance:fireball"}
  }
}
```

- [CodifierRecipe 28–71](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/codifier/CodifierRecipe.java#L28-L71) 中 `core` 是单份 Ingredient，实际投料还受 [codifier_core 标签](../../src/main/resources/data/arcane_renaissance/tags/item/codifier_core.json)限制。默认是平凡、非凡、哲人三种盐。`reagents` 可省略，允许 0–6 项。`pages` 为 1–64，默认 1，书页种类固定为 `ink_crystal_page`。`time` 默认 160。
- [CodifierCoreBlock 69–103](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/codifier/CodifierCoreBlock.java#L69-L103) 提供无 GUI 操作。开罩持物投料，盐一次一件，书页和试剂按堆叠放入。空手开关，潜行空手弹出。核心与 `codifier_frame` 组成 7×2×3 范围，按固定偏移检查 21 个框架。
- [CodifierBlockEntity 47–124](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/codifier/CodifierBlockEntity.java#L47-L124) 关罩后逐刻检查结构和唯一配方，成功时扣料、在核心上方生成产物并开罩。库存与 `Progress` 入档，开罩和运行分别存为 `open / lit` 方块状态。失败分支的 20 tick 限制针对上次失败，没有为每次启动记录 1 秒错误倒计时。

### 凝练仪

[ConcentratorRecipe 24–43](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/concentrator/ConcentratorRecipe.java#L24-L43) 的格式如下。表中给出完整字段，**没有内置示例配方**。

| 字段 | 类型与含义 |
| --- | --- |
| `type` | `arcane_renaissance:concentrator` |
| `core / guide / stabilizer / activator` | 各一个必填 Ingredient。菜单位置分别是中心、上、左、右，依次为主体、引导介质、稳定剂、激发剂。四项有序匹配，每槽消耗 1 件。 |
| `result` | 必填物品栈。匹配多条时当前取首条。 |
| `time` | 自动合成耗时，默认 200 tick。 |
| `experience` | 可选非负数，默认 0。当前读入后没有结算经验。 |

[ConcentratorBlockEntity 33–91](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/concentrator/ConcentratorBlockEntity.java#L33-L91) 共 6 个物品槽，四输入、一产物、一燃料。岩浆上限 4000 mB，每 40 个运行 tick 扣 5 mB。存档有 `Items / LavaMb / Progress / FuelTicks`。手动挡、熟练度和累计奖励未接入。

## 6. 法杖、符文和装配台

### 部件如何变成属性

[材料映射](../../src/main/resources/data/arcane_renaissance/data_maps/item/staff_material.json)的 `values` 按物品 ID 存放 [StaffMaterial 13–29](../../src/main/java/net/aurorisla/renaissance/arcane/staff/StaffMaterial.java#L13-L29)。`parts` 决定部件资格，另有 `tier / durability / melee / missile / spell_power / efficiency / attack_speed / affinities / activity`。当前活跃度有字段，尚未用于组合参数。

| 固定顺序 | 部件 | 当前可放材料 |
| --- | --- | --- |
| 0 `shaft` | 杖身 | 橡木木板、木棍、金锭、烈焰棒 |
| 1 `core` | 核心 | 金锭、紫水晶碎片 |
| 2 `heart` | 杖芯 | 烈焰棒、羽毛 |
| 3 `binding` | 绑定结 | 木棍、金锭、皮革、线 |

[StaffPart 14–18](../../src/main/java/net/aurorisla/renaissance/arcane/staff/StaffPart.java#L14-L18) 定义各部件权重。[StaffMaterials 38–94](../../src/main/java/net/aurorisla/renaissance/arcane/staff/StaffMaterials.java#L38-L94) 分属性加权，耐久取整且至少 1，近战直接用评分，魔弹加 1。攻击速度评分 0–100 映射为 0.6–2.6。法强、效能、亲和先将评分除以 100 得到 `m`，负值用 `−m²`，正法强用 `m`，正效能和亲和用 `1.5m/(1+m)`。

**实测组合**为橡木木板、金锭、烈焰棒、皮革。依次装配后，算出耐久 63、近战修饰 1.4、魔弹 7.8、法强 +16.5%、效能约 +9.81%、攻速 1.69。这是成品组件值，近战修饰还要与玩家属性合并。

[StaffItem 63–96](../../src/main/java/net/aurorisla/renaissance/arcane/item/StaffItem.java#L63-L96) 将每份材料复制为数量 1 的物品栈，写入 `staff_parts`，冻结数值写入 `staff_attributes`。原版 `max_damage / damage / attribute_modifiers` 负责耐久和主手属性。放到创造栏里的空白 `staff` 没有这组部件和耐久，测试磨损请用装配成品。

### 三种操作分别给什么

| 操作 | 代码目前怎样做 |
| --- | --- |
| 组装 | [StaffAssemblerMenu 117–131](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/assembler/StaffAssemblerMenu.java#L117-L131) 在法杖槽为空时按四个部件槽校验，调用 `StaffItem.assemble` 构造成品。当前预览占用真实输出槽，取货时每个部件扣一件，有已复现的撤料取货问题。 |
| 强化 | [StaffItem 107–148](../../src/main/java/net/aurorisla/renaissance/arcane/item/StaffItem.java#L107-L148) 从法杖部件重算基础属性，再按符文叠加。`rune` 物品带 `rune_id`，成品写 `staff_runes` 和可选 `staff_school`。一次可放 1–3 枚，不同流派冲突，已有符文列表的成品拒绝再次强化。 |
| 受损与拆解 | [StaffItem 188–211](../../src/main/java/net/aurorisla/renaissance/arcane/item/StaffItem.java#L188-L211) 耐久归零后转成 `damaged_staff`，保留部件、属性快照和符文，移除实际属性修饰、耐久及修理成本。[DamagedStaffItem 34–65](../../src/main/java/net/aurorisla/renaissance/arcane/item/DamagedStaffItem.java#L34-L65) 固定返还一件杖身，经验按当前材料平均品阶取范围随机。另得 `staff_remnant`，已镶符文不返还。 |

五个符文 ID 为 `blaze_rune / frost_rune / storm_rune / geo_rune / divine_rune`。以[炽焰符文](../../src/generated/resources/data/arcane_renaissance/arcane_renaissance/rune/blaze_rune.json)为例，法强、效能各加 5 个百分点，对应亲和加 10 个百分点。[RuneDefinition](../../src/main/java/net/aurorisla/renaissance/arcane/staff/RuneDefinition.java) 还可写耐久、攻速修正。未实现卢恩符文、附魔与完整组合效果。

法术和魔弹消耗 1 耐久，近战在命中后消耗 2。[CastInput 40–73](../../src/main/java/net/aurorisla/renaissance/arcane/client/CastInput.java#L40-L73) 处理 ALT 加左键和自动距离判定。[StaffMissile 58–90](../../src/main/java/net/aurorisla/renaissance/arcane/item/StaffMissile.java#L58-L90) 用 `staff_missile` 实体，消耗耐久、不耗魔力，当前固定冷却 20 tick。带流派时使用对应伤害类型与亲和，**无流派时命中会抛错**，详见审查报告。

## 7. 档案台、魔力、网络和 JEI

- **档案台**由 [ArchiveBlock](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/archive/ArchiveBlock.java) 打开不含物品槽的 [ArchiveMenu](../../src/main/java/net/aurorisla/renaissance/arcane/block/utility/archive/ArchiveMenu.java)。[ArchiveScreen](../../src/main/java/net/aurorisla/renaissance/arcane/client/ArchiveScreen.java) 从法术书快照列出已学法术。[SpellbookManager 152–195](../../src/main/java/net/aurorisla/renaissance/arcane/spellbook/SpellbookManager.java#L152-L195) 查下一阶、判断条件、选择材料表，从主背包与副手扣料后升一级并记统计。当前条件只在申请时计算。没有独立方块库存，也不扣玩家经验等级。
- **魔力**的稳态与涌态仍由 `ManaManager` 维护。[ManaEvents 36–53](../../src/main/java/net/aurorisla/renaissance/arcane/event/mana/ManaEvents.java#L36-L53) 新增实际受到正伤害且仍存活时申请 1 点涌态。法杖先读阶段费用 `B` 和魔导效能 `E`，非负时 `B/(1+E)`，负时 `B(1−E)`。当前稳态优先，允许缺口不超过 4 时触发一次超载。[ManaResourceBridge](../../src/main/java/net/aurorisla/renaissance/arcane/mana/ManaResourceBridge.java) 把快照写入 Saturn 的 [stable_mana、dynamic_mana、mana_overload](../../src/generated/resources/data/arcane_renaissance/saturn/resource/) 做显示。旧 `ManaHud` 已移除，选法层保留。
- **命令**集中在 [ArcaneCommands 34–67](../../src/main/java/net/aurorisla/renaissance/arcane/command/ArcaneCommands.java#L34-L67)，新增 `/arcane mana momentum`、`/arcane mana momentum set <0..20>` 和 `/arcane stats [玩家]`。设置积势需权限等级 2，统计可查询他人。`/ar` 为别名。
- **JEI 配方**通过 [ArcaneJeiPlugin 61–104](../../src/main/java/net/aurorisla/renaissance/arcane/compat/jei/ArcaneJeiPlugin.java#L61-L104) 统一投影为 `ArcaneRecipeView`，分类和催化剂有铭刻、编纂、窑炉、研钵、蕴仪、凝练六类，实际添加配方的只有前五类。蒸馏器未纳入。远程客户端注册和模具显示仍有缺口。

### 网络方向

[ARPayloads 12–22](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARPayloads.java#L12-L22) 的协议版本为 `7`。表中同时列出沿用的魔力和蒸馏器载荷，便于区分。

| 方向 | 载荷 | 内容 |
| --- | --- | --- |
| 服务端 → 本人 | `spellbook_state` | 解锁等级、保存组、当前组和一次性条件记录 |
| 服务端 → 本人 | `cast_state` | 会话 ID、候选、预览、选中槽、积势 |
| 服务端 → 客户端 | `mana_state / alembic_view` | 原有魔力快照、蒸馏器视图 |
| 客户端 → 服务端 | `cast_select` | 会话 ID 和滚轮增量。实际施法由法杖的物品使用入口触发。 |
| 客户端 → 服务端 | `spellbook_edit` | `SAVE / SELECT / CREATE`、组号及稀疏槽位 |
| 客户端 → 服务端 | `mastery_upgrade` | 只有法术 ID，没有菜单号与确认等级 |
| 客户端 → 服务端 | `staff_missile` | 空请求，服务端读取当前主手和冷却 |

## 8. 以后加一个法术要改哪些地方

1. **复用现有行为**时，在数据包的 `arcane_renaissance/spell/` 注册表目录增加定义，并补语言资源。仓库内置定义走 [ArcaneSpellProvider](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneSpellProvider.java) 和 [ArcaneLanguageProvider](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneLanguageProvider.java)。
2. **改变伤害逻辑、命中效果或新增释放类型的执行方式**时，实现 [SpellBehavior](../../src/main/java/net/aurorisla/renaissance/arcane/spell/SpellBehavior.java)，在 [ARSpellBehaviors](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellBehaviors.java) 挂入行为 ID，再由定义引用。当前写一个新的 `behavior` 字符串不会自动产生新效果。
3. **决定获取方式**时，分别配置初始名单、编纂配方、铭刻配方等。卷轴和符卡结果栈写正确的 `spell_id`。新法术不自动获得生存配方，模具图纹也须与对应铭刻配方一致。
4. **验收**至少核对定义可解析、正确图纹或材料只命中一条、结果组件经存档和网络往返不变、解锁与升阶后候选及费用一致。需要联机时再检查远程客户端展示和两名玩家的状态隔离。
