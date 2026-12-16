package net.aurorisla.renaissance.arcane.spell.cast;

import com.iafenvoy.saturn.data.timeline.TimelineRunner;
import com.iafenvoy.saturn.util.dispatcher.TickDispatcher;
import com.iafenvoy.saturn.util.formula.FormulaContext;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/** Already paid effects outlive the selected item, but never the player or dimension. */
public final class SpellEffects {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final List<TimelineRunner> timelines = new ArrayList<>();
    private final TickDispatcher<Long> delays = new TickDispatcher<>(0, 0);
    private long sequence;

    public void start(TimelineRunner timeline) {
        timelines.add(timeline);
    }

    public void after(ServerPlayer player, int ticks, Runnable action) {
        delays.advanceTo(player.level().getGameTime());
        delays.scheduleOnce(++sequence, ticks, action);
    }

    public void tick(ServerPlayer player) {
        long now = player.level().getGameTime();
        if (delays.size() > 0) {
            delays.tick(now).failures().forEach(failure ->
                    LOGGER.error("Delayed spell failed", failure.exception()));
        }
        if (!timelines.isEmpty()) {
            var formula = FormulaContext.of(player);
            timelines.removeIf(run -> {
                try {
                    var status = run.tick(player, formula, now, 1, 8);
                    if (status == TimelineRunner.Status.FAILED) {
                        LOGGER.warn("Spell timeline failed for {}", player.getUUID());
                    }
                    return status != TimelineRunner.Status.RUNNING;
                } catch (RuntimeException error) {
                    LOGGER.error("Spell timeline failed", error);
                    return true;
                }
            });
        }
    }
}
