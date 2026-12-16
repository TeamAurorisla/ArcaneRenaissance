package net.aurorisla.renaissance.arcane.spell.behavior;

import com.iafenvoy.saturn.data.action.builtin.entity.ApplyEffectAction;
import com.iafenvoy.saturn.data.action.builtin.entity.HealAction;
import com.iafenvoy.saturn.data.condition.builtin.entity.HealthCondition;
import com.iafenvoy.saturn.data.timeline.TimelineEntry;
import com.iafenvoy.saturn.data.timeline.TimelineRunner;
import com.iafenvoy.saturn.data.timeline.builtin.ActionEntry;
import com.iafenvoy.saturn.data.timeline.builtin.BranchEntry;
import com.iafenvoy.saturn.data.timeline.builtin.IdleEntry;
import com.iafenvoy.saturn.util.formula.FormulaContext;
import com.iafenvoy.saturn.util.formula.number.Constant;
import com.iafenvoy.saturn.util.math.CompareOperation;
import com.iafenvoy.saturn.util.math.Comparison;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

public final class AfterglowBehavior implements SpellBehavior {
    private static final HealAction HEAL = new HealAction(new Constant(3));
    // First tick is the tick after release. Above ten health, skip the shield and go straight to healing.
    private static final List<TimelineEntry> ECHO = List.of(
            new IdleEntry(new Constant(20)),
            new BranchEntry(new HealthCondition(new Comparison(CompareOperation.LESS_THAN_OR_EQUAL, 10)),
                    OptionalInt.empty(), OptionalInt.of(3)),
            new ActionEntry(new ApplyEffectAction(MobEffects.ABSORPTION, new Constant(100), new Constant(0))),
            new ActionEntry(HEAL));

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return Set.of(SpellReleaseType.SELF);
    }

    @Override
    public boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast) {
        HEAL.execute(player, FormulaContext.of(player));
        player.serverLevel().sendParticles(ParticleTypes.HEART, player.getX(), player.getEyeY(), player.getZ(),
                5, 0.3, 0.3, 0.3, 0);
        CastingSession.of(player).effects().start(new TimelineRunner(ECHO));
        return true;
    }
}
