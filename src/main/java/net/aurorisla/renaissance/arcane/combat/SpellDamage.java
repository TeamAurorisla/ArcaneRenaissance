package net.aurorisla.renaissance.arcane.combat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** A single hit, resolved at release even when delivered by a projectile or delayed effect. */
public record SpellDamage(ResourceKey<DamageType> type, float amount) {
    public enum Kind {
        PHYSICAL("physical"), MAGICAL("magical");

        private final String suffix;

        Kind(String suffix) {
            this.suffix = suffix;
        }

        public ResourceKey<DamageType> key(ResourceLocation school) {
            return ResourceKey.create(Registries.DAMAGE_TYPE, school.withPath("spell_" + school.getPath() + "_" + suffix));
        }
    }

    public boolean hit(ServerPlayer caster, Entity direct, LivingEntity target) {
        var holder = caster.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(type);
        return amount > 0 && holder.isPresent()
                && target.hurt(new DamageSource(holder.get(), direct, caster), amount);
    }
}
