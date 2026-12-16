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
     * Spell, aspect, rarity, scroll and affinity keys owned by the spell data contract.
     */
    private void addSpellTranslations() {
        this.addPair("stat.arcane_renaissance.spells_cast", "Spells Cast", "法术释放次数");
        this.addPair("stat.arcane_renaissance.spells_mastered", "Spell Mastery Upgrades", "法术精进次数");
        this.addPair("commands.arcane_renaissance.stats.total", "Spells cast: %s", "法术累计释放 %s 次");
        this.addPair("casting.arcane_renaissance.failed", "Spell execution failed", "法术执行失败");
        this.addPair("attribute.name.arcane_renaissance.magic_modifier", "Magic Modifier", "魔力修正");
        this.addPair("attribute.name.arcane_renaissance.magic_efficiency", "Magic Efficiency", "魔导效能");
        this.addPair("attribute.name.arcane_renaissance.spell_resistance", "Spell Resistance", "通用法术抗性");
        this.addPair("attribute.name.arcane_renaissance.resistance.flame", "Flame Resistance", "炽焰抗性");
        this.addPair("attribute.name.arcane_renaissance.resistance.frost", "Frost Resistance", "霜寒抗性");
        this.addPair("attribute.name.arcane_renaissance.resistance.tempest", "Tempest Resistance", "风暴抗性");
        this.addPair("attribute.name.arcane_renaissance.resistance.earth", "Earth Resistance", "磐石抗性");
        this.addPair("attribute.name.arcane_renaissance.resistance.radiance", "Radiance Resistance", "辉光抗性");
        this.addPair("attribute.name.arcane_renaissance.spell_strength", "Spell Strength", "法术强度");
        this.addPair("death.attack.arcane_renaissance.spell", "%1$s was slain by %2$s's spell", "%1$s 被 %2$s 的法术击杀了");
        this.addPair("death.attack.arcane_renaissance.spell.item", "%1$s was slain by %2$s using %3$s", "%1$s 被 %2$s 使用 %3$s 击杀了");
        this.addPair("spell.arcane_renaissance.ember_eruption", "Ember Eruption", "烬火迸发");
        this.addPair("spell.arcane_renaissance.ember_eruption.description",
                "Erupt three times at the marked location, once per second.", "在标记处每秒爆发一次，共三次。");
        this.addPair("casting.arcane_renaissance.points", "Momentum %s/%s", "积势 %s/%s");
        this.addPair("casting.arcane_renaissance.momentum", "Requires at least 5 momentum", "施放史诗法术至少需要 5 点积势");
        this.addPair(ARItems.SPELL_CARD.get().getDescriptionId(), "Spell Card", "符卡");
        this.addPair("item.arcane_renaissance.spell_card.named", "Spell Card · %s", "符卡 · %s");
        this.addPair("item.arcane_renaissance.spell_card.hint",
                "Instant · No mana · Base effect", "瞬发 · 不耗魔力 · 初识效果");
        this.addPair("item.arcane_renaissance.spell_card.duration", "Shared cooldown: %s s", "同名符卡共享冷却 %s 秒");
        this.addPair("item.arcane_renaissance.spell_card.cooldown", "Ready in %s s", "符卡冷却剩余 %s 秒");
        this.addPair("item.arcane_renaissance.spell_card.unavailable", "Invalid spell card", "符卡无效或法术不可刻印");
        this.addPair("spell.arcane_renaissance.afterglow", "Afterglow", "余晖");
        this.addPair("spell.arcane_renaissance.afterglow.description",
                "Heal twice. Gain absorption if health is low before the second pulse.",
                "立即治疗，一秒后再次治疗。第二次治疗前生命值不超过 10 时获得伤害吸收。");
        this.addPair("spell.arcane_renaissance.ember_seal", "Ember Seal", "烬火印");
        this.addPair("spell.arcane_renaissance.ember_seal.description",
                "Mark a location. After one second, scorch enemies within three blocks.",
                "标记落点，一秒后灼烧三格内的敌人。");
        this.addPair("spell.arcane_renaissance.frost_fan", "Frost Fan", "霜风");
        this.addPair("spell.arcane_renaissance.frost_fan.description",
                "Slow up to three nearby enemies in a cone ahead.",
                "减速前方锥形区域内最近的三个有效目标。");
        this.addPair("entity.arcane_renaissance.stone_guardian", "Stone Guardian", "岩石守卫");
        this.addPair("entity.arcane_renaissance.spell_projectile", "Spell Projectile", "法术投射物");
        this.addPair(ARItems.CASTING_FOCUS.get().getDescriptionId(), "Casting Focus (Debug)", "施法测试器");
        this.addPair("spell.arcane_renaissance.flame_wave", "Flame Wave", "烈焰冲击");
        this.addPair("spell.arcane_renaissance.flame_wave.description", "Scorch nearby foes.", "灼烧附近的敌人。");
        this.addPair("spell.arcane_renaissance.frost_armor", "Frost Armor", "冰霜护甲");
        this.addPair("spell.arcane_renaissance.frost_armor.description", "Gain temporary resistance.", "短暂获得抗性提升。");
        this.addPair("spell.arcane_renaissance.lightning", "Lightning", "落雷术");
        this.addPair("spell.arcane_renaissance.lightning.description", "Strike a target or the ground beneath your aim.", "雷击目标或瞄准的位置。");
        this.addPair("spell.arcane_renaissance.gale", "Gale", "疾风术");
        this.addPair("spell.arcane_renaissance.gale.description", "Move faster for a short time.", "短暂提高移动速度。");
        this.addPair("spell.arcane_renaissance.rock_shot", "Rock Shot", "岩弹");
        this.addPair("spell.arcane_renaissance.rock_shot.description", "Knock back the first target hit.", "击退命中的目标。");
        this.addPair("spell.arcane_renaissance.stone_guardian", "Stone Guardian", "岩石守卫");
        this.addPair("spell.arcane_renaissance.stone_guardian.description", "Summon a temporary guardian on open ground.", "在空旷的地面召唤临时守卫。");
        this.addPair("spell.arcane_renaissance.heal", "Heal", "治愈术");
        this.addPair("spell.arcane_renaissance.heal.description", "Restore health.", "恢复自身生命。");
        this.addPair("spell.arcane_renaissance.sanctuary", "Sanctuary", "圣光领域");
        this.addPair("spell.arcane_renaissance.sanctuary.description", "Shield yourself and nearby allies.", "保护自身与附近友方。");
        this.addPair("casting.arcane_renaissance.empty", "No usable spells in the current group", "当前法术组没有可用法术");
        this.addPair("casting.arcane_renaissance.aim", "No valid target or location", "没有有效目标或位置");
        this.addPair("casting.arcane_renaissance.mana", "Cannot pay mana", "魔力不足或处于超载中");
        this.addPair("casting.arcane_renaissance.cancel", "Cast cancelled", "已取消施法");
        this.addPair("casting.arcane_renaissance.ready", "Release to cast", "松开确认");
        this.addPair("casting.arcane_renaissance.waiting", "Confirmed", "已确认");
        this.addPair("casting.arcane_renaissance.next", "Next", "下一张");
        this.addPair("casting.arcane_renaissance.idle", "Hold use to cast", "按住右键吟唱");
        this.addPair("casting.arcane_renaissance.success", "Cast %s", "已释放 %s");
        this.addPair("spell.arcane_renaissance.fireball", "Fireball", "火球术");
        this.addPair("spell.arcane_renaissance.fireball.description",
                "Hurls a fireball that sets the target ablaze.",
                "掷出一团炽焰，灼烧命中的目标。");
        this.addPair("spell.arcane_renaissance.frost_shard", "Frost Shard", "冰刺");
        this.addPair("spell.arcane_renaissance.frost_shard.description",
                "Launch a shard that slows its target.",
                "发射冰刺，减缓命中目标的移动。");
        this.addPair("spell_aspect.arcane_renaissance.flame", "Flame", "炽焰");
        this.addPair("spell_aspect.arcane_renaissance.frost", "Frost", "霜寒");
        this.addPair("spell_aspect.arcane_renaissance.tempest", "Tempest", "风暴");
        this.addPair("spell_aspect.arcane_renaissance.earth", "Earth", "磐石");
        this.addPair("spell_aspect.arcane_renaissance.radiance", "Radiance", "辉光");
        this.addPair("rarity.arcane_renaissance.common", "Common", "普通");
        this.addPair("rarity.arcane_renaissance.rare", "Rare", "稀有");
        this.addPair("rarity.arcane_renaissance.epic", "Epic", "史诗");
        this.addPair("attribute.name.arcane_renaissance.affinity.flame", "Flame Affinity", "炽焰亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.frost", "Frost Affinity", "霜寒亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.tempest", "Tempest Affinity", "风暴亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.earth", "Earth Affinity", "磐石亲和");
        this.addPair("attribute.name.arcane_renaissance.affinity.radiance", "Radiance Affinity", "辉光亲和");
        this.addPair(ARItems.DEMONSTRATION_SCROLL.get().getDescriptionId(), "Demonstration Scroll", "演示卷轴");
        this.addPair("item.arcane_renaissance.demonstration_scroll.named", "Demonstration Scroll · %s", "演示卷轴 · %s");
        this.addPair("item.arcane_renaissance.demonstration_scroll.hint",
                "Use to cast instantly without mana or cooldown.", "右键直接施放，不消耗魔力，无冷却。");
        this.addPair("item.arcane_renaissance.demonstration_scroll.restricted",
                "Requires Creative mode or operator permission.", "仅创造模式或有调试权限的玩家可使用。");
        this.addPair(ARItems.SPELL_SCROLL.get().getDescriptionId(), "Spell Scroll", "法术卷轴");
        this.addPair("item.arcane_renaissance.spell_scroll.empty", "No spell is inscribed.", "未铭刻法术。");
        this.addPair("item.arcane_renaissance.spell_scroll.unavailable", "Spell %s is unavailable.",
                "法术 %s 不可用。");
        this.addPair("item.arcane_renaissance.spell_scroll.known", "You already know this spell.",
                "你已经掌握这个法术。");
        this.addPair("item.arcane_renaissance.spell_scroll.learned", "Learned %s.", "已掌握 %s。");
        this.addPair("item.arcane_renaissance.spell_scroll.aspect", "Aspect: %s", "法系：%s");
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
