package net.aurorisla.renaissance.arcane.spell.behavior;

import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.CastContext;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.spell.entity.SpellProjectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Projectile sample spell used to verify the release pipeline. Damage only; the frost attribute
 * design has not fixed an on-hit effect yet.
 */
public final class FrostShardBehavior implements SpellBehavior {
    private static final Set<SpellReleaseType> RELEASES = Set.of(SpellReleaseType.PROJECTILE);
    private static final double BASE_DAMAGE = 2.5;
    private static final double VELOCITY = 1.2;

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return RELEASES;
    }

    @Override
    public void release(CastContext context) {
        double damage = BASE_DAMAGE * SpellDamage.casterMultiplier(context.caster(), context.definition())
                * context.momentumMultiplier();
        SpellProjectile projectile = SpellProjectile.create(context, Items.SNOWBALL, damage, this.damageKind());
        Vec3 look = context.caster().getLookAngle();
        projectile.shoot(look.x, look.y, look.z, (float) VELOCITY, 0.5F);
        context.level().addFreshEntity(projectile);
    }
}
