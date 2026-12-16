package net.aurorisla.renaissance.arcane.spell.behavior;

import com.iafenvoy.saturn.data.ability.target.ConeTargetSelector;
import com.iafenvoy.saturn.data.ability.target.TargetOrder;
import com.iafenvoy.saturn.data.action.builtin.entity.ApplyEffectAction;
import com.iafenvoy.saturn.util.formula.FormulaContext;
import com.iafenvoy.saturn.util.formula.number.Constant;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Set;

public final class FrostFanBehavior implements SpellBehavior {
    private static final ConeTargetSelector CONE = new ConeTargetSelector(new Constant(8), new Constant(35),
            false, 0, TargetOrder.NEAREST);
    private static final ApplyEffectAction SLOW = new ApplyEffectAction(MobEffects.MOVEMENT_SLOWDOWN,
            new Constant(80), new Constant(2));

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return Set.of(SpellReleaseType.AREA);
    }

    @Override
    public boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast) {
        var world = player.serverLevel();
        var formula = FormulaContext.of(player);
        for (int degrees = -35; degrees <= 35; degrees += 5) {
            Vec3 direction = Vec3.directionFromRotation(player.getXRot(), player.getYRot() + degrees);
            world.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getEyeY(), player.getZ(),
                    0, direction.x, direction.y, direction.z, 0.65);
        }
        // Saturn's unlimited mode returns unsorted candidates. Cap only after eligibility checks.
        CONE.select(player, formula).filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast)
                .filter(entity -> SpellTargeting.hostile(player, entity) && player.hasLineOfSight(entity))
                .sorted(Comparator.<LivingEntity>comparingDouble(player::distanceToSqr).thenComparingInt(LivingEntity::getId))
                .limit(3).forEach(entity -> {
                    SLOW.execute(entity, formula);
                    world.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY(0.5), entity.getZ(),
                            24, 0.4, 0.5, 0.4, 0.04);
                });
        return true;
    }
}
