package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.behavior.FireballBehavior;
import net.aurorisla.renaissance.arcane.spell.behavior.FrostShardBehavior;
import net.aurorisla.renaissance.arcane.spell.behavior.SampleBehavior;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Locale;

public final class ARSpellBehaviors {
    public static final ResourceLocation FIREBALL = ARSpellRegistries.id("fireball");
    public static final ResourceLocation FROST_SHARD = ARSpellRegistries.id("frost_shard");

    private ARSpellBehaviors() {
    }

    static void register(RegisterEvent.RegisterHelper<SpellBehavior> helper) {
        helper.register(FIREBALL, new FireballBehavior());
        helper.register(FROST_SHARD, new FrostShardBehavior());
        for (SampleBehavior behavior : SampleBehavior.values()) {
            helper.register(ARSpellRegistries.id(behavior.name().toLowerCase(Locale.ROOT)), behavior);
        }
    }
}
