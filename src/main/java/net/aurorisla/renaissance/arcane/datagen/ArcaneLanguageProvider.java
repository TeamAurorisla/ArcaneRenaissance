package net.aurorisla.renaissance.arcane.datagen;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ManaAttributes;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class ArcaneLanguageProvider extends LanguageProvider {
    private final Locale locale;

    public ArcaneLanguageProvider(PackOutput output, Locale locale) {
        super(output, ArcaneRenaissance.MODID, locale.id);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        addPair(ManaAttributes.MAX_STABLE.value().getDescriptionId(), "Maximum Stable Mana", "稳态魔力上限");
        addPair(ManaAttributes.MAX_DYNAMIC.value().getDescriptionId(), "Maximum Dynamic Mana", "涌态魔力上限");
        addPair(ManaAttributes.STABLE_REGEN_RATE.value().getDescriptionId(), "Stable Mana Recovery Rate", "稳态魔力回复倍率");
        addPair("hud.arcane_renaissance.mana.stable", "Stable Mana %s/%s", "稳态魔力 %s/%s");
        addPair("hud.arcane_renaissance.mana.dynamic", "Dynamic Mana %s/%s", "涌态魔力 %s/%s");
        addPair("hud.arcane_renaissance.mana.overload", "Overloaded: %s s", "超载剩余 %s 秒");
        addPair("commands.arcane_renaissance.mana.get", "%s  |  %s  |  %s", "%s  |  %s  |  %s");
        addPair("commands.arcane_renaissance.mana.set", "Updated mana for %s. %s  |  %s", "已设置 %s 的魔力。%s  |  %s");
        addPair("commands.arcane_renaissance.mana.add", "%s gained %s mana. %s  |  %s", "%s 获得了 %s 点魔力。%s  |  %s");
        addPair("commands.arcane_renaissance.mana.deduct", "%s lost %s mana. %s  |  %s", "%s 被扣除了 %s 点魔力。%s  |  %s");
        addPair("commands.arcane_renaissance.mana.consume", "%s paid the mana cost. %s  |  %s", "%s 已支付魔力费用。%s  |  %s");
        addPair("commands.arcane_renaissance.mana.overloaded", "%s paid with mana overload. %s  |  %s",
                "%s 已通过魔力超载支付费用。%s  |  %s");
        addPair("commands.arcane_renaissance.mana.insufficient", "%s has insufficient mana.", "%s 的魔力不足。");
        addPair("commands.arcane_renaissance.mana.overload_active", "%s is already overloaded.", "%s 已处于魔力超载状态。");
        addPair("commands.arcane_renaissance.mana.invalid_payment", "%s cannot pay that mana cost.", "%s 无法支付这笔魔力费用。");
        addPair("commands.arcane_renaissance.mana.dead_player", "Wait for the player to respawn before changing mana.",
                "请等玩家复活后再调整魔力。");
    }

    private void addPair(String key, String english, String chinese) {
        add(key, locale == Locale.EN_US ? english : chinese);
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
