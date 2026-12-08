package net.aurorisla.renaissance.arcane.spell.combat;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DeathMessageType;

/**
 * Datapack damage types: one physical and one magical type per school. Magical types bypass armour
 * through a damage type tag; neither type is a projectile.
 */
public final class SpellDamageTypes {
    private SpellDamageTypes() {
    }

    public static ResourceKey<DamageType> key(ResourceLocation school, SpellDamageKind kind) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(
                school.getNamespace(), "spell_" + school.getPath() + "_" + kind.id()));
    }

    public static Holder<DamageType> holder(HolderLookup.Provider registries, ResourceLocation school,
                                            SpellDamageKind kind) {
        return registries.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key(school, kind));
    }

    public static void bootstrap(BootstrapContext<DamageType> context) {
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            for (SpellDamageKind kind : SpellDamageKind.values()) {
                context.register(key(school, kind), new DamageType(messageId(kind),
                        DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F, DamageEffects.HURT,
                        DeathMessageType.DEFAULT));
            }
        }
    }

    private static String messageId(SpellDamageKind kind) {
        return ArcaneRenaissance.MOD_ID + ".spell_" + kind.id();
    }
}
