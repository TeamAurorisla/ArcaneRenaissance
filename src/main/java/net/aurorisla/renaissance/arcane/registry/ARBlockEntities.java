package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.InductorBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KilnBlockEntity>> KILN =
            BLOCK_ENTITIES.register("kiln", () -> BlockEntityType.Builder.of(KilnBlockEntity::new, ARBlocks.KILN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MortarBlockEntity>> MORTAR =
            BLOCK_ENTITIES.register("mortar", () -> BlockEntityType.Builder.of(MortarBlockEntity::new, ARBlocks.MORTAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlembicBlockEntity>> ALEMBIC =
            BLOCK_ENTITIES.register("alembic", () -> BlockEntityType.Builder.of(AlembicBlockEntity::new, ARBlocks.ALEMBIC.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ImbuerBlockEntity>> IMBUER =
            BLOCK_ENTITIES.register("imbuer", () -> BlockEntityType.Builder.of(ImbuerBlockEntity::new, ARBlocks.IMBUER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InductorBlockEntity>> INDUCTOR =
            BLOCK_ENTITIES.register("inductor", () -> BlockEntityType.Builder.of(InductorBlockEntity::new, ARBlocks.INDUCTOR.get()).build(null));

    private ARBlockEntities() {
    }

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }
}
