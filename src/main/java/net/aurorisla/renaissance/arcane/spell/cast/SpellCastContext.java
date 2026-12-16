package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record SpellCastContext(ResourceLocation id, ResourceLocation school, Origin origin,
                               SpellParameters parameters, int momentum, double damageMultiplier) {
    public enum Origin { NORMAL, DEMONSTRATION, CARD }

    static SpellCastContext snapshot(ServerPlayer player, ResourceLocation id, SpellDefinition definition,
                                     Origin origin, SpellParameters parameters, int momentum) {
        double multiplier = 1;
        if (origin != Origin.CARD) {
            var affinity = ARAttributes.affinities().get(definition.school());
            double bonus = affinity == null ? 0 : player.getAttributeValue(affinity);
            double strength = player.getAttributeValue(ARAttributes.SPELL_STRENGTH);
            multiplier = Math.max(0, 1 + bonus) * Math.max(0, 1 + strength * parameters.strengthScale());
            if (origin == Origin.NORMAL && definition.rarity() == SpellRarity.EPIC) {
                multiplier *= 1 + Momentum.bonus(momentum);
            }
        }
        return new SpellCastContext(id, definition.school(), origin, parameters, momentum, multiplier);
    }

    public SpellDamage magical(float base) {
        return damage(SpellDamage.Kind.MAGICAL, base);
    }

    public SpellDamage physical(float base) {
        return damage(SpellDamage.Kind.PHYSICAL, base);
    }

    private SpellDamage damage(SpellDamage.Kind kind, float base) {
        return new SpellDamage(kind.key(school), (float) Math.min(Float.MAX_VALUE, base * damageMultiplier));
    }
}
