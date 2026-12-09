package net.aurorisla.renaissance.arcane.spell.behavior;

import com.iafenvoy.saturn.util.formula.FormulaContext;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.CastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.spell.effect.BurnAction;
import net.aurorisla.renaissance.arcane.spell.entity.SpellProjectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Set;

/**
 * Blaze fireball. Damage and burn chance follow the mastery stage; the projectile homes on the
 * selector target and falls back to a straight shot when no target is available.
 */
public final class FireballBehavior implements SpellBehavior {
    private static final Set<SpellReleaseType> RELEASES = Set.of(SpellReleaseType.PROJECTILE, SpellReleaseType.HOMING);
    // 初识 → 谐律. The explosion box stays 2x2x2 and never scales with modifiers.
    private static final double[] DAMAGE = {16.0, 20.0, 24.0, 32.0, 40.0};
    private static final double[] BURN_CHANCE = {0.2, 0.4, 0.6, 0.8, 1.0};
    private static final int BURN_TICKS = 120;
    private static final double EXPLOSION_RADIUS = 1.0;
    private static final double VELOCITY = 1.5;
    private static final BurnAction BURN = new BurnAction(1.0, BURN_TICKS);

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return RELEASES;
    }

    @Override
    public void release(CastContext context) {
        Optional<Entity> target = SpellTargeting.select(context.caster(), context.release());
        double damage = baseDamage(context.stage())
                * SpellDamage.casterMultiplier(context.caster(), context.definition())
                * context.momentumMultiplier();
        SpellProjectile projectile = SpellProjectile.create(context, Items.FIRE_CHARGE, damage, this.damageKind());
        target.ifPresent(projectile::setHomingTarget);
        Vec3 direction = target.map(entity -> entity.getEyePosition().subtract(context.caster().getEyePosition()))
                .orElseGet(() -> context.caster().getLookAngle());
        projectile.shoot(direction.x, direction.y, direction.z, (float) VELOCITY, 0.0F);
        context.level().addFreshEntity(projectile);
    }

    @Override
    public void onHit(@Nullable Entity caster, LivingEntity target, SpellMastery stage) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        double chance = burnChance(stage);
        this.burn(caster, target, chance);
        AABB area = target.getBoundingBox().inflate(EXPLOSION_RADIUS);
        for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (nearby == target || nearby == caster || (caster != null && nearby.isAlliedTo(caster))) {
                continue;
            }
            this.burn(caster, nearby, chance);
        }
    }

    private void burn(@Nullable Entity caster, LivingEntity target, double chance) {
        if (target.level().random.nextDouble() >= chance) {
            return;
        }
        BURN.execute(caster == null ? target : caster, target, FormulaContext.of(target));
    }

    private static double baseDamage(SpellMastery stage) {
        return DAMAGE[Math.clamp(stage.ordinal(), 0, DAMAGE.length - 1)];
    }

    private static double burnChance(SpellMastery stage) {
        return BURN_CHANCE[Math.clamp(stage.ordinal(), 0, BURN_CHANCE.length - 1)];
    }
}
