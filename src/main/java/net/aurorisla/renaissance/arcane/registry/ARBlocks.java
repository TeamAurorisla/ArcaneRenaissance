package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnChamberBlock;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArcaneRenaissance.MODID);

    public static final DeferredBlock<KilnBlock> KILN = BLOCKS.register("kiln",
            () -> new KilnBlock(stoneProperties().lightLevel(state -> state.getValue(KilnBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<KilnChamberBlock> KILN_CHAMBER = BLOCKS.register("kiln_chamber",
            () -> new KilnChamberBlock(stoneProperties()));
    public static final DeferredBlock<MortarBlock> MORTAR = BLOCKS.register("mortar",
            () -> new MortarBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<AlembicBlock> ALEMBIC = BLOCKS.register("alembic",
            () -> new AlembicBlock(stoneProperties().noOcclusion()));

    private ARBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }

    private static BlockBehaviour.Properties stoneProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.5F);
    }
}
