package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.AREntities;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageKind;
import net.aurorisla.renaissance.arcane.staff.StaffAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * Basic staff attack: a cheap projectile paid with durability instead of mana. A school rune on the
 * staff turns it into that school's missile, which then goes through school affinity and resistance.
 */
public final class StaffMissile extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Float> DATA_DAMAGE =
            SynchedEntityData.defineId(StaffMissile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> DATA_SCHOOL =
            SynchedEntityData.defineId(StaffMissile.class, EntityDataSerializers.STRING);
    private static final int MAX_LIFE_TICKS = 60;
    private static final float SPEED = 1.5F;
    // The design only fixes "a short cooldown"; the exact value is a local convention.
    public static final int COOLDOWN_TICKS = 20;

    public StaffMissile(EntityType<? extends StaffMissile> entityType, Level level) {
        super(entityType, level);
    }

    private StaffMissile(EntityType<? extends StaffMissile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter, level);
    }

    /**
     * Builds the missile from the held staff: damage from the missile attribute, school from the
     * socketed school rune when present.
     */
    public static StaffMissile create(Player player, ItemStack staff) {
        StaffMissile missile = new StaffMissile(AREntities.STAFF_MISSILE.get(), player, player.level());
        StaffAttributes attributes = staff.get(ARDataComponents.STAFF_ATTRIBUTES.get());
        missile.setMissileDamage(attributes == null ? 1.0F : (float) attributes.missile());
        missile.setSchool(staff.get(ARDataComponents.STAFF_SCHOOL.get()));
        missile.setItem(new ItemStack(Items.AMETHYST_SHARD));
        missile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, SPEED, 1.0F);
        return missile;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > MAX_LIFE_TICKS) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target != owner && this.level() instanceof ServerLevel level && target instanceof LivingEntity living) {
            ResourceLocation school = this.school();
            if (school == null) {
                living.hurt(level.damageSources().magic(), this.missileDamage());
            } else {
                SpellDamage.hurt(level, this, owner, living, school, SpellDamageKind.MAGICAL,
                        this.missileDamage() * (1.0 + affinity(owner, school)));
            }
        }
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("MissileDamage", this.missileDamage());
        compound.putString("School", this.school() == null ? "" : this.school().toString());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setMissileDamage(compound.getFloat("MissileDamage"));
        this.setSchool(ResourceLocation.tryParse(compound.getString("School")));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DAMAGE, 1.0F);
        builder.define(DATA_SCHOOL, "");
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return Items.AMETHYST_SHARD;
    }

    /**
     * School affinity of the shooter as a fraction; non-players and unknown schools give zero.
     */
    private static double affinity(@Nullable Entity owner, ResourceLocation school) {
        if (!(owner instanceof Player player)) {
            return 0.0;
        }
        DeferredHolder<Attribute, RangedAttribute> holder = ARAttributes.affinity(school);
        return holder == null ? 0.0 : player.getAttributeValue(holder) / 100.0;
    }

    public float missileDamage() {
        return this.entityData.get(DATA_DAMAGE);
    }

    public void setMissileDamage(float damage) {
        this.entityData.set(DATA_DAMAGE, damage);
    }

    @Nullable
    public ResourceLocation school() {
        return ResourceLocation.tryParse(this.entityData.get(DATA_SCHOOL));
    }

    public void setSchool(@Nullable ResourceLocation school) {
        this.entityData.set(DATA_SCHOOL, school == null ? "" : school.toString());
    }
}
