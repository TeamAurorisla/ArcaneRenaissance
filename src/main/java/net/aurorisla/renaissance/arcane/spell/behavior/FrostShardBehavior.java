package net.aurorisla.renaissance.arcane.spell.behavior;

import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.aurorisla.renaissance.arcane.spell.entity.SpellProjectile;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

/**
 * FrostShard projectile behaviour.
 */
public final class FrostShardBehavior implements SpellBehavior {
    private static final Set<SpellReleaseType> RELEASES = Set.of(SpellReleaseType.PROJECTILE);

    @Override
    public boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast) {
        return SpellProjectile.launch(player, target, SpellProjectile.Kind.FROST, cast.magical(4));
    }

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return RELEASES;
    }
}
