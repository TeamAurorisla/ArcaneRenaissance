package net.aurorisla.renaissance.arcane.spell.behavior;

import com.iafenvoy.saturn.data.context.action.BiEntityActionContext;
import com.iafenvoy.saturn.util.formula.FormulaContext;
import com.iafenvoy.saturn.util.math.Shape;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.aurorisla.renaissance.arcane.spell.effect.BurnAction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public record EmberSealBehavior(int pulses) implements SpellBehavior {
    private static final BurnAction BURN = new BurnAction(1, 60);
    private static final double RADIUS = 3;

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return Set.of(SpellReleaseType.SUMMON);
    }

    @Override
    public boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast) {
        Vec3 center = target.position();
        var world = player.serverLevel();
        for (int i = 0; i < 40; i++) {
            double angle = Math.PI * i / 20;
            world.sendParticles(ParticleTypes.FLAME, center.x + RADIUS * Math.cos(angle), center.y + 0.1,
                    center.z + RADIUS * Math.sin(angle), 1, 0, 0, 0, 0);
        }
        var damage = cast.magical(5);
        for (int pulse = 1; pulse <= pulses; pulse++) {
            CastingSession.of(player).effects().after(player, pulse * 20, () -> {
                if (player.level() != world || world.getChunkSource().getChunkNow(
                        SectionPos.blockToSectionCoord(center.x), SectionPos.blockToSectionCoord(center.z)) == null) {
                    return;
                }
                world.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.2, center.z, 36, 1, 0.2, 1, 0);
                for (var entity : Shape.SPHERE.entities(world, center, RADIUS)) {
                    if (entity instanceof LivingEntity living && SpellTargeting.hostile(player, living)
                            && damage.hit(player, player, living)) {
                        BURN.execute(new BiEntityActionContext(player, living, FormulaContext.of(player), center));
                    }
                }
            });
        }
        return true;
    }
}
