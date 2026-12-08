package net.aurorisla.renaissance.arcane.datagen;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.aurorisla.renaissance.arcane.registry.ARCreativeTabs;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARResources;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class ArcaneLanguageProvider extends LanguageProvider {
    private final Locale locale;

    public ArcaneLanguageProvider(PackOutput output, Locale locale) {
        super(output, ArcaneRenaissance.MOD_ID, locale.id);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        this.addPair(ARAttributes.MAX_STABLE.value().getDescriptionId(), "Maximum Stable Mana", "稳态魔力上限");
        this.addPair(ARAttributes.MAX_DYNAMIC.value().getDescriptionId(), "Maximum Dynamic Mana", "涌态魔力上限");
        this.addPair(ARAttributes.STABLE_REGEN_RATE.value().getDescriptionId(), "Stable Mana Recovery Rate", "稳态魔力回复倍率");
        this.addPair("hud.arcane_renaissance.mana.stable", "Stable Mana %s/%s", "稳态魔力 %s/%s");
        this.addPair("hud.arcane_renaissance.mana.dynamic", "Dynamic Mana %s/%s", "涌态魔力 %s/%s");
        this.addPair("hud.arcane_renaissance.mana.overload", "Overloaded: %s s", "超载剩余 %s 秒");
        this.addPair(ARResources.nameKey(ARResources.STABLE_MANA), "Stable Mana", "稳态魔力");
        this.addPair(ARResources.nameKey(ARResources.DYNAMIC_MANA), "Dynamic Mana", "涌态魔力");
        this.addPair(ARResources.nameKey(ARResources.MANA_OVERLOAD), "Mana Overload", "魔力超载");
        this.addPair("commands.arcane_renaissance.mana.get", "%s  |  %s  |  %s", "%s  |  %s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.set", "Updated mana for %s. %s  |  %s", "已设置 %s 的魔力。%s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.add", "%s gained %s mana. %s  |  %s", "%s 获得了 %s 点魔力。%s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.deduct", "%s lost %s mana. %s  |  %s", "%s 被扣除了 %s 点魔力。%s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.consume", "%s paid the mana cost. %s  |  %s", "%s 已支付魔力费用。%s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.overloaded", "%s paid with mana overload. %s  |  %s",
                "%s 已通过魔力超载支付费用。%s  |  %s");
        this.addPair("commands.arcane_renaissance.mana.insufficient", "%s has insufficient mana.", "%s 的魔力不足。");
        this.addPair("commands.arcane_renaissance.mana.overload_active", "%s is already overloaded.", "%s 已处于魔力超载状态。");
        this.addPair("commands.arcane_renaissance.mana.invalid_payment", "%s cannot pay that mana cost.", "%s 无法支付这笔魔力费用。");
        this.addPair("commands.arcane_renaissance.mana.dead_player", "Wait for the player to respawn before changing mana.",
                "请等玩家复活后再调整魔力。");
        this.addPair(ARBlocks.KILN.get().getDescriptionId(), "Kiln", "窑炉");
        this.addPair(ARBlocks.KILN_CHAMBER.get().getDescriptionId(), "Kiln Chamber", "窑室");
        this.addPair(ARBlocks.MORTAR.get().getDescriptionId(), "Mortar", "研钵");
        this.addPair(ARBlocks.ALEMBIC.get().getDescriptionId(), "Alembic", "蒸馏器");
        this.addPair(ARBlocks.IMBUER.get().getDescriptionId(), "Imbuer", "蕴仪");
        this.addPair(ARBlocks.IMBUER_PEDESTAL.get().getDescriptionId(), "Imbuer Pedestal", "蕴仪底座");
        this.addPair(ARBlocks.INDUCTOR.get().getDescriptionId(), "Inductor", "导引柱");
        this.addPair(ARBlocks.INSCRIBER.get().getDescriptionId(), "Inscriber", "铭刻仪");
        this.addPair(ARBlocks.ARCHIVE.get().getDescriptionId(), "Archive Table", "档案台");
        this.addPair(ARBlocks.STAFF_ASSEMBLER.get().getDescriptionId(), "Staff Assembler", "法杖装配台");
        this.addPair(ARBlocks.CODIFIER_FRAME.get().getDescriptionId(), "Codifier Frame", "编纂仪框架");
        this.addPair(ARBlocks.CODIFIER.get().getDescriptionId(), "Codifier", "编纂仪");
        this.addPair(ARBlocks.CONCENTRATOR.get().getDescriptionId(), "Concentrator", "凝练仪");
        this.addPair("container.arcane_renaissance.concentrator", "Concentrator", "凝练仪");
        this.addPair("container.arcane_renaissance.concentrator.fuel", "Lava %s/%s mB", "岩浆 %s/%s mB");
        this.addPair("container.arcane_renaissance.concentrator.output", "Product", "产物");
        this.addPair("concentrator.arcane_renaissance.core", "Body material", "主体材料");
        this.addPair("concentrator.arcane_renaissance.guide", "Guiding medium", "引导介质");
        this.addPair("concentrator.arcane_renaissance.stabilizer", "Stabilizer", "稳定剂");
        this.addPair("concentrator.arcane_renaissance.activator", "Activator", "激发剂");
        this.addPair("jei.arcane_renaissance.concentrator", "Concentrating", "凝聚");
        this.addPair(ARItems.MANA_SALT_COMMON.get().getDescriptionId(), "Common Mana Salt", "平凡之盐");
        this.addPair(ARItems.MANA_SALT_RARE.get().getDescriptionId(), "Rare Mana Salt", "非凡之盐");
        this.addPair(ARItems.MANA_SALT_EPIC.get().getDescriptionId(), "Epic Mana Salt", "哲人之盐");
        this.addPair(ARItems.INK_CRYSTAL_PAGE.get().getDescriptionId(), "Ink Crystal Page", "墨晶书页");
        this.addPair("container.arcane_renaissance.staff_assembler", "Staff Assembler", "法杖装配台");
        this.addPair("container.arcane_renaissance.staff_assembler.output", "Staff", "法杖");
        this.addPair("container.arcane_renaissance.staff_assembler.staff", "Staff", "法杖");
        this.addPair("container.arcane_renaissance.staff_assembler.rune", "Runes", "符文");
        this.addPair("staff_part.arcane_renaissance.shaft", "Shaft", "杖身");
        this.addPair("staff_part.arcane_renaissance.core", "Core", "核心");
        this.addPair("staff_part.arcane_renaissance.heart", "Heart", "杖芯");
        this.addPair("staff_part.arcane_renaissance.binding", "Binding", "绑定结");
        this.addPair("item.arcane_renaissance.staff.stats", "Staff Attributes", "法杖属性");
        this.addPair("item.arcane_renaissance.staff.stat.durability", "Durability %s", "耐久 %s");
        this.addPair("item.arcane_renaissance.staff.stat.melee", "Melee %s", "近战 %s");
        this.addPair("item.arcane_renaissance.staff.stat.missile", "Missile %s", "魔弹 %s");
        this.addPair("item.arcane_renaissance.staff.stat.spell_power", "Spell Power %s", "法术强度 %s");
        this.addPair("item.arcane_renaissance.staff.stat.efficiency", "Efficiency %s", "魔导效能 %s");
        this.addPair("item.arcane_renaissance.staff.stat.attack_speed", "Attack Speed %s", "攻击速度 %s");
        this.addPair("item.arcane_renaissance.staff.stat.affinity", "%s %s", "%s %s");
        this.addPair("item.arcane_renaissance.staff.parts", "Parts", "部件");
        this.addPair("item.arcane_renaissance.staff.runes", "Runes", "符文");
        this.addPair("item.arcane_renaissance.staff.missile_school", "Missile School: %s", "魔弹流派：%s");
        this.addPair(ARItems.RUNE.get().getDescriptionId(), "Rune", "符文");
        this.addPair("rune.arcane_renaissance.blaze_rune", "Rune of Blaze", "炽焰符文");
        this.addPair("rune.arcane_renaissance.frost_rune", "Rune of Frost", "寒冰符文");
        this.addPair("rune.arcane_renaissance.storm_rune", "Rune of Storm", "风暴符文");
        this.addPair("rune.arcane_renaissance.geo_rune", "Rune of Earth", "磐石符文");
        this.addPair("rune.arcane_renaissance.divine_rune", "Rune of Divine", "神圣符文");
        this.addPair("item.arcane_renaissance.rune.school", "Missile School: %s", "魔弹流派：%s");
        this.addPair("item.arcane_renaissance.rune.spell_power", "Spell Power %s", "法术强度 %s");
        this.addPair("item.arcane_renaissance.rune.efficiency", "Efficiency %s", "魔导效能 %s");
        this.addPair("item.arcane_renaissance.rune.durability", "Durability %s", "耐久 %s");
        this.addPair("item.arcane_renaissance.rune.attack_speed", "Attack Speed %s", "攻击速度 %s");
        this.addPair("item.arcane_renaissance.rune.affinity", "%s %s", "%s %s");
        this.addPair("item.arcane_renaissance.rune.hint", "Socketed at the staff assembler; permanent.",
                "在法杖装配台镶嵌，镶嵌后不可卸下。");
        this.addPair("attribute.name.arcane_renaissance.magic.efficiency", "Magic Efficiency", "魔导效能");
        this.addPair("screen.arcane_renaissance.archive", "Archive Table", "档案台");
        this.addPair("screen.arcane_renaissance.archive.hint", "Select a spell to review or advance it.",
                "选择法术查看详情或进行精进。");
        this.addPair("screen.arcane_renaissance.archive.group", "Spell Groups", "编组");
        this.addPair("screen.arcane_renaissance.archive.upgrade", "Advance", "精进");
        this.addPair("screen.arcane_renaissance.archive.close", "Close", "关闭");
        this.addPair("screen.arcane_renaissance.archive.current", "Current: %s", "当前：%s");
        this.addPair("screen.arcane_renaissance.archive.next", "Next: %s", "下一级：%s");
        this.addPair("screen.arcane_renaissance.archive.max", "Maximum mastery", "已达最高等级");
        this.addPair("screen.arcane_renaissance.archive.materials", "Materials", "材料");
        this.addPair("screen.arcane_renaissance.archive.condition_required", "Requires the stage condition",
                "需要满足该阶段条件");
        this.addPair("screen.arcane_renaissance.archive.condition_optional", "Optional condition",
                "可选条件");
        this.addPair("screen.arcane_renaissance.archive.condition_met", "Condition met", "条件已完成");
        this.addPair("screen.arcane_renaissance.archive.condition_unmet", "Condition not met", "条件未完成");
        this.addPair("screen.arcane_renaissance.archive.no_spell", "No spell unlocked yet", "尚未解锁任何法术");
        this.addPair("spell_mastery.novice", "Novice", "初识");
        this.addPair("spell_mastery.adept", "Adept", "熟练");
        this.addPair("spell_mastery.expert", "Expert", "掌握");
        this.addPair("spell_mastery.resonant", "Resonant", "共鸣");
        this.addPair("spell_mastery.harmonious", "Harmonious", "谐律");
        this.addPair("mastery.arcane_renaissance.error.no_spell", "That spell is unavailable.",
                "该法术不可用。");
        this.addPair("mastery.arcane_renaissance.error.locked", "That spell is not unlocked.",
                "该法术尚未解锁。");
        this.addPair("mastery.arcane_renaissance.error.max", "This spell is already at maximum mastery.",
                "该法术已达最高精进等级。");
        this.addPair("mastery.arcane_renaissance.error.condition", "The stage condition is not met.",
                "尚未满足该阶段条件。");
        this.addPair("mastery.arcane_renaissance.error.materials", "Missing materials for this stage.",
                "缺少该阶段所需的材料。");
        this.addPair(ARItems.ARCANE_SLATE.get().getDescriptionId(), "Arcane Slate", "奥秘石板");
        this.addPair(ARItems.INSCRIBER_MOLD.get().getDescriptionId(), "Inscriber Mold", "铭刻模具");
        this.addPair("item.arcane_renaissance.inscriber_mold.pattern", "Pattern: %s", "图纹：%s");
        this.addPair("item.arcane_renaissance.inscriber_mold.material", "Material: %s", "材质：%s");
        this.addPair("item.arcane_renaissance.inscriber_mold.material.wood", "Wood", "木制");
        this.addPair("item.arcane_renaissance.inscriber_mold.material.clay", "Clay", "泥制");
        this.addPair("item.arcane_renaissance.inscriber_mold.material.metal", "Metal", "金属");
        this.addPair("item.arcane_renaissance.inscriber_mold.uses", "Uses left: %s", "剩余次数：%s");
        this.addPair("container.arcane_renaissance.inscriber", "Inscriber", "铭刻仪");
        this.addPair("container.arcane_renaissance.inscriber.lava", "Lava %s/%s mB", "岩浆 %s/%s mB");
        this.addPair("container.arcane_renaissance.inscriber.conflict", "Recipe conflict", "配方冲突");
        this.addPair("container.arcane_renaissance.archive", "Archive Table", "档案台");
        this.addPair("jei.arcane_renaissance.inscriber", "Inscribing", "铭刻");
        this.addPair("jei.arcane_renaissance.codifier", "Codifying", "编纂");
        this.addPair("jei.arcane_renaissance.kiln", "Kiln", "窑炉");
        this.addPair("jei.arcane_renaissance.mortar", "Grinding", "研磨");
        this.addPair("jei.arcane_renaissance.imbuer", "Imbuing", "蕴仪");
        this.addPair("jei.arcane_renaissance.time", "%.1fs", "%.1f 秒");
        this.addPair("block.arcane_renaissance.mortar.full", "The mortar has no room for this material.", "研钵放不下这种材料了。");
        this.addPair(ARItems.ROSE_COPPER.get().getDescriptionId(), "Rose Copper Ingot", "紫铜锭");
        this.addPair(ARItems.IRIDESCENT_GLASS.get().getDescriptionId(), "Iridescent Glass", "琉璃");
        this.addPair(ARItems.BASALT_INGOT.get().getDescriptionId(), "Basalt Ingot", "玄武锭");
        this.addPair(ARItems.SCARLET_FLOSS.get().getDescriptionId(), "Scarlet Floss", "朱绒");
        this.addPair(ARItems.IMBUED_DRAGONS_BREATH.get().getDescriptionId(), "Imbued Dragon's Breath", "充盈龙息");
        this.addPair(ARItems.kilnPlugin(KilnPlugin.BELLOWS).get().getDescriptionId(), "Bellows", "风箱");
        this.addPair(ARItems.kilnPlugin(KilnPlugin.OBSERVATION_WINDOW).get().getDescriptionId(), "Observation Window", "观察窗");
        this.addPair(ARItems.kilnPlugin(KilnPlugin.CRUCIBLE).get().getDescriptionId(), "Crucible", "坩埚");
        this.addPair(ARItems.kilnPlugin(KilnPlugin.GRATE).get().getDescriptionId(), "Grate", "炉栅");
        this.addPair(ARItems.kilnPlugin(KilnPlugin.REFRACTORY_LINING).get().getDescriptionId(), "Refractory Lining", "耐火炉衬");
        this.addPair("container.arcane_renaissance.kiln", "Kiln", "窑炉");
        this.addPair("container.arcane_renaissance.kiln.plugins", "Plugins", "插件");
        this.addPair("container.arcane_renaissance.kiln.output_full", "Clear the output slots to continue.", "清理产物槽后继续加工。");
        this.addPair("container.arcane_renaissance.kiln.requires_crucible", "Requires a crucible.", "需要安装坩埚。");
        this.addPair("container.arcane_renaissance.kiln.plugin_unavailable", "This upgrade could not be installed.", "无法安装该插件。");
        this.addPair("container.arcane_renaissance.alembic", "Alembic", "蒸馏器");
        this.addPair("container.arcane_renaissance.alembic.valve", "Valve", "气阀");
        this.addPair("container.arcane_renaissance.alembic.empty", "No solvent", "无溶剂");
        this.addPair("container.arcane_renaissance.alembic.solvent", "%1$s  %2$s / 2,000 mB", "%1$s  %2$s / 2,000 mB");
        this.addPair("container.arcane_renaissance.alembic.materials", "Materials", "已投原料");
        this.addPair("container.arcane_renaissance.alembic.results", "Next batch", "预计下批产物");
        this.addPair("container.arcane_renaissance.alembic.more_materials", "And %s more", "另有 %s 种原料");
        this.addSpellTranslations();
        this.addPair(ARCreativeTabs.titleKey(ARCreativeTabs.SPELLS.getId()), "Arcane Renaissance | Spells", "奥法新生 | 法术");
        this.addPair(ARCreativeTabs.titleKey(ARCreativeTabs.MATERIALS.getId()), "Arcane Renaissance | Materials", "奥法新生 | 材料");
        this.addPair(ARCreativeTabs.titleKey(ARCreativeTabs.TOOLS.getId()), "Arcane Renaissance | Tools", "奥法新生 | 工具");
        this.addPair(ARCreativeTabs.titleKey(ARCreativeTabs.BUILDING_BLOCKS.getId()), "Arcane Renaissance | Building Blocks", "奥法新生 | 建筑方块");
    }

    private void addPair(String key, String english, String chinese) {
        this.add(key, this.locale == Locale.EN_US ? english : chinese);
    }

    /**
     * Spell, school, rarity, scroll and affinity keys owned by the spell data contract.
     */
    private void addSpellTranslations() {
        this.addPair("spell.arcane_renaissance.fireball", "Fireball", "火球术");
        this.addPair("spell.arcane_renaissance.fireball.description",
                "Hurls a small ball of blaze that burns the target it hits.",
                "掷出一团炽焰，灼烧命中的目标。");
        this.addPair("spell.arcane_renaissance.frost_shard", "Frost Shard", "寒霜碎片");
        this.addPair("spell.arcane_renaissance.frost_shard.description",
                "R1 sample spell used to verify loading, scrolls and the synced spellbook.",
                "用于验证定义加载、卷轴与法术书同步的 R1 样本法术。");
        this.addPair("spell_school.arcane_renaissance.blaze", "Blaze School", "炽焰流派");
        this.addPair("spell_school.arcane_renaissance.frost", "Frost School", "寒冰流派");
        this.addPair("spell_school.arcane_renaissance.storm", "Storm School", "风暴流派");
        this.addPair("spell_school.arcane_renaissance.geo", "Geo School", "磐石流派");
        this.addPair("spell_school.arcane_renaissance.divine", "Divine School", "神圣流派");
        this.addPair("rarity.arcane_renaissance.common", "Common", "普通");
        this.addPair("rarity.arcane_renaissance.rare", "Rare", "稀有");
        this.addPair("rarity.arcane_renaissance.epic", "Epic", "史诗");
        this.addPair("attribute.name.arcane_renaissance.affinity.blaze", "Blaze Affinity", "炽焰亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.frost", "Frost Affinity", "寒冰亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.storm", "Storm Affinity", "风暴亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.geo", "Geo Affinity", "磐石亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.divine", "Divine Affinity", "神圣亲和");
        this.addPair("attribute.name.arcane_renaissance.magic.spell_power", "Spell Power", "法术强度");
        this.addPair("attribute.name.arcane_renaissance.magic.modifier", "Magic Modifier", "魔力修正");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance", "Spell Resistance", "法术抗性");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance.blaze", "Blaze Resistance", "炽焰抗性");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance.frost", "Frost Resistance", "寒冰抗性");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance.storm", "Storm Resistance", "风暴抗性");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance.geo", "Geo Resistance", "磐石抗性");
        this.addPair("attribute.name.arcane_renaissance.magic.resistance.divine", "Divine Resistance", "神圣抗性");
        this.addPair("death.attack.arcane_renaissance.spell_magical", "%1$s was blasted by %2$s's spell",
                "%1$s被%2$s的法术击倒");
        this.addPair("death.attack.arcane_renaissance.spell_magical.player", "%1$s was blasted by %2$s's spell",
                "%1$s被%2$s的法术击倒");
        this.addPair("death.attack.arcane_renaissance.spell_physical", "%1$s was struck down by %2$s's spell",
                "%1$s被%2$s的法术击倒");
        this.addPair("death.attack.arcane_renaissance.spell_physical.player", "%1$s was struck down by %2$s's spell",
                "%1$s被%2$s的法术击倒");
        this.addPair(ARItems.SPELL_SCROLL.get().getDescriptionId(), "Spell Scroll", "法术卷轴");
        this.addPair(ARItems.STAFF.get().getDescriptionId(), "Apprentice Staff", "入门法杖");
        this.addPair(ARItems.DEMONSTRATION_SCROLL.get().getDescriptionId(), "Demonstration Scroll", "演示卷轴");
        this.addPair(ARItems.SPELL_CARD.get().getDescriptionId(), "Spell Card", "符卡");
        this.addPair("item.arcane_renaissance.demonstration_scroll.empty", "No spell is inscribed.",
                "未铭刻法术。");
        this.addPair("item.arcane_renaissance.demonstration_scroll.unavailable", "Spell %s is unavailable.",
                "法术 %s 不可用。");
        this.addPair("item.arcane_renaissance.demonstration_scroll.school", "School: %s", "流派：%s");
        this.addPair("item.arcane_renaissance.demonstration_scroll.mana", "Mana Cost: %s", "魔力消耗：%s");
        this.addPair("item.arcane_renaissance.spell_card.empty", "No spell is inscribed.", "未铭刻法术。");
        this.addPair("item.arcane_renaissance.spell_card.unavailable", "Spell %s is unavailable.",
                "法术 %s 不可用。");
        this.addPair("item.arcane_renaissance.spell_card.school", "School: %s", "流派：%s");
        this.addPair("item.arcane_renaissance.spell_card.mana", "Mana Cost: %s", "魔力消耗：%s");
        this.addPair("item.arcane_renaissance.spell_card.cooldown", "The card is still cooling down.",
                "符卡仍在冷却。");
        this.addPair("item.arcane_renaissance.spell_card.cooldown_hint",
                "Casts without mana. Ignores mastery and shares one long cooldown.",
                "不消耗魔力施放。不受精进影响，并共享一段长冷却。");
        this.addPair("item.arcane_renaissance.spell_item.error.unavailable", "That spell is unavailable.",
                "该法术不可用。");
        this.addPair("item.arcane_renaissance.spell_item.error.no_spells", "No spell is ready.",
                "没有可施放的法术。");
        this.addPair("item.arcane_renaissance.spell_item.error.no_mana", "Not enough mana.", "魔力不足。");
        this.addPair("item.arcane_renaissance.spell_item.error.overload_active",
                "Mana overload is already active.", "魔力已处于超载状态。");
        this.addPair("item.arcane_renaissance.spell_item.error.cooldown", "Still recovering.", "尚未恢复。");
        this.addPair("item.arcane_renaissance.spell_item.error.no_momentum",
                "Momentum is too low for an epic spell.", "积势不足以施放史诗法术。");
        this.addPair("commands.arcane_renaissance.momentum.get", "%s  |  Momentum %s/%s",
                "%s  |  积势 %s/%s");
        this.addPair("commands.arcane_renaissance.momentum.set", "Set momentum for %s.  |  %s/%s",
                "已设置 %s 的积势。  |  %s/%s");
        this.addPair("commands.arcane_renaissance.stats.header", "Spell stats for %s", "%s 的法术统计");
        this.addPair("commands.arcane_renaissance.stats.line", "  %s  |  casts %s  |  mastery %s",
                "  %s  |  施放 %s  |  精进 %s");
        this.addPair("commands.arcane_renaissance.stats.empty", "%s has no recorded spell stats.",
                "%s 还没有法术统计记录。");
        this.addPair("item.arcane_renaissance.staff.hint", "Right-click to cast the selected spell.",
                "右键施放当前选中的法术。");
        this.addPair("item.arcane_renaissance.staff.select", "Scroll to change the selection.",
                "滚轮切换选中的法术。");
        this.addPair("item.arcane_renaissance.staff.no_spells", "No spell is ready to cast.", "没有可施放的法术。");
        this.addPair("item.arcane_renaissance.staff.unavailable", "That spell is unavailable.", "该法术不可用。");
        this.addPair("item.arcane_renaissance.staff.no_mana", "Not enough mana.", "魔力不足。");
        this.addPair("item.arcane_renaissance.staff.no_momentum",
                "Momentum is too low for an epic spell.", "积势不足以施放史诗法术。");
        this.addPair("item.arcane_renaissance.staff.overload_active", "Mana overload is already active.",
                "魔力已处于超载状态。");
        this.addPair("item.arcane_renaissance.staff.cooldown", "The staff is still recovering.", "法杖尚未恢复。");
        this.addPair("item.arcane_renaissance.staff.missile_hint",
                "Left-click while holding ALT, or aim beyond melee reach, to fire a missile.",
                "按住 ALT 左键，或在近战距离外瞄准目标左键，发射魔弹。");
        this.addPair("item.arcane_renaissance.damaged_staff", "Damaged Staff", "受损法杖");
        this.addPair("item.arcane_renaissance.damaged_staff.broken", "The staff is spent", "法杖已经损坏");
        this.addPair("item.arcane_renaissance.damaged_staff.hint", "Cannot be repaired; dismantle it at the staff assembler.",
                "无法修复，可在法杖装配台拆解。");
        this.addPair("item.arcane_renaissance.damaged_staff.dismantle", "Dismantling returns part of the shaft and %s",
                "拆解可回收部分杖身与%s");
        this.addPair("item.arcane_renaissance.staff_remnant", "Staff Remnant", "法杖残件");
        this.addPair("container.arcane_renaissance.staff_assembler.dismantle", "Dismantle", "拆解");
        this.addPair("hud.arcane_renaissance.cast.slot", "%s  %s", "%s  %s");
        this.addPair("hud.arcane_renaissance.cast.preview", "Next: %s", "下一张：%s");
        this.addPair("hud.arcane_renaissance.cast.cost", "Mana %s", "魔力 %s");
        this.addPair("hud.arcane_renaissance.cast.momentum", "Momentum %s/%s", "积势 %s/%s");
        this.addPair("key.categories.arcane_renaissance", "Arcane Renaissance", "奥法新生");
        this.addPair("key.arcane_renaissance.spellbook", "Spell Groups", "法术组");
        this.addPair("screen.arcane_renaissance.spellbook", "Spell Groups", "法术组");
        this.addPair("screen.arcane_renaissance.spellbook.group", "Group %s/%s", "第 %s/%s 组");
        this.addPair("screen.arcane_renaissance.spellbook.hint",
                "Click a spell to add it, click a slot to clear it, scroll for more spells.",
                "点击法术加入编组，点击槽位移除，滚轮翻阅法术。");
        this.addPair("screen.arcane_renaissance.spellbook.save", "Save", "保存");
        this.addPair("screen.arcane_renaissance.spellbook.select", "Set Current", "设为当前");
        this.addPair("screen.arcane_renaissance.spellbook.create", "New", "新建");
        this.addPair("screen.arcane_renaissance.spellbook.close", "Close", "关闭");
        this.addPair("spellbook.arcane_renaissance.error.no_group", "That spell group does not exist.",
                "该法术组不存在。");
        this.addPair("spellbook.arcane_renaissance.error.full", "No more spell groups can be created.",
                "法术组数量已满。");
        this.addPair("spellbook.arcane_renaissance.error.not_unlocked", "That spell is not unlocked.",
                "该法术尚未解锁。");
        this.addPair("spellbook.arcane_renaissance.error.duplicate", "A spell can only be placed once.",
                "同一法术只能放入一次。");
        this.addPair("spellbook.arcane_renaissance.error.incomplete", "The group needs every unlocked spell, or eight slots.",
                "已解锁不足八个时需要编入全部法术，达到八个后需要选满八格。");
        this.addPair("item.arcane_renaissance.spell_scroll.empty", "No spell is inscribed.", "未铭刻法术。");
        this.addPair("item.arcane_renaissance.spell_scroll.unavailable", "Spell %s is unavailable.",
                "法术 %s 不可用。");
        this.addPair("item.arcane_renaissance.spell_scroll.known", "You already know this spell.",
                "你已经掌握这个法术。");
        this.addPair("item.arcane_renaissance.spell_scroll.learned", "Learned %s.", "已掌握 %s。");
        this.addPair("item.arcane_renaissance.spell_scroll.school", "School: %s", "流派：%s");
        this.addPair("item.arcane_renaissance.spell_scroll.rarity", "Rarity: %s", "稀有度：%s");
        this.addPair("item.arcane_renaissance.spell_scroll.mana", "Mana Cost: %s", "魔力消耗：%s");
    }

    public enum Locale {
        EN_US("en_us"),
        ZH_CN("zh_cn");

        private final String id;

        Locale(String id) {
            this.id = id;
        }
    }
}
