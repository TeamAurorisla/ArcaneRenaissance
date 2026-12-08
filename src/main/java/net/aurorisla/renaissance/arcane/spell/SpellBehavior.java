package net.aurorisla.renaissance.arcane.spell;

import java.util.Set;

/**
 * Java behaviour of one spell. Data only points at the registered id; the behaviour owns timing and
 * mastery-dependent parameters. Casting execution is delivered with the R2 casting session.
 */
public interface SpellBehavior {
    Set<SpellReleaseType> supportedReleaseTypes();

    default boolean supports(SpellReleaseType type) {
        return this.supportedReleaseTypes().contains(type);
    }
}
