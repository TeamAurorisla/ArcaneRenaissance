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
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class WorkshopModels extends BlockStateProvider {
    public WorkshopModels(PackOutput output, ExistingFileHelper files) {
        super(output, ArcaneRenaissance.MOD_ID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        this.mortar();
        this.kiln();
        this.alembic();
        this.imbuer();
        this.inscriber();
        this.archive();
        this.staffAssembler();
        this.concentrator();
        this.codifier();
        this.itemModels().singleTexture(ARItems.SCARLET_FLOSS.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/redstone"));
        this.itemModels().singleTexture(ARItems.SPELL_SCROLL.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/paper"));
        this.itemModels().singleTexture(ARItems.STAFF.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/blaze_rod"));
        this.itemModels().singleTexture(ARItems.DAMAGED_STAFF.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/stick"));
        this.itemModels().singleTexture(ARItems.STAFF_REMNANT.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/charcoal"));
        this.itemModels().singleTexture(ARItems.DEMONSTRATION_SCROLL.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/paper"));
        this.itemModels().singleTexture(ARItems.SPELL_CARD.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/paper"));
    }

    private void alembic() {
        BlockModelBuilder model = this.models().withExistingParent("alembic", this.mcLoc("block/block"))
                .texture("stone", this.mcLoc("block/polished_andesite"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("glass", this.mcLoc("block/glass"))
                .texture("particle", "#stone")
                .renderType("minecraft:cutout");
        part(model, "stone", 1, 0, 1, 15, 3, 15);
        part(model, "metal", 3, 3, 3, 13, 4, 13);
        part(model, "glass", 4, 4, 4, 12, 13, 12);
        part(model, "metal", 3, 13, 3, 13, 14, 13);
        part(model, "metal", 7, 8, 1, 9, 10, 4);
        this.getVariantBuilder(ARBlocks.ALEMBIC.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                        .modelFile(model).rotationY(((int) state.getValue(AlembicBlock.FACING).toYRot() + 180) % 360).build(),
                AlembicBlock.ACTIVE);
        this.simpleBlockItem(ARBlocks.ALEMBIC.get(), model);
    }

    private void imbuer() {
        BlockModelBuilder imbuer = this.models().withExistingParent("imbuer", this.mcLoc("block/block"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("crystal", this.mcLoc("block/amethyst_block"))
                .texture("particle", "#metal");
        part(imbuer, "metal", 2, 0, 2, 14, 3, 14);
        part(imbuer, "metal", 2, 11, 2, 14, 14, 14);
        part(imbuer, "crystal", 4, 3, 4, 12, 11, 12);
        this.simpleBlock(ARBlocks.IMBUER.get(), imbuer);
        this.simpleBlockItem(ARBlocks.IMBUER.get(), imbuer);

        BlockModelBuilder pedestal = this.models().withExistingParent("imbuer_pedestal", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("particle", "#wood");
        part(pedestal, "wood", 0, 0, 0, 16, 5, 16);
        part(pedestal, "metal", 0, 5, 0, 16, 7, 16);
        this.simpleBlock(ARBlocks.IMBUER_PEDESTAL.get(), pedestal);
        this.simpleBlockItem(ARBlocks.IMBUER_PEDESTAL.get(), pedestal);

        BlockModelBuilder pillar = this.models().withExistingParent("inductor", this.mcLoc("block/block"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("crystal", this.mcLoc("block/amethyst_block"))
                .texture("particle", "#metal");
        part(pillar, "metal", 4, 0, 4, 12, 3, 12);
        part(pillar, "crystal", 5, 3, 5, 11, 13, 11);
        part(pillar, "metal", 4, 13, 4, 12, 16, 12);
        this.simpleBlock(ARBlocks.INDUCTOR.get(), pillar);
        this.simpleBlockItem(ARBlocks.INDUCTOR.get(), pillar);
        this.itemModels().singleTexture(ARItems.IMBUED_DRAGONS_BREATH.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/dragon_breath"));
    }

    private static void part(BlockModelBuilder model, String texture, int x, int y, int z, int endX, int endY, int endZ) {
        model.element().from(x, y, z).to(endX, endY, endZ).allFaces((direction, face) -> face.texture("#" + texture)).end();
    }

    private void inscriber() {
        BlockModelBuilder model = this.models().withExistingParent("inscriber", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("stone", this.mcLoc("block/polished_andesite"))
                .texture("particle", "#wood");
        part(model, "stone", 0, 0, 0, 16, 2, 16);
        part(model, "wood", 0, 2, 0, 16, 15, 16);
        part(model, "metal", 4, 15, 4, 12, 16, 12);
        this.simpleBlock(ARBlocks.INSCRIBER.get(), model);
        this.simpleBlockItem(ARBlocks.INSCRIBER.get(), model);
        this.itemModels().singleTexture(ARItems.ARCANE_SLATE.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/flint"));
        this.itemModels().singleTexture(ARItems.INSCRIBER_MOLD.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/brick"));
        this.itemModels().singleTexture(ARItems.RUNE.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/amethyst_shard"));
    }

    private void archive() {
        BlockModelBuilder model = this.models().withExistingParent("archive", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("paper", this.mcLoc("block/white_wool"))
                .texture("particle", "#wood");
        part(model, "wood", 0, 0, 0, 16, 1, 16);
        part(model, "wood", 1, 1, 1, 15, 10, 15);
        part(model, "metal", 2, 10, 2, 14, 11, 14);
        part(model, "paper", 3, 11, 3, 13, 12, 13);
        this.simpleBlock(ARBlocks.ARCHIVE.get(), model);
        this.simpleBlockItem(ARBlocks.ARCHIVE.get(), model);
    }

    private void staffAssembler() {
        BlockModelBuilder model = this.models().withExistingParent("staff_assembler", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("stone", this.mcLoc("block/polished_andesite"))
                .texture("particle", "#wood");
        part(model, "stone", 0, 0, 0, 16, 2, 16);
        part(model, "wood", 0, 2, 0, 16, 13, 16);
        part(model, "metal", 6, 13, 4, 10, 15, 12);
        part(model, "metal", 2, 13, 6, 14, 14, 10);
        this.simpleBlock(ARBlocks.STAFF_ASSEMBLER.get(), model);
        this.simpleBlockItem(ARBlocks.STAFF_ASSEMBLER.get(), model);
    }

    private void concentrator() {
        BlockModelBuilder model = this.models().withExistingParent("concentrator", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("crystal", this.mcLoc("block/amethyst_block"))
                .texture("particle", "#metal");
        part(model, "wood", 0, 0, 0, 16, 3, 16);
        part(model, "metal", 1, 3, 1, 15, 5, 15);
        part(model, "metal", 3, 5, 3, 13, 6, 13);
        part(model, "crystal", 6, 6, 6, 10, 12, 10);
        part(model, "metal", 2, 5, 2, 4, 11, 4);
        part(model, "metal", 12, 5, 2, 14, 11, 4);
        part(model, "metal", 2, 5, 12, 4, 11, 14);
        part(model, "metal", 12, 5, 12, 14, 11, 14);
        this.simpleBlock(ARBlocks.CONCENTRATOR.get(), model);
        this.simpleBlockItem(ARBlocks.CONCENTRATOR.get(), model);
    }

    private void codifier() {
        BlockModelBuilder frame = this.models().withExistingParent("codifier_frame", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("particle", "#wood");
        part(frame, "wood", 0, 0, 0, 16, 16, 16);
        this.simpleBlock(ARBlocks.CODIFIER_FRAME.get(), frame);
        this.simpleBlockItem(ARBlocks.CODIFIER_FRAME.get(), frame);

        BlockModelBuilder core = this.models().withExistingParent("codifier", this.mcLoc("block/block"))
                .texture("wood", this.mcLoc("block/dark_oak_planks"))
                .texture("metal", this.mcLoc("block/copper_block"))
                .texture("glass", this.mcLoc("block/glass"))
                .texture("particle", "#metal")
                .renderType("minecraft:cutout");
        part(core, "wood", 0, 0, 0, 16, 3, 16);
        part(core, "metal", 2, 3, 2, 14, 13, 14);
        part(core, "glass", 4, 4, 4, 12, 12, 12);
        part(core, "metal", 3, 13, 3, 13, 14, 13);
        this.simpleBlock(ARBlocks.CODIFIER.get(), core);
        this.simpleBlockItem(ARBlocks.CODIFIER.get(), core);

        this.itemModels().singleTexture(ARItems.MANA_SALT_COMMON.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/sugar"));
        this.itemModels().singleTexture(ARItems.MANA_SALT_RARE.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/glowstone_dust"));
        this.itemModels().singleTexture(ARItems.MANA_SALT_EPIC.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/blaze_powder"));
        this.itemModels().singleTexture(ARItems.INK_CRYSTAL_PAGE.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/paper"));
    }

    private void mortar() {
        BlockModelBuilder model = this.models().withExistingParent("mortar", this.mcLoc("block/block"))
                .texture("stone", this.mcLoc("block/polished_andesite"))
                .texture("particle", "#stone");
        part(model, "stone", 2, 0, 2, 14, 3, 14);
        part(model, "stone", 2, 3, 2, 14, 7, 4);
        part(model, "stone", 2, 3, 12, 14, 7, 14);
        part(model, "stone", 2, 3, 4, 4, 7, 12);
        part(model, "stone", 12, 3, 4, 14, 7, 12);
        this.simpleBlock(ARBlocks.MORTAR.get(), model);
        this.simpleBlockItem(ARBlocks.MORTAR.get(), model);
    }

    private void kiln() {
        ModelFile base = this.models().orientable("kiln", this.mcLoc("block/stone_bricks"),
                this.mcLoc("block/furnace_front"), this.mcLoc("block/polished_andesite"));
        ModelFile lit = this.models().orientable("kiln_lit", this.mcLoc("block/stone_bricks"),
                this.mcLoc("block/furnace_front_on"), this.mcLoc("block/polished_andesite"));
        this.getVariantBuilder(ARBlocks.KILN.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(KilnBlock.LIT) ? lit : base)
                .rotationY(((int) state.getValue(KilnBlock.FACING).toYRot() + 180) % 360).build());

        ModelFile chamber = this.models().cubeAll("kiln_chamber", this.mcLoc("block/polished_andesite"));
        ModelFile formed = this.models().orientable("kiln_chamber_formed", this.mcLoc("block/stone_bricks"),
                this.mcLoc("block/chiseled_stone_bricks"), this.mcLoc("block/polished_andesite"));
        this.getVariantBuilder(ARBlocks.KILN_CHAMBER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(KilnChamberBlock.FORMED) ? formed : chamber)
                .rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360).build());
        this.simpleBlockItem(ARBlocks.KILN_CHAMBER.get(), chamber);

        this.itemModels().singleTexture(ARItems.ROSE_COPPER.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/copper_ingot"));
        this.itemModels().singleTexture(ARItems.IRIDESCENT_GLASS.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/amethyst_shard"));
        this.itemModels().singleTexture(ARItems.BASALT_INGOT.getId().getPath(),
                this.mcLoc("item/generated"), "layer0", this.mcLoc("item/netherite_ingot"));
        for (KilnPlugin plugin : KilnPlugin.values()) {
            String texture = switch (plugin) {
                case BELLOWS -> "item/leather";
                case OBSERVATION_WINDOW -> "block/glass";
                case CRUCIBLE -> "item/flower_pot";
                case GRATE -> "block/iron_bars";
                case REFRACTORY_LINING -> "item/brick";
            };
            this.itemModels().singleTexture(ARItems.kilnPlugin(plugin).getId().getPath(),
                    this.mcLoc("item/generated"), "layer0", this.mcLoc(texture));
        }
    }
}
