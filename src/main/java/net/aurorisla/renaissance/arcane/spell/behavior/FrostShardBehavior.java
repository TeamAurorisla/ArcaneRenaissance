package net.aurorisla.renaissance.arcane.spell.behavior;

import java.util.Set;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;

/** R1 sample behaviour used by the second sample spell. */
public final class FrostShardBehavior implements SpellBehavior {
    private static final Set<SpellReleaseType> RELEASES = Set.of(SpellReleaseType.PROJECTILE);

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return RELEASES;
    }
}
