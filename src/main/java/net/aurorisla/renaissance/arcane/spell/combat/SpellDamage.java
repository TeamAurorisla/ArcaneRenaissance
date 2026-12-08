package net.aurorisla.renaissance.arcane.spell.combat;

import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

/**
 * Caster-side multipliers and target-side resistance for spell damage. Momentum is applied by the
 * caller because it is captured before the cast clears it.
 */
public final class SpellDamage {
    private SpellDamage() {
    }

    /**
     * Affinity, magic modifier and spell power multipliers from the casting player.
     */
    public static double casterMultiplier(ServerPlayer caster, SpellDefinition definition) {
        double affinity = 0.0;
        DeferredHolder<Attribute, RangedAttribute> affinityAttribute = ARAttributes.affinity(definition.school());
        if (affinityAttribute != null) {
            affinity = caster.getAttributeValue(affinityAttribute) / 100.0;
        }
        double magic = caster.getAttributeValue(ARAttributes.MAGIC_MODIFIER) / 100.0;
        double power = caster.getAttributeValue(ARAttributes.SPELL_POWER) / 100.0;
        return Math.max(0.0, 1.0 + affinity + magic)
                * Math.max(0.0, 1.0 + power * definition.strengthScale());
    }

    /**
     * Applies generic and school resistance, then hurts the target with the matching damage type.
     */
    public static boolean hurt(ServerLevel level, @Nullable Entity direct, @Nullable Entity owner,
                               LivingEntity target, SpellDefinition definition, SpellDamageKind kind,
                               double damage) {
        return hurt(level, direct, owner, target, definition.school(), kind, damage);
    }

    /**
     * School-only variant used by staff missiles, which carry no spell definition.
     */
    public static boolean hurt(ServerLevel level, @Nullable Entity direct, @Nullable Entity owner,
                               LivingEntity target, ResourceLocation school, SpellDamageKind kind,
                               double damage) {
        if (damage <= 0.0) {
            return false;
        }
        double finalDamage = damage * resistanceMultiplier(target, school);
        if (finalDamage <= 0.0) {
            return false;
        }
        Holder<DamageType> type = SpellDamageTypes.holder(level.registryAccess(), school, kind);
        DamageSource source = new DamageSource(type, direct, owner == null ? direct : owner);
        return target.hurt(source, (float) finalDamage);
    }

    /**
     * Generic and school resistance multiply. Non-players have no resistance attributes.
     */
    public static double resistanceMultiplier(LivingEntity target, ResourceLocation school) {
        if (!(target instanceof Player player)) {
            return 1.0;
        }
        double general = player.getAttributeValue(ARAttributes.SPELL_RESISTANCE);
        double schoolValue = 0.0;
        DeferredHolder<Attribute, RangedAttribute> schoolAttribute = ARAttributes.schoolResistance(school);
        if (schoolAttribute != null) {
            schoolValue = player.getAttributeValue(schoolAttribute);
        }
        return Math.max(0.0, (1.0 - general) * (1.0 - schoolValue));
    }
}
