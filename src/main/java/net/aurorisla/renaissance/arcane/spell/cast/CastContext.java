package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.SpellRelease;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * One confirmed cast on the server thread: the definition, the stage that was paid for, the caster
 * and the momentum multiplier captured before the cast cleared momentum.
 */
public record CastContext(ServerLevel level, ServerPlayer caster, ResourceLocation spellId,
                          SpellDefinition definition, SpellMastery stage, double momentumMultiplier) {
    public double strength() {
        return this.definition.strengthScaleFor(this.stage);
    }

    public SpellRelease release() {
        return this.definition.releaseFor(this.stage);
    }
}
