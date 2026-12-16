package net.aurorisla.renaissance.arcane.spell.behavior;

import net.aurorisla.renaissance.arcane.registry.ARSpellEntities;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellReleaseType;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.aurorisla.renaissance.arcane.spell.entity.SpellProjectile;
import net.aurorisla.renaissance.arcane.spell.entity.StoneGuardian;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public enum SampleBehavior implements SpellBehavior {
    FLAME_WAVE(SpellReleaseType.AREA),
    FROST_ARMOR(SpellReleaseType.SELF),
    LIGHTNING(SpellReleaseType.TARGETED, SpellReleaseType.SUMMON),
    GALE(SpellReleaseType.SELF),
    ROCK_SHOT(SpellReleaseType.PROJECTILE),
    STONE_GUARDIAN(SpellReleaseType.SUMMON),
    HEAL(SpellReleaseType.SELF),
    SANCTUARY(SpellReleaseType.AREA);

    private final Set<SpellReleaseType> types;

    SampleBehavior(SpellReleaseType... types) {
        this.types = Set.of(types);
    }

    @Override
    public Set<SpellReleaseType> supportedReleaseTypes() {
        return types;
    }

    @Override
    public boolean canRelease(ServerPlayer player, SpellTargeting target) {
        if (this != STONE_GUARDIAN) {
            return true;
        }
        Vec3 pos = target.position();
        AABB bounds = ARSpellEntities.GUARDIAN.get().getDimensions().makeBoundingBox(pos);
        BlockPos floor = BlockPos.containing(pos.add(0, -0.01, 0));
        return player.level().getWorldBorder().isWithinBounds(bounds)
                && player.level().getBlockState(floor).isFaceSturdy(player.level(), floor, Direction.UP)
                && player.level().noCollision(bounds) && player.level().getEntitiesOfClass(LivingEntity.class, bounds).isEmpty()
                && !player.getBoundingBox().intersects(bounds);
    }

    @Override
    public boolean release(ServerPlayer player, SpellTargeting target, SpellCastContext cast) {
        var world = player.serverLevel();
        Vec3 pos = target.position();
        switch (this) {
            case ROCK_SHOT -> {
                return SpellProjectile.launch(player, target, SpellProjectile.Kind.ROCK, cast.physical(4));
            }
            case FROST_ARMOR -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
            case GALE -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));
            case HEAL -> player.heal(6);
            case STONE_GUARDIAN -> {
                StoneGuardian guardian = new StoneGuardian(ARSpellEntities.GUARDIAN.get(), world);
                guardian.setPos(pos);
                return world.addFreshEntity(guardian);
            }
            case LIGHTNING -> {
                LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, world);
                bolt.setVisualOnly(true);
                bolt.setPos(pos);
                world.addFreshEntity(bolt);
                for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(pos, 4, 4, 4))) {
                    if (entity.distanceToSqr(pos) <= 4 && SpellTargeting.hostile(player, entity)) {
                        cast.magical(6).hit(player, player, entity);
                    }
                }
            }
            case FLAME_WAVE, SANCTUARY -> {
                for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4))) {
                    if (entity.distanceToSqr(player) > 16 || !entity.isAlive()) {
                        continue;
                    }
                    if (this == FLAME_WAVE && SpellTargeting.hostile(player, entity)) {
                        if (cast.magical(4).hit(player, player, entity)) {
                            entity.igniteForSeconds(2);
                        }
                    } else if (this == SANCTUARY && (entity == player || player.isAlliedTo(entity)
                            || entity instanceof Player ally && !player.canHarmPlayer(ally))) {
                        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 0));
                    }
                }
                for (int i = 0; i < 32; i++) {
                    double angle = i * Math.PI / 16;
                    world.sendParticles(this == FLAME_WAVE ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                            pos.x + 4 * Math.cos(angle), pos.y + 0.2, pos.z + 4 * Math.sin(angle), 1, 0, 0, 0, 0);
                }
            }
        }
        return true;
    }
}
