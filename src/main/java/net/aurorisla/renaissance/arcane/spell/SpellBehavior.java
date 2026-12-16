package net.aurorisla.renaissance.arcane.spell;

import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

/**
 * Java behaviour of one spell. Data only points at the registered id; the behaviour owns timing and
 * mastery-dependent parameters.
 */
public interface SpellBehavior {
    Set<SpellReleaseType> supportedReleaseTypes();

    default boolean canRelease(ServerPlayer player, SpellTargeting target) {
        return true;
    }

    /** True when the effect started, including a projectile that may later miss. */
    boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast);

    default boolean supports(SpellReleaseType type) {
        Set<SpellReleaseType> types = supportedReleaseTypes();
        return types.contains(type) && types.contains(type.fallback());
    }
}
