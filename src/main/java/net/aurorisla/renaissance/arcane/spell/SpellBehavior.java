package net.aurorisla.renaissance.arcane.spell;

import net.aurorisla.renaissance.arcane.spell.cast.CastContext;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageKind;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Set;

/**
 * Java behaviour of one spell. Data only points at the registered id; the behaviour owns timing and
 * mastery-dependent parameters.
 */
public interface SpellBehavior {
    Set<SpellReleaseType> supportedReleaseTypes();

    default boolean supports(SpellReleaseType type) {
        return this.supportedReleaseTypes().contains(type);
    }

    /**
     * Starts the release on the server thread. Immediate effects resolve here; delayed effects create
     * the entity that resolves them later.
     */
    void release(CastContext context);

    /**
     * Damage category of this spell's hit. Magical damage bypasses armour.
     */
    default SpellDamageKind damageKind() {
        return SpellDamageKind.MAGICAL;
    }

    /**
     * Applies on-hit effects. Delayed effects look the behaviour up again from the synced spell id.
     */
    default void onHit(@Nullable Entity caster, LivingEntity target, SpellMastery stage) {
    }
}
