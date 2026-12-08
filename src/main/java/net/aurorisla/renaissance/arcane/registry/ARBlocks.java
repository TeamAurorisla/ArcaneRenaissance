package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlock;
import net.aurorisla.renaissance.arcane.block.utility.archive.ArchiveBlock;
import net.aurorisla.renaissance.arcane.block.utility.assembler.StaffAssemblerBlock;
import net.aurorisla.renaissance.arcane.block.utility.codifier.CodifierCoreBlock;
import net.aurorisla.renaissance.arcane.block.utility.codifier.CodifierFrameBlock;
import net.aurorisla.renaissance.arcane.block.utility.concentrator.ConcentratorBlock;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerBlock;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerPedestalBlock;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.InductorBlock;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnChamberBlock;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArcaneRenaissance.MOD_ID);

    public static final DeferredBlock<KilnBlock> KILN = BLOCKS.register("kiln",
            () -> new KilnBlock(stoneProperties().lightLevel(state -> state.getValue(KilnBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<KilnChamberBlock> KILN_CHAMBER = BLOCKS.register("kiln_chamber",
            () -> new KilnChamberBlock(stoneProperties()));
    public static final DeferredBlock<MortarBlock> MORTAR = BLOCKS.register("mortar",
            () -> new MortarBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<AlembicBlock> ALEMBIC = BLOCKS.register("alembic",
            () -> new AlembicBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<ImbuerBlock> IMBUER = BLOCKS.register("imbuer",
            () -> new ImbuerBlock(stoneProperties().noOcclusion().lightLevel(state -> state.getValue(ImbuerBlock.ACTIVE) ? 6 : 0)));
    public static final DeferredBlock<ImbuerPedestalBlock> IMBUER_PEDESTAL = BLOCKS.register("imbuer_pedestal",
            () -> new ImbuerPedestalBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<InductorBlock> INDUCTOR = BLOCKS.register("inductor",
            () -> new InductorBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<InscriberBlock> INSCRIBER = BLOCKS.register("inscriber",
            () -> new InscriberBlock(stoneProperties().noOcclusion().lightLevel(state -> state.getValue(InscriberBlock.ACTIVE) ? 7 : 0)));
    public static final DeferredBlock<ArchiveBlock> ARCHIVE = BLOCKS.register("archive",
            () -> new ArchiveBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<StaffAssemblerBlock> STAFF_ASSEMBLER = BLOCKS.register("staff_assembler",
            () -> new StaffAssemblerBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<CodifierFrameBlock> CODIFIER_FRAME = BLOCKS.register("codifier_frame",
            () -> new CodifierFrameBlock(stoneProperties().noOcclusion()));
    public static final DeferredBlock<ConcentratorBlock> CONCENTRATOR = BLOCKS.register("concentrator",
            () -> new ConcentratorBlock(stoneProperties().noOcclusion().lightLevel(state -> state.getValue(ConcentratorBlock.ACTIVE) ? 7 : 0)));
    public static final DeferredBlock<CodifierCoreBlock> CODIFIER = BLOCKS.register("codifier",
            () -> new CodifierCoreBlock(stoneProperties().noOcclusion().lightLevel(state -> state.getValue(CodifierCoreBlock.CRAFTING) ? 9 : 0)));

    private ARBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }

    private static BlockBehaviour.Properties stoneProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.5F);
    }
}
