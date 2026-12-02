package net.aurorisla.renaissance.arcane.registry;

import com.mojang.serialization.Codec;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class ARDataMaps {
    public static final DataMapType<Item, Integer> ALEMBIC_MATERIAL_LIMIT = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MODID, "alembic_material_limit"), Registries.ITEM,
            Codec.intRange(1, AlembicBlockEntity.INPUT_CAPACITY)).build();

    private ARDataMaps() {}

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(ALEMBIC_MATERIAL_LIMIT);
    }
}
