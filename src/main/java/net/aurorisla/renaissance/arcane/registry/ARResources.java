package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import com.iafenvoy.saturn.data.resource.Resource;
import com.iafenvoy.saturn.registry.SaturnResourceKeys;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Saturn resources projected from the mana attachment.
 */
public final class ARResources {
    public static final ResourceLocation STABLE_MANA = id("stable_mana");
    public static final ResourceLocation DYNAMIC_MANA = id("dynamic_mana");
    public static final ResourceLocation MANA_OVERLOAD = id("mana_overload");

    public static final ResourceKey<Resource> STABLE_MANA_KEY = key(STABLE_MANA);
    public static final ResourceKey<Resource> DYNAMIC_MANA_KEY = key(DYNAMIC_MANA);
    public static final ResourceKey<Resource> MANA_OVERLOAD_KEY = key(MANA_OVERLOAD);

    private ARResources() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, path);
    }

    private static ResourceKey<Resource> key(ResourceLocation id) {
        return ResourceKey.create(SaturnResourceKeys.RESOURCE, id);
    }

    /** Saturn resolves a resource name from the registry id plus the entry id. */
    public static String nameKey(ResourceLocation resource) {
        return SaturnResourceKeys.RESOURCE.location().toLanguageKey() + "." + resource.toLanguageKey();
    }
}

