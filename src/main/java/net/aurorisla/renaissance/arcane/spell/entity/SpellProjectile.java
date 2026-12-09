package net.aurorisla.renaissance.arcane.spell.entity;

import net.aurorisla.renaissance.arcane.registry.AREntities;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.cast.CastContext;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageKind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Projectile shared by the release types that travel before resolving. The spell id travels with the
 * entity so the hit reads the same definition and behaviour the cast paid for.
 */
public final class SpellProjectile extends ThrowableItemProjectile {
    private static final EntityDataAccessor<String> DATA_SPELL =
            SynchedEntityData.defineId(SpellProjectile.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_DAMAGE =
            SynchedEntityData.defineId(SpellProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_STAGE =
            SynchedEntityData.defineId(SpellProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_KIND =
            SynchedEntityData.defineId(SpellProjectile.class, EntityDataSerializers.INT);
    private static final int MAX_LIFE_TICKS = 100;
    private static final double HOMING_SPEED = 0.6;
    private static final double HOMING_RANGE = 32.0;

    @Nullable
    private UUID homingTarget;

    public SpellProjectile(EntityType<? extends SpellProjectile> entityType, Level level) {
        super(entityType, level);
    }

    private SpellProjectile(EntityType<? extends SpellProjectile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter, level);
    }

    public static SpellProjectile create(CastContext context, Item displayItem, double damage,
                                         SpellDamageKind kind) {
        SpellProjectile projectile = new SpellProjectile(AREntities.SPELL_PROJECTILE.get(), context.caster(),
                context.level());
        projectile.setSpell(context.spellId());
        projectile.setSpellDamage((float) damage);
        projectile.setStage(context.stage().ordinal());
        projectile.setKind(kind);
        projectile.setItem(new ItemStack(displayItem));
        return projectile;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.tickCount > MAX_LIFE_TICKS) {
            this.discard();
            return;
        }
        Entity target = this.resolveHomingTarget();
        if (target != null) {
            this.setDeltaMovement(target.getEyePosition().subtract(this.position()).normalize().scale(HOMING_SPEED));
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target != owner && this.level() instanceof ServerLevel level) {
            ResourceLocation spellId = this.spellId();
            SpellDefinition definition = spellId == null ? null
                    : SpellDefinitions.get(level.registryAccess(), spellId).orElse(null);
            if (definition != null && target instanceof LivingEntity living) {
                SpellDamage.hurt(level, this, owner, living, definition, this.kind(), this.spellDamage());
                SpellBehavior behavior = ARSpellRegistries.behaviors() == null ? null
                        : ARSpellRegistries.behaviors().get(definition.behavior());
                if (behavior != null) {
                    behavior.onHit(owner, living, SpellMastery.byId(this.stage()));
                }
            }
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        this.discard();
    }

    public void setHomingTarget(@Nullable Entity target) {
        this.homingTarget = target == null ? null : target.getUUID();
    }

    @Nullable
    public ResourceLocation spellId() {
        return ResourceLocation.tryParse(this.entityData.get(DATA_SPELL));
    }

    public void setSpell(@Nullable ResourceLocation spellId) {
        this.entityData.set(DATA_SPELL, spellId == null ? "" : spellId.toString());
    }

    public float spellDamage() {
        return this.entityData.get(DATA_DAMAGE);
    }

    public void setSpellDamage(float damage) {
        this.entityData.set(DATA_DAMAGE, damage);
    }

    public int stage() {
        return this.entityData.get(DATA_STAGE);
    }

    public void setStage(int stage) {
        this.entityData.set(DATA_STAGE, stage);
    }

    public SpellDamageKind kind() {
        return SpellDamageKind.byId(this.entityData.get(DATA_KIND));
    }

    public void setKind(SpellDamageKind kind) {
        this.entityData.set(DATA_KIND, kind.ordinal());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPELL, "");
        builder.define(DATA_DAMAGE, 0.0F);
        builder.define(DATA_STAGE, 0);
        builder.define(DATA_KIND, 0);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("Spell", this.entityData.get(DATA_SPELL));
        compound.putFloat("SpellDamage", this.spellDamage());
        compound.putInt("Stage", this.stage());
        compound.putInt("Kind", this.kind().ordinal());
        if (this.homingTarget != null) {
            compound.putUUID("HomingTarget", this.homingTarget);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setSpell(ResourceLocation.tryParse(compound.getString("Spell")));
        this.setSpellDamage(compound.getFloat("SpellDamage"));
        this.setStage(compound.getInt("Stage"));
        this.setKind(SpellDamageKind.byId(compound.getInt("Kind")));
        this.homingTarget = compound.hasUUID("HomingTarget") ? compound.getUUID("HomingTarget") : null;
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Nullable
    private Entity resolveHomingTarget() {
        if (this.homingTarget == null || !(this.level() instanceof ServerLevel level)) {
            return null;
        }
        Entity target = level.getEntity(this.homingTarget);
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > HOMING_RANGE * HOMING_RANGE) {
            return null;
        }
        return target;
    }
}
