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
        this.addPair(ARItems.SPELL_SCROLL.get().getDescriptionId(), "Spell Scroll", "法术卷轴");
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
