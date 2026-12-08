package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ARTags {
    public static final TagKey<Item> CODIFIER_CORE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "codifier_core"));

    private ARTags() {
    }
}
