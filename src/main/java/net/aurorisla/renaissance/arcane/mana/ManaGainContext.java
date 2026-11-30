package net.aurorisla.renaissance.arcane.mana;

import javax.annotation.Nullable;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public record ManaGainContext(Source source, @Nullable LivingEntity target, @Nullable DamageSource damageSource) {
    public enum Source {
        NATURAL_REGEN,
        MELEE_HIT,
        EXTERNAL
    }
}
