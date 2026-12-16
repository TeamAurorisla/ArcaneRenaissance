# 法术、流派与流派属性

本页是奥法新生的法术数据契约，供 R1 定义加载、卷轴引用和 R2 施法接入使用。基线为 Minecraft 1.21.1、NeoForge 21.1.268 和 Saturn 1.21.1 分支的 1.5 API。Saturn 是这一版施法实现的库依赖。 [Saturn 1.21.1 工程配置](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/gradle.properties#L5-L19) · [施法与战斗](spellcasting.md)

| 定义 | 数据来源 | 使用方 |
| --- | --- | --- |
| `SpellDefinition` | 奥法数据包注册表，条目 ID 即法术 ID | 卷轴、法术书、施法会话、法术图鉴 |
| `SpellSchool` | 奥法内置 Java 注册表，条目 ID 即流派 ID | 法术归属、流派亲和、伤害结算、界面 |
| `SpellEffectType` | 流派机制的设计名称。动作、目标选择等分别登记到 Saturn 对应的类型表 | 法术行为、命中处理和后续战斗事件 |

## 法术定义 `SpellDefinition`

注册表 ID 为 `arcane_renaissance:spell`。`arcane_renaissance:fireball` 的内置文件路径为 `data/arcane_renaissance/arcane_renaissance/spell/fireball.json`。注册表在世界加载时读取，以同一个定义 `Codec` 同步给客户端。客户端用定义展示名称、图标、流派和稀有度，服务端用自己的定义和玩家状态做校验与结算。卷轴和玩家存档引用法术 ID，精进等级由法术书保存。定义被移除时保留已有 ID，界面显示不可用，恢复定义后可再次解析。 [NeoForge 数据包注册表](https://docs.neoforged.net/docs/1.21.1/concepts/registries/#datapack-registries) · [法术物品](../content/spell-items.md)

| JSON 字段 | 类型与约束 |
| --- | --- |
| `school` | 必填。`SpellSchool` 注册 ID。 |
| `category` | 必填。`attack` 攻击、`defense` 防御、`buff` 增益、`summon` 召唤。用于内容分类。 |
| `rarity` | 必填。`common` 普通、`rare` 稀有、`epic` 史诗。 |
| `visibility` | 默认 `visible`。`obscured` 在解锁前显示未知法术，`hidden` 在解锁前从图鉴隐藏。 |
| `release` | 必填。初识的释放配置，字段见下表。 |
| `mana_cost` | 必填。初识的单次基础魔力费用，有限非负数。 |
| `card_cooldown_ticks` | 非负整数，默认 0 禁用符卡。正值表示同名符卡共享的冷却 tick 数。 |
| `strength_scale` | 默认 `0.0`。有限数值，法术强度参与指定伤害的系数。 |
| `behavior` | 必填。奥法 Java `SpellBehavior` 的登记 ID。行为接收当前精进阶段及已解析的施法上下文。 |
| `mastery` | 默认 `{}`。Java 类型为 `Map<SpellMastery, MasteryStage>`，按精进阶段设定升阶要求和施法参数覆盖。 |

名称和描述使用 `spell.<namespace>.<path>` 与 `spell.<namespace>.<path>.description`，翻译由 DataGen 维护。图标取 `assets/<namespace>/textures/spell/<path>.png`，缺失时使用通用图标。法杖的固定一秒选法等待由施法会话负责。 [《航迹》法术机制](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mechanics.md#法术吟唱)

### 释放 `release`

`type` 由奥法解释，决定何时发射或在哪生效。`target_selector` 用于 `homing` 和 `targeted` 的初次实体锁定，直接使用 Saturn `TargetSelector.CODEC`。奥法按释放类型和法术规则确认最终目标，再决定回退。 [Saturn `TargetSelector`](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/data/ability/TargetSelector.java#L21-L29) · [《航迹》释放类型](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mechanics.md#法术释放类型)

| `type` | 目标与回退 |
| --- | --- |
| `projectile` 投射 | 沿瞄准方向发射，命中时执行业务效果。 |
| `homing` 跟踪 | 要求 `target_selector`。有效锁定目标用于追踪，目标不可用时按 `projectile` 发射。 |
| `summon` 召唤 | 奥法取瞄准位置并在该位置触发。 |
| `targeted` 指定 | 要求 `target_selector`。目标不可用时按 `summon` 尝试用瞄准位置，位置也无效时拒绝施法。 |
| `self` 本体 | 生效对象为施法者。 |
| `area` 范围 | 以释放时施法者的位置为相对坐标原点。范围形状、偏移和生效对象由法术行为确定。 |

范围法术的释放配置只需 `{"type": "area"}`。如果行为需要查找范围内的实体，可以在执行效果时调用 Saturn 选择器。命中后的筛选也由行为处理，例如火球在爆炸点附近筛选灼烧对象。每个行为声明支持的释放类型，加载时检查初识配置和每阶覆盖的类型是否兼容。

### 精进 `mastery`

`SpellMastery` 是固定 Java 枚举，声明顺序即升阶顺序。JSON 与玩家存档都使用显式序列名。法术解锁时取得 `NOVICE`，初识参数来自法术定义顶层。`mastery` 只接受后续四阶的键，阶段必须连续，最后一个已配置阶段为该法术当前上限。 [《航迹》精进规则](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/mastery.md)

```java
public enum SpellMastery implements StringRepresentable {
    NOVICE("novice"),         // 初识 Novice
    ADEPT("adept"),           // 熟练 Adept
    EXPERT("expert"),         // 掌握 Expert
    RESONANT("resonant"),     // 共鸣 Resonant
    HARMONIOUS("harmonious"); // 谐律 Harmonious

    public static final Codec<SpellMastery> CODEC = StringRepresentable.fromEnum(SpellMastery::values);

    private final String serializedName;

    SpellMastery(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
```

| 每阶字段 | 类型与约束 |
| --- | --- |
| `materials` | 必填。带数量的材料列表，允许空列表。每项为 `ingredient` 和 `count`，沿用现有 `CountedIngredient.CODEC` 的 JSON 格式。 |
| `condition` | 可选。包含 `mode` 与 Saturn `EntityCondition.CODEC` 解析的 `predicate`。`mode` 为 `required` 或 `optional`。 |
| `condition.materials_if_met` | 可选，仅 `optional` 可用。条件达成时用于本次升阶的完整替换材料表，允许空列表。 |
| `mana_cost`、`release`、`strength_scale` | 可选。各自覆盖上一阶段的有效值。`release` 整体替换。 |

法术书按法术 ID 和阶段保存一次性达成记录。升阶时读取已有记录，也可用 Saturn 条件检查玩家的当前状态。曾击败指定敌人、曾在指定地点施法这类要求，由奥法服务端事件记录事实，再供条件查询。强制条件未达成时拒绝升阶，可选条件未达成时使用常规材料表。Java 行为按当前阶段决定伤害、效果参数和新增机制，也可读取已记录的条件达成情况。可选条件的额外分支与升阶后补领规则留在法术成长设计中确定。 [法术成长](spell-progression.md) · [Saturn `EntityCondition`](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/data/condition/EntityCondition.java#L16-L34)

## 流派 `SpellSchool`

注册表 ID 为 `arcane_renaissance:spell_school`。`SpellSchool` 的注册数据只有 `color`，用 24 位 RGB 整数表示。显示名使用 `spell_school.<namespace>.<path>`，由 DataGen 维护中英文译文。首版内置五个流派，均使用 `arcane_renaissance` 命名空间。 [《航迹》流派](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/types-and-schools.md#流派)

| 路径 | 中文名 | 英文名 |
| --- | --- | --- |
| `blaze` | 炽焰流派 | Blaze School |
| `frost` | 寒冰流派 | Frost School |
| `storm` | 风暴流派 | Storm School |
| `geo` | 磐石流派 | Geo School |
| `divine` | 神圣流派 | Divine School |

### 流派注册表示例

`ARSpellSchools` 建立流派表，再添加炽焰条目。颜色为示例值，模组入口调用 `ARSpellSchools.register(modBus)`。

```java
public final class ARSpellSchools {
    private static final DeferredRegister<SpellSchool> SCHOOLS = DeferredRegister.create(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MODID, "spell_school"),
            ArcaneRenaissance.MODID);

    public static final Registry<SpellSchool> REGISTRY = SCHOOLS.makeRegistry(builder -> {});

    public static final DeferredHolder<SpellSchool, SpellSchool> BLAZE =
            SCHOOLS.register("blaze", () -> new SpellSchool(0xFF6A32));

    public static void register(IEventBus modBus) {
        SCHOOLS.register(modBus);
    }
}
```

`ARAttributes` 根据同一份 Java 内置流派清单登记玩家亲和，例如 `arcane_renaissance:affinity.blaze`，基础值为 `0`，允许有符号修正。法杖提供实际修正值，施法按 `school` 查对应属性。战斗结算也用流派 ID 匹配流派抗性。流派归属可以用于图鉴分组，法术行为明确决定调用哪些流派机制。 [法杖与材料](staff.md) · [《航迹》战斗结算](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/mechanics/combat-resolution.md)

## 流派属性 `SpellEffectType`

每个机制由 Java 实现，并通过有明确字段和取值校验的类型来传参。首版沿用 Saturn 的类型登记和 `MapCodec` 分发。每个流派属性按用途实现相应接口，在 `registry` 以奥法命名空间登记其 `MapCodec`。例如灼烧实现 `BiEntityAction`，制导这种选目标机制实现 `TargetSelector`。这样同一种机制可由多个法术调用，也可被 Saturn 动作数据按 ID 引用。流派属性本身采用这些类型条目。 [Saturn `BiEntityAction`](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/data/action/BiEntityAction.java#L16-L33) · [Saturn 目标选择器登记示例](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/registry/content/SaturnTargetSelectors.java#L14-L23)

### 流派属性注册表示例

`ARSpellEffects` 向 Saturn 的双实体动作表添加 `arcane_renaissance:burn`。模组入口调用 `ARSpellEffects.register(modBus)`。

```java
public final class ARSpellEffects {
    private static final DeferredRegister<MapCodec<? extends BiEntityAction>> ACTIONS =
            DeferredRegister.create(SaturnRegistries.BI_ENTITY_ACTION_TYPE, ArcaneRenaissance.MODID);

    public static final DeferredHolder<MapCodec<? extends BiEntityAction>, MapCodec<BurnAction>> BURN =
            ACTIONS.register("burn", () -> BurnAction.CODEC);

    public static void register(IEventBus modBus) {
        ACTIONS.register(modBus);
    }
}
```

`BurnAction` 实现 `BiEntityAction`。它的 `codec()` 返回静态的 `CODEC`，`execute(...)` 负责施加灼烧。下面是由该类声明的参数格式。

```java
public static final MapCodec<BurnAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.doubleRange(0.0, 1.0).fieldOf("chance").forGetter(BurnAction::chance),
        Codec.intRange(1, Integer.MAX_VALUE).fieldOf("duration_ticks").forGetter(BurnAction::durationTicks)
).apply(instance, BurnAction::new));
```

在允许 Saturn 双实体动作的 JSON 字段中，可以写下列配置。法术的 Java 行为也可以直接构造 `new BurnAction(0.2, 120)` 并调用它。

```json
{ "type": "arcane_renaissance:burn", "chance": 0.2, "duration_ticks": 120 }
```

| 机制 | 参数与执行边界 |
| --- | --- |
| `arcane_renaissance:burn` 灼烧 | `chance` 为 `[0, 1]`，`duration_ticks` 为正整数。火球爆炸时按精进阶段为范围内合格目标调用灼烧。灼烧实例记录其剩余时间，已有灼烧时取较长持续时间。 |
| 爆燃 | 法术可通过动作施加爆燃。目标身上的剩余时间和层数由运行时状态保存，由奥法的后续炽焰伤害流程处理叠层和引爆。具体数值随爆燃实现确定。 |

`SpellBehavior` 是奥法的 Java 接口，登记在 `arcane_renaissance:spell_behavior`。行为定义法术自己的时序与精进效果，持有或构造单次调用的结构化参数，再调用 Saturn 动作、选择器或奥法战斗入口。释放方式只从 `release.type` 读取。法术伤害经奥法战斗结算，以便统一应用流派、法术强度及抗性。 [《航迹》炽焰属性](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/school-attributes/炽焰流派.md)

## 法术行为的实现建议

编写 `SpellBehavior` 时，**推荐优先复用土星库（Saturn）**。先检查现有选择器、条件、动作和调度工具能否表达法术规则。遇到特殊要求，可以组合内置能力或扩展对应接口。比如灼烧需要保留更长的燃烧时间，就用奥法的 `BurnAction` 实现 Saturn 的 `BiEntityAction`。

通用精进覆盖保留 `mana_cost`、`strength_scale` 和 `release`。法术特有的精进效果由行为处理。具体选型见[实现建议与三个可玩案例](../../implementation/saturn-spells.md#新增法术时优先复用-saturn)。

## 火球术样本

这个 JSON 用于验收初识阶段。射线距离 `12` 是样本参数。火球的伤害和灼烧概率由 `arcane_renaissance:fireball` 行为按阶段提供。完整精进数据随材料条目补齐。 [火球术设计](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/library/magic-vanilla/spells/炽焰流派/火球术.md)

```json
{
  "school": "arcane_renaissance:blaze",
  "category": "attack",
  "rarity": "common",
  "release": {
    "type": "homing",
    "target_selector": { "type": "saturn:ray", "length": 12, "limit": 1 }
  },
  "mana_cost": 6,
  "strength_scale": 0.5,
  "behavior": "arcane_renaissance:fireball"
}
```

给测试定义追加下面的 `mastery`，可同时验证材料格式和 Saturn 等级条件。纸张和等级门槛是加载样例。 [Saturn 等级条件](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/data/condition/builtin/entity/ExperienceLevelCondition.java)

```json
{
  "mastery": {
    "adept": {
      "materials": [{ "ingredient": { "item": "minecraft:paper" }, "count": 2 }],
      "condition": {
        "mode": "required",
        "predicate": { "type": "saturn:experience_level", "comparison": ">=", "compare_to": 5 }
      }
    }
  }
}
```

服务端选择候选并校验释放配置与目标后，调用 `ManaManager` 支付。支付成功时更新施法会话，再由火球行为发出投射物。投射物命中后结算火球伤害和灼烧，落空仍按已成立施法处理。Saturn 的作用点是目标选择、精进条件以及被行为调用的动作。候选、吟唱、魔力、超载、耐久、积势和施法成立由奥法持有。 [施法执行边界](spellcasting.md#执行边界) · [Saturn 扣费处理](https://github.com/IAFEnvoy/Saturn/blob/07631f0d4b5743a54c13ff5340c0731426560ba8/src/main/java/com/iafenvoy/saturn/data/cost/CostPayment.java)

## 实现交接与验收

法术数据范围通过设计 Gate，交给 R1 定义加载和 R2 样本施法实施。R1 校验必填字段、流派与行为 ID、Saturn 类型 ID、数值范围、精进阶段连续性和释放兼容性，报错应指出法术 ID 与出错字段。用两个条目验证世界加载、卷轴引用、缺失定义和独立服同步，覆盖只写 `type` 的范围释放配置。R2 用火球验证跟踪、无目标回退、付费失败保留候选、成功只更新一次、落空与命中分流，以及命中时的灼烧参数。Saturn 1.21.1 的源码接口已核对，依赖接线与实机结果由实现验收记录。

## 实现状态

R1 数据层已实现：`arcane_renaissance:spell` 数据包注册表、`spell_school` 与 `spell_behavior` 内置注册表、五个流派与五个亲和属性、`arcane_renaissance:burn` 动作、两个样本条目和加载校验。字段、阶段继承与校验规则按本页执行；行为执行随 R2 施法会话。代码位置、样本与验证记录见[法术数据实现报告](../../implementation/spell-data.md)。
