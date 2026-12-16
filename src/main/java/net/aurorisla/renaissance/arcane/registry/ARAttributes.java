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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ARAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<Attribute, RangedAttribute> MAX_STABLE = register("mana.max_stable", 10.0);
    public static final DeferredHolder<Attribute, RangedAttribute> MAX_DYNAMIC = register("mana.max_dynamic", 10.0);
    public static final DeferredHolder<Attribute, RangedAttribute> STABLE_REGEN_RATE = register("mana.stable_regen_rate", 1.0);

    public static final DeferredHolder<Attribute, RangedAttribute> SPELL_STRENGTH = registerSigned("spell_strength");

    /**
     * One signed affinity per built-in school, keyed by the school id.
     */
    private static final Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> AFFINITIES;

    static {
        Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> attributes = new LinkedHashMap<>();
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            ResourceLocation id = ARSpellSchools.affinityAttribute(school);
            attributes.put(school, registerSigned(id.getPath()));
        }
        AFFINITIES = Collections.unmodifiableMap(attributes);
    }

    private ARAttributes() {
    }

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
    }

    public static Map<ResourceLocation, DeferredHolder<Attribute, RangedAttribute>> affinities() {
        return AFFINITIES;
    }

    private static DeferredHolder<Attribute, RangedAttribute> register(String path, double defaultValue) {
        return ATTRIBUTES.register(path, () -> new RangedAttribute(
                "attribute.name." + ArcaneRenaissance.MOD_ID + "." + path, defaultValue, 0.0, 1024.0));
    }

    private static DeferredHolder<Attribute, RangedAttribute> registerSigned(String path) {
        return ATTRIBUTES.register(path, () -> new RangedAttribute(
                "attribute.name." + ArcaneRenaissance.MOD_ID + "." + path, 0.0, -1024.0, 1024.0));
    }

    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, MAX_STABLE);
        event.add(EntityType.PLAYER, MAX_DYNAMIC);
        event.add(EntityType.PLAYER, STABLE_REGEN_RATE);
        event.add(EntityType.PLAYER, SPELL_STRENGTH);
        AFFINITIES.values().forEach(attribute -> event.add(EntityType.PLAYER, attribute));
    }
}
