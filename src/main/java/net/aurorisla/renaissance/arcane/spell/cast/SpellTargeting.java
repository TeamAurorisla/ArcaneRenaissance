package net.aurorisla.renaissance.arcane.spell.cast;

import com.iafenvoy.saturn.util.formula.FormulaContext;
import net.aurorisla.renaissance.arcane.spell.SpellRelease;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

/**
 * Evaluates the Saturn target selector declared by a spell release.
 */
public final class SpellTargeting {
    private SpellTargeting() {
    }

    public static Optional<Entity> select(ServerPlayer caster, SpellRelease release) {
        return release.targetSelector()
                .flatMap(selector -> selector.select(caster, FormulaContext.of(caster)).findFirst());
    }
}
