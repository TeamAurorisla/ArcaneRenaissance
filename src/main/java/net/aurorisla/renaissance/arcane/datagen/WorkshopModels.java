package net.aurorisla.renaissance.arcane.datagen;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnChamberBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class WorkshopModels extends BlockStateProvider {
    public WorkshopModels(PackOutput output, ExistingFileHelper files) {
        super(output, ArcaneRenaissance.MODID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        this.mortar();
        this.kiln();
        this.alembic();
        this.itemModels().singleTexture(ARItems.SCARLET_FLOSS.getId().getPath(),
                mcLoc("item/generated"), "layer0", mcLoc("item/redstone"));
    }

    private void alembic() {
        BlockModelBuilder model = this.models().withExistingParent("alembic", mcLoc("block/block"))
                .texture("stone", mcLoc("block/polished_andesite"))
                .texture("metal", mcLoc("block/copper_block"))
                .texture("glass", mcLoc("block/glass"))
                .texture("particle", "#stone")
                .renderType("minecraft:cutout");
        alembicPart(model, "stone", 1, 0, 1, 15, 3, 15);
        alembicPart(model, "metal", 3, 3, 3, 13, 4, 13);
        alembicPart(model, "glass", 4, 4, 4, 12, 13, 12);
        alembicPart(model, "metal", 3, 13, 3, 13, 14, 13);
        alembicPart(model, "metal", 7, 8, 1, 9, 10, 4);
        this.getVariantBuilder(ARBlocks.ALEMBIC.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(model).rotationY(((int) state.getValue(AlembicBlock.FACING).toYRot() + 180) % 360).build(),
                AlembicBlock.ACTIVE);
        this.simpleBlockItem(ARBlocks.ALEMBIC.get(), model);
    }

    private static void alembicPart(BlockModelBuilder model, String texture, int x, int y, int z, int endX, int endY, int endZ) {
        model.element().from(x, y, z).to(endX, endY, endZ).allFaces((direction, face) -> face.texture("#" + texture)).end();
    }

    private void mortar() {
        BlockModelBuilder model = this.models().withExistingParent("mortar", mcLoc("block/block"))
                .texture("stone", mcLoc("block/polished_andesite"))
                .texture("particle", "#stone");
        stoneElement(model, 2, 0, 2, 14, 3, 14);
        stoneElement(model, 2, 3, 2, 14, 7, 4);
        stoneElement(model, 2, 3, 12, 14, 7, 14);
        stoneElement(model, 2, 3, 4, 4, 7, 12);
        stoneElement(model, 12, 3, 4, 14, 7, 12);
        this.simpleBlock(ARBlocks.MORTAR.get(), model);
        this.simpleBlockItem(ARBlocks.MORTAR.get(), model);
    }

    private static void stoneElement(BlockModelBuilder model, int x, int y, int z, int endX, int endY, int endZ) {
        model.element().from(x, y, z).to(endX, endY, endZ).allFaces((direction, face) -> face.texture("#stone")).end();
    }

    private void kiln() {
        ModelFile base = this.models().orientable("kiln", mcLoc("block/stone_bricks"),
                mcLoc("block/furnace_front"), mcLoc("block/polished_andesite"));
        ModelFile lit = this.models().orientable("kiln_lit", mcLoc("block/stone_bricks"),
                mcLoc("block/furnace_front_on"), mcLoc("block/polished_andesite"));
        this.getVariantBuilder(ARBlocks.KILN.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(KilnBlock.LIT) ? lit : base)
                .rotationY(((int) state.getValue(KilnBlock.FACING).toYRot() + 180) % 360).build());

        ModelFile chamber = this.models().cubeAll("kiln_chamber", mcLoc("block/polished_andesite"));
        ModelFile formed = this.models().orientable("kiln_chamber_formed", mcLoc("block/stone_bricks"),
                mcLoc("block/chiseled_stone_bricks"), mcLoc("block/polished_andesite"));
        this.getVariantBuilder(ARBlocks.KILN_CHAMBER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(KilnChamberBlock.FORMED) ? formed : chamber)
                .rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360).build());
        this.simpleBlockItem(ARBlocks.KILN_CHAMBER.get(), chamber);

        this.itemModels().singleTexture(ARItems.ROSE_COPPER.getId().getPath(),
                mcLoc("item/generated"), "layer0", mcLoc("item/copper_ingot"));
        this.itemModels().singleTexture(ARItems.IRIDESCENT_GLASS.getId().getPath(),
                mcLoc("item/generated"), "layer0", mcLoc("item/amethyst_shard"));
        this.itemModels().singleTexture(ARItems.BASALT_INGOT.getId().getPath(),
                mcLoc("item/generated"), "layer0", mcLoc("item/netherite_ingot"));
        for (KilnPlugin plugin : KilnPlugin.values()) {
            String texture = switch (plugin) {
                case BELLOWS -> "item/leather";
                case OBSERVATION_WINDOW -> "block/glass";
                case CRUCIBLE -> "item/flower_pot";
                case GRATE -> "block/iron_bars";
                case REFRACTORY_LINING -> "item/brick";
            };
            this.itemModels().singleTexture(ARItems.kilnPlugin(plugin).getId().getPath(),
                    mcLoc("item/generated"), "layer0", mcLoc(texture));
        }
    }
}
