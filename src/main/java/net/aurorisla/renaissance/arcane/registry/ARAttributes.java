package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ARAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<Attribute, RangedAttribute> MAX_STABLE = register("mana.max_stable", 10.0);
    public static final DeferredHolder<Attribute, RangedAttribute> MAX_DYNAMIC = register("mana.max_dynamic", 10.0);
    public static final DeferredHolder<Attribute, RangedAttribute> STABLE_REGEN_RATE = register("mana.stable_regen_rate", 1.0);
    public static final DeferredHolder<Attribute, RangedAttribute> SPELL_POWER = registerSigned("magic.spell_power");
    public static final DeferredHolder<Attribute, RangedAttribute> MAGIC_MODIFIER = registerSigned("magic.modifier");
    public static final DeferredHolder<Attribute, RangedAttribute> MAGIC_EFFICIENCY = registerSigned("magic.efficiency");
    public static final DeferredHolder<Attribute, RangedAttribute> SPELL_RESISTANCE = registerFraction("magic.resistance");

    /**
     * One signed affinity per built-in school, keyed by the school id.
     */
    private static final Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> AFFINITIES =
            new LinkedHashMap<>();
    /**
     * One signed resistance per built-in school, keyed by the school id.
     */
    private static final Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> SCHOOL_RESISTANCES =
            new LinkedHashMap<>();

    static {
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            AFFINITIES.put(ARSpellSchools.affinityAttribute(school), registerSigned(ARSpellSchools.affinityAttribute(school).getPath()));
            SCHOOL_RESISTANCES.put(schoolResistanceAttribute(school),
                    registerFraction(schoolResistanceAttribute(school).getPath()));
        }
    }

    private ARAttributes() {
    }

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
    }

    public static Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> affinities() {
        return AFFINITIES;
    }

    /**
     * Affinity attribute for one school, or null for an unknown school id.
     */
    public static DeferredHolder<Attribute, RangedAttribute> affinity(ResourceLocation school) {
        return AFFINITIES.get(ARSpellSchools.affinityAttribute(school));
    }

    public static ResourceLocation schoolResistanceAttribute(ResourceLocation school) {
        return ResourceLocation.fromNamespaceAndPath(school.getNamespace(), "magic.resistance." + school.getPath());
    }

    /**
     * Resistance attribute for one school, or null for an unknown school id.
     */
    public static DeferredHolder<Attribute, RangedAttribute> schoolResistance(ResourceLocation school) {
        return SCHOOL_RESISTANCES.get(schoolResistanceAttribute(school));
    }

    private static DeferredHolder<Attribute, RangedAttribute> register(String path, double defaultValue) {
        return ATTRIBUTES.register(path, () -> new RangedAttribute(
                "attribute.name." + ArcaneRenaissance.MOD_ID + "." + path, defaultValue, 0.0, 1024.0));
    }

    private static DeferredHolder<Attribute, RangedAttribute> registerSigned(String path) {
        return ATTRIBUTES.register(path, () -> new RangedAttribute(
                "attribute.name." + ArcaneRenaissance.MOD_ID + "." + path, 0.0, -1024.0, 1024.0));
    }

    private static DeferredHolder<Attribute, RangedAttribute> registerFraction(String path) {
        return ATTRIBUTES.register(path, () -> new RangedAttribute(
                "attribute.name." + ArcaneRenaissance.MOD_ID + "." + path, 0.0, -1.0, 1.0));
    }

    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, MAX_STABLE);
        event.add(EntityType.PLAYER, MAX_DYNAMIC);
        event.add(EntityType.PLAYER, STABLE_REGEN_RATE);
        event.add(EntityType.PLAYER, SPELL_POWER);
        event.add(EntityType.PLAYER, MAGIC_MODIFIER);
        event.add(EntityType.PLAYER, MAGIC_EFFICIENCY);
        event.add(EntityType.PLAYER, SPELL_RESISTANCE);
        AFFINITIES.values().forEach(attribute -> event.add(EntityType.PLAYER, attribute));
        SCHOOL_RESISTANCES.values().forEach(attribute -> event.add(EntityType.PLAYER, attribute));
    }
}
