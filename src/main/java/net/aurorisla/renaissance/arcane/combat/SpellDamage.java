package net.aurorisla.renaissance.arcane.combat;

import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** A single hit, resolved at release even when delivered by a projectile or delayed effect. */
public record SpellDamage(Kind kind, ResourceLocation aspect, float amount) {
    public enum Kind {
        PHYSICAL("physical"), MAGICAL("magical");

        private final String suffix;

        Kind(String suffix) {
            this.suffix = suffix;
        }

        public ResourceKey<DamageType> key(ResourceLocation aspect) {
            return ResourceKey.create(Registries.DAMAGE_TYPE, aspect.withPath("spell_" + aspect.getPath() + "_" + suffix));
        }
    }

    public boolean hit(ServerPlayer caster, Entity direct, LivingEntity target) {
        var holder = caster.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(kind.key(aspect));
        double resisted = amount * ARAttributes.resistanceMultiplier(target, aspect);
        return resisted > 0 && holder.isPresent()
                && target.hurt(new DamageSource(holder.get(), direct, caster), (float) Math.min(Float.MAX_VALUE, resisted));
    }
}
