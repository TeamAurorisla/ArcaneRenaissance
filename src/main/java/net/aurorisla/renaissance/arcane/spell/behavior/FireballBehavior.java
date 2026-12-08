package net.aurorisla.renaissance.arcane.spell.behavior;

import java.util.Set;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;

/** Blaze fireball. Execution lands with the casting session; R1 only declares its release contract. */
public final class FireballBehavior implements SpellBehavior {
    private static final Set<SpellReleaseType> RELEASES = Set.of(SpellReleaseType.PROJECTILE, SpellReleaseType.HOMING);

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return RELEASES;
    }
}
