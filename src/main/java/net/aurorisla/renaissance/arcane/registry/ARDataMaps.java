package net.aurorisla.renaissance.arcane.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlockEntity;
import net.aurorisla.renaissance.arcane.staff.StaffMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import java.util.Locale;

public final class ARDataMaps {
    private static final Codec<Integer> RGB_HEX = Codec.STRING.comapFlatMap(value -> {
        if (!value.matches("#[0-9a-fA-F]{6}")) {
            return DataResult.error(() -> "Expected an RGB color such as #AA0F01");
        }
        return DataResult.success(Integer.parseInt(value.substring(1), 16));
    }, value -> String.format(Locale.ROOT, "#%06X", value));

    public static final DataMapType<Item, Integer> ALEMBIC_MATERIAL_LIMIT = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "alembic_material_limit"), Registries.ITEM,
            Codec.intRange(1, AlembicBlockEntity.INPUT_CAPACITY)).build();
    public static final DataMapType<Item, Integer> ALEMBIC_MATERIAL_COLOR = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "alembic_material_color"), Registries.ITEM,
            RGB_HEX).synced(Codec.intRange(0, 0xFFFFFF), false).build();
    public static final DataMapType<Item, StaffMaterial> STAFF_MATERIAL = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "staff_material"), Registries.ITEM,
            StaffMaterial.CODEC).build();

    private ARDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(ALEMBIC_MATERIAL_LIMIT);
        event.register(ALEMBIC_MATERIAL_COLOR);
        event.register(STAFF_MATERIAL);
    }
}
