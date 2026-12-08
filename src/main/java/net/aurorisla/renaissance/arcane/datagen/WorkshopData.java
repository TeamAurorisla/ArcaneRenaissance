package net.aurorisla.renaissance.arcane.datagen;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class WorkshopData {
    private WorkshopData() {
    }

    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
        if (event.includeClient()) {
            generator.addProvider(true, new WorkshopModels(output, event.getExistingFileHelper()));
        }
        generator.addProvider(event.includeServer(), new Recipes(output, registries));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)), registries));
        generator.addProvider(event.includeServer(), new BlockTagsProvider(output, registries, ArcaneRenaissance.MOD_ID,
                event.getExistingFileHelper()) {
            @Override
            protected void addTags(HolderLookup.@NotNull Provider lookup) {
                this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                        .add(ARBlocks.KILN.get(), ARBlocks.KILN_CHAMBER.get(), ARBlocks.MORTAR.get(), ARBlocks.ALEMBIC.get(),
                                ARBlocks.IMBUER.get(), ARBlocks.IMBUER_PEDESTAL.get(), ARBlocks.INDUCTOR.get(),
                                ARBlocks.INSCRIBER.get(), ARBlocks.ARCHIVE.get(), ARBlocks.STAFF_ASSEMBLER.get(),
                                ARBlocks.CONCENTRATOR.get(), ARBlocks.CODIFIER_FRAME.get(), ARBlocks.CODIFIER.get());
            }

            @Override
            public @NotNull String getName() {
                return "Workshop Block Tags";
            }
        });
    }

    private static final class BlockLoot extends BlockLootSubProvider {
        BlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            this.dropOther(ARBlocks.KILN.get(), Items.FURNACE);
            this.dropSelf(ARBlocks.KILN_CHAMBER.get());
            this.dropSelf(ARBlocks.MORTAR.get());
            this.dropSelf(ARBlocks.ALEMBIC.get());
            this.dropSelf(ARBlocks.IMBUER.get());
            this.dropSelf(ARBlocks.IMBUER_PEDESTAL.get());
            this.dropSelf(ARBlocks.INDUCTOR.get());
            this.dropSelf(ARBlocks.INSCRIBER.get());
            this.dropSelf(ARBlocks.ARCHIVE.get());
            this.dropSelf(ARBlocks.STAFF_ASSEMBLER.get());
            this.dropSelf(ARBlocks.CONCENTRATOR.get());
            this.dropSelf(ARBlocks.CODIFIER_FRAME.get());
            this.dropSelf(ARBlocks.CODIFIER.get());
        }

        @Override
        protected @NotNull Iterable<Block> getKnownBlocks() {
            return List.of(ARBlocks.KILN.get(), ARBlocks.KILN_CHAMBER.get(), ARBlocks.MORTAR.get(), ARBlocks.ALEMBIC.get(),
                    ARBlocks.IMBUER.get(), ARBlocks.IMBUER_PEDESTAL.get(), ARBlocks.INDUCTOR.get(),
                    ARBlocks.INSCRIBER.get(), ARBlocks.ARCHIVE.get(), ARBlocks.STAFF_ASSEMBLER.get(),
                    ARBlocks.CONCENTRATOR.get(), ARBlocks.CODIFIER_FRAME.get(), ARBlocks.CODIFIER.get());
        }
    }

    private static final class Recipes extends RecipeProvider {
        Recipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected void buildRecipes(@NotNull RecipeOutput output) {
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.IMBUER)
                    .pattern(" C ").pattern("CAC").pattern(" C ")
                    .define('C', ARItems.ROSE_COPPER).define('A', Items.AMETHYST_SHARD)
                    .unlockedBy("has_rose_copper", has(ARItems.ROSE_COPPER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.IMBUER_PEDESTAL)
                    .pattern("CCC").pattern("WWW")
                    .define('C', ARItems.ROSE_COPPER).define('W', Items.DARK_OAK_PLANKS)
                    .unlockedBy("has_rose_copper", has(ARItems.ROSE_COPPER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.INDUCTOR)
                    .pattern(" C ").pattern("CGC").pattern(" W ")
                    .define('C', ARItems.ROSE_COPPER).define('G', ARItems.IRIDESCENT_GLASS).define('W', Items.DARK_OAK_PLANKS)
                    .unlockedBy("has_iridescent_glass", has(ARItems.IRIDESCENT_GLASS)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.ALEMBIC)
                    .pattern(" C ").pattern("CGC").pattern("SCS")
                    .define('C', ARItems.ROSE_COPPER).define('G', Items.GLASS).define('S', Items.SMOOTH_STONE_SLAB)
                    .unlockedBy("has_rose_copper", has(ARItems.ROSE_COPPER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.MORTAR)
                    .pattern("S S").pattern("PSP")
                    .define('S', Items.COBBLESTONE).define('P', ItemTags.PLANKS)
                    .unlockedBy("has_cobblestone", has(Items.COBBLESTONE)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ARItems.KILN_CHAMBER)
                    .pattern("SSS").pattern("S S").pattern("TTT")
                    .define('S', Items.STONE_BRICKS).define('T', Items.TERRACOTTA)
                    .unlockedBy("has_terracotta", has(Items.TERRACOTTA)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ARItems.kilnPlugin(KilnPlugin.BELLOWS))
                    .pattern("PLP").pattern(" L ").pattern(" C ")
                    .define('P', Items.OAK_PLANKS).define('L', Items.LEATHER).define('C', Items.COPPER_INGOT)
                    .unlockedBy("has_kiln_chamber", has(ARItems.KILN_CHAMBER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ARItems.kilnPlugin(KilnPlugin.OBSERVATION_WINDOW))
                    .pattern(" C ").pattern("CGC").pattern(" C ")
                    .define('C', Items.COPPER_INGOT).define('G', Items.GLASS_PANE)
                    .unlockedBy("has_kiln_chamber", has(ARItems.KILN_CHAMBER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ARItems.kilnPlugin(KilnPlugin.CRUCIBLE))
                    .pattern("B B").pattern("BBB")
                    .define('B', Items.BRICK)
                    .unlockedBy("has_kiln_chamber", has(ARItems.KILN_CHAMBER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ARItems.kilnPlugin(KilnPlugin.GRATE))
                    .pattern("III").pattern("BBB")
                    .define('I', Items.IRON_BARS).define('B', Items.IRON_INGOT)
                    .unlockedBy("has_kiln_chamber", has(ARItems.KILN_CHAMBER)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ARItems.kilnPlugin(KilnPlugin.REFRACTORY_LINING))
                    .pattern("BTB").pattern("T T").pattern("BTB")
                    .define('B', Items.BRICK).define('T', Items.TERRACOTTA)
                    .unlockedBy("has_kiln_chamber", has(ARItems.KILN_CHAMBER)).save(output);
        }
    }
}
