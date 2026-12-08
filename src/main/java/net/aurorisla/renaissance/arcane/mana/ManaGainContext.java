package net.aurorisla.renaissance.arcane.mana;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public record ManaGainContext(Source source, @Nullable LivingEntity target, @Nullable DamageSource damageSource) {
    public enum Source {
        NATURAL_REGEN,
        MELEE_HIT,
        DAMAGE_TAKEN,
        EXTERNAL
    }
}
