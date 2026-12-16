package net.aurorisla.renaissance.arcane.spell.entity;

import com.iafenvoy.saturn.data.context.action.BiEntityActionContext;
import com.iafenvoy.saturn.util.formula.FormulaContext;
import net.aurorisla.renaissance.arcane.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.registry.ARSpellEntities;
import net.aurorisla.renaissance.arcane.spell.cast.SpellTargeting;
import net.aurorisla.renaissance.arcane.spell.effect.BurnAction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class SpellProjectile extends ThrowableItemProjectile {
    public enum Kind { FIRE, FROST, ROCK }

    private Kind kind;
    private LivingEntity tracking;
    private SpellDamage damage;

    public SpellProjectile(EntityType<? extends SpellProjectile> type, Level level) {
        super(type, level);
    }

    public static boolean launch(ServerPlayer caster, SpellTargeting target, Kind kind, SpellDamage damage) {
        var shot = new SpellProjectile(ARSpellEntities.PROJECTILE.get(), caster.level());
        shot.kind = kind;
        shot.damage = damage;
        shot.tracking = target.entity().orElse(null);
        shot.setOwner(caster);
        shot.setPos(caster.getEyePosition().add(0, -0.1, 0));
        shot.setItem(new ItemStack(switch (kind) {
            case FIRE -> Items.FIRE_CHARGE;
            case FROST -> Items.PRISMARINE_SHARD;
            case ROCK -> Items.COBBLESTONE;
        }));
        shot.setDeltaMovement(caster.getLookAngle().scale(1.15));
        return caster.level().addFreshEntity(shot);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.012;
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            if (tickCount >= 60 || !(getOwner() instanceof ServerPlayer caster) || !caster.isAlive()) {
                discard();
                return;
            }
            if (tracking != null && !SpellTargeting.hostile(caster, tracking)) {
                tracking = null;
            }
            if (tracking != null) {
                Vec3 direction = tracking.getBoundingBox().getCenter().subtract(position()).normalize();
                setDeltaMovement(getDeltaMovement().lerp(direction.scale(1.15), 0.32));
            }
        }
        super.tick();
        if (level().isClientSide) {
            level().addParticle(getItem().is(Items.FIRE_CHARGE) ? ParticleTypes.FLAME
                    : getItem().is(Items.COBBLESTONE) ? ParticleTypes.CRIT : ParticleTypes.SNOWFLAKE,
                    getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof LivingEntity target && getOwner() instanceof ServerPlayer caster
                && SpellTargeting.hostile(caster, target) && super.canHitEntity(entity);
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel world)) {
            return;
        }
        if (hit instanceof EntityHitResult collision && collision.getEntity() instanceof LivingEntity target
                && getOwner() instanceof ServerPlayer caster && SpellTargeting.hostile(caster, target)
                && damage != null && damage.hit(caster, this, target)) {
            switch (kind) {
                case FIRE -> new BurnAction(1, 60).execute(new BiEntityActionContext(caster, target, FormulaContext.of(caster)));
                case FROST -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                case ROCK -> target.knockback(1.2, -getDeltaMovement().x, -getDeltaMovement().z);
            }
        }
        Vec3 point = hit.getLocation();
        world.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 10, 0.15, 0.15, 0.15, 0.05);
        discard();
    }
}
