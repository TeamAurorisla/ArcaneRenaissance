package net.aurorisla.renaissance.arcane.spell.effect;

import com.iafenvoy.saturn.data.action.BiEntityAction;
import com.iafenvoy.saturn.data.context.action.BiEntityActionContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

/**
 * Applies the blaze school's burn attribute. Existing burn keeps the longer remaining duration.
 */
public record BurnAction(double chance, int durationTicks) implements BiEntityAction {
    public static final MapCodec<BurnAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.doubleRange(0.0, 1.0).fieldOf("chance").forGetter(BurnAction::chance),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("duration_ticks").forGetter(BurnAction::durationTicks)
    ).apply(instance, BurnAction::new));

    @Override
    public @NotNull MapCodec<BurnAction> codec() {
        return CODEC;
    }

    @Override
    public void execute(BiEntityActionContext context) {
        Entity target = context.target();
        if (!(target.level() instanceof ServerLevel level) || level.random.nextDouble() >= this.chance) {
            return;
        }
        target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), this.durationTicks));
    }
}
