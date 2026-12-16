package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spell.entity.SpellProjectile;
import net.aurorisla.renaissance.arcane.spell.entity.StoneGuardian;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.IronGolem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ARSpellEntities {
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ArcaneRenaissance.MOD_ID);
    public static final Supplier<EntityType<SpellProjectile>> PROJECTILE = TYPES.register("spell_projectile",
            () -> EntityType.Builder.<SpellProjectile>of(SpellProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).noSave().noSummon().updateInterval(1).build("spell_projectile"));
    public static final Supplier<EntityType<StoneGuardian>> GUARDIAN = TYPES.register("stone_guardian",
            () -> EntityType.Builder.<StoneGuardian>of(StoneGuardian::new, MobCategory.MISC)
                    .sized(1.4F, 2.7F).noSave().noSummon().build("stone_guardian"));

    private ARSpellEntities() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(ARSpellEntities::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GUARDIAN.get(), IronGolem.createAttributes().build());
    }
}
