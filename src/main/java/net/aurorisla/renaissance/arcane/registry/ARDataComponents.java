package net.aurorisla.renaissance.arcane.registry;

import com.mojang.serialization.Codec;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberMoldMaterial;
import net.aurorisla.renaissance.arcane.staff.StaffAttributes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class ARDataComponents {
    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(ArcaneRenaissance.MOD_ID);

    /**
     * Spell carried by a scroll, card or demonstration scroll.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> SPELL_ID =
            DATA_COMPONENTS.registerComponentType("spell_id", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    /**
     * Pattern engraved by an inscriber mold. Card patterns use the spell id.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> INSCRIBER_PATTERN =
            DATA_COMPONENTS.registerComponentType("inscriber_pattern", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<InscriberMoldMaterial>> INSCRIBER_MATERIAL =
            DATA_COMPONENTS.registerComponentType("inscriber_material", builder -> builder
                    .persistent(InscriberMoldMaterial.CODEC)
                    .networkSynchronized(InscriberMoldMaterial.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> INSCRIBER_USES =
            DATA_COMPONENTS.registerComponentType("inscriber_uses", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /**
     * The four part materials of an assembled staff, in {@code StaffPart} order.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ItemStack>>> STAFF_PARTS =
            DATA_COMPONENTS.registerComponentType("staff_parts", builder -> builder
                    .persistent(ItemStack.CODEC.listOf(4, 4))
                    .networkSynchronized(ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(4))));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<StaffAttributes>> STAFF_ATTRIBUTES =
            DATA_COMPONENTS.registerComponentType("staff_attributes", builder -> builder
                    .persistent(StaffAttributes.CODEC)
                    .networkSynchronized(StaffAttributes.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ResourceLocation>>> STAFF_RUNES =
            DATA_COMPONENTS.registerComponentType("staff_runes", builder -> builder
                    .persistent(ResourceLocation.CODEC.listOf(0, 3))
                    .networkSynchronized(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list(3))));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> STAFF_SCHOOL =
            DATA_COMPONENTS.registerComponentType("staff_school", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> RUNE_ID =
            DATA_COMPONENTS.registerComponentType("rune_id", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    private ARDataComponents() {
    }

    public static void register(IEventBus modBus) {
        DATA_COMPONENTS.register(modBus);
    }
}
