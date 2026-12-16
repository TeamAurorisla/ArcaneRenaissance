package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public record SpellCastContext(ResourceLocation id, ResourceLocation aspect, Origin origin,
                               SpellParameters parameters, int momentum, double damageMultiplier, double momentumBonus) {
    public enum Origin { NORMAL, DEMONSTRATION, CARD }

    static SpellCastContext snapshot(ServerPlayer player, ResourceLocation id, SpellDefinition definition,
                                     Origin origin, SpellParameters parameters, int momentum) {
        double multiplier = 1;
        double momentumBonus = 0;
        if (origin != Origin.CARD) {
            var affinity = ARAttributes.affinities().get(definition.aspect());
            double bonus = affinity == null ? 0 : player.getAttributeValue(affinity);
            double strength = player.getAttributeValue(ARAttributes.SPELL_STRENGTH);
            multiplier = Math.max(0, 1 + bonus + player.getAttributeValue(ARAttributes.MAGIC_MODIFIER))
                    * Math.max(0, 1 + strength * parameters.strengthScale());
            if (origin == Origin.NORMAL && definition.rarity() == SpellRarity.EPIC) {
                momentumBonus = Momentum.bonus(momentum);
            }
        }
        return new SpellCastContext(id, definition.aspect(), origin, parameters, momentum, multiplier, momentumBonus);
    }

    public static double manaCost(Player player, double base) {
        double efficiency = player.getAttributeValue(ARAttributes.MAGIC_EFFICIENCY);
        return efficiency >= 0 ? base / (1 + efficiency) : base * (1 - efficiency);
    }

    public SpellDamage magical(float base) {
        return damage(SpellDamage.Kind.MAGICAL, base, 0);
    }

    public SpellDamage physical(float base) {
        return damage(SpellDamage.Kind.PHYSICAL, base, 0);
    }

    public SpellDamage damage(SpellDamage.Kind kind, float base, double otherBonus) {
        double amount = base * damageMultiplier * Math.max(0, 1 + momentumBonus + otherBonus);
        return new SpellDamage(kind, aspect, (float) Math.min(Float.MAX_VALUE, amount));
    }
}
