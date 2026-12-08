package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberMoldMaterial;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.item.InscriberMoldItem;
import net.aurorisla.renaissance.arcane.item.RuneItem;
import net.aurorisla.renaissance.arcane.item.SpellItemStacks;
import net.aurorisla.renaissance.arcane.item.SpellScrollItem;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Comparator;
import java.util.function.Supplier;

public final class ARCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPELLS = TABS.register("spells", id ->
            tab(id, Items.ENCHANTED_BOOK::getDefaultInstance, CreativeModeTabs.SPAWN_EGGS.location())
                    .displayItems((parameters, output) -> SpellDefinitions.all(parameters.holders())
                            .sorted(Comparator.comparing(holder -> holder.key().location()))
                            .forEach(holder -> {
                                ResourceLocation spell = holder.key().location();
                                output.accept(SpellScrollItem.create(spell));
                                output.accept(SpellItemStacks.create(ARItems.DEMONSTRATION_SCROLL.get(), spell));
                                output.accept(SpellItemStacks.create(ARItems.SPELL_CARD.get(), spell));
                            }))
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MATERIALS = TABS.register("materials", id ->
            tab(id, () -> ARItems.ROSE_COPPER.get().getDefaultInstance(), SPELLS.getId())
                    .displayItems((parameters, output) -> {
                        output.accept(ARItems.ROSE_COPPER.get());
                        output.accept(ARItems.IRIDESCENT_GLASS.get());
                        output.accept(ARItems.BASALT_INGOT.get());
                        output.accept(ARItems.SCARLET_FLOSS.get());
                        output.accept(ARItems.IMBUED_DRAGONS_BREATH.get());
                        output.accept(ARItems.ARCANE_SLATE.get());
                        output.accept(ARItems.MANA_SALT_COMMON.get());
                        output.accept(ARItems.MANA_SALT_RARE.get());
                        output.accept(ARItems.MANA_SALT_EPIC.get());
                        output.accept(ARItems.INK_CRYSTAL_PAGE.get());
                        output.accept(RuneItem.create(ARSpellRegistries.id("blaze_rune")));
                        output.accept(RuneItem.create(ARSpellRegistries.id("frost_rune")));
                        output.accept(RuneItem.create(ARSpellRegistries.id("storm_rune")));
                        output.accept(RuneItem.create(ARSpellRegistries.id("geo_rune")));
                        output.accept(RuneItem.create(ARSpellRegistries.id("divine_rune")));
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOLS = TABS.register("tools", id ->
            tab(id, () -> ARItems.KILN_CHAMBER.get().getDefaultInstance(), MATERIALS.getId())
                    .displayItems((parameters, output) -> {
                        output.accept(ARItems.STAFF.get());
                        output.accept(ARItems.DAMAGED_STAFF.get());
                        output.accept(ARItems.STAFF_REMNANT.get());
                        output.accept(ARItems.MORTAR.get());
                        output.accept(ARItems.KILN_CHAMBER.get());
                        output.accept(ARItems.ALEMBIC.get());
                        output.accept(ARItems.IMBUER_PEDESTAL.get());
                        output.accept(ARItems.IMBUER.get());
                        output.accept(ARItems.INDUCTOR.get());
                        output.accept(ARItems.INSCRIBER.get());
                        output.accept(ARItems.ARCHIVE.get());
                        output.accept(ARItems.STAFF_ASSEMBLER.get());
                        output.accept(ARItems.CONCENTRATOR.get());
                        output.accept(ARItems.CODIFIER_FRAME.get());
                        output.accept(ARItems.CODIFIER.get());
                        for (KilnPlugin plugin : KilnPlugin.values()) {
                            output.accept(ARItems.kilnPlugin(plugin).get());
                        }
                        SpellDefinitions.all(parameters.holders())
                                .sorted(Comparator.comparing(holder -> holder.key().location()))
                                .forEach(holder -> {
                                    for (InscriberMoldMaterial material : InscriberMoldMaterial.values()) {
                                        output.accept(InscriberMoldItem.create(holder.key().location(), material));
                                    }
                                });
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BUILDING_BLOCKS = TABS.register("building_blocks", id ->
            tab(id, Items.BRICKS::getDefaultInstance, TOOLS.getId()).build());

    private ARCreativeTabs() {
    }

    private static CreativeModeTab.Builder tab(ResourceLocation id, Supplier<ItemStack> icon, ResourceLocation precedingTab) {
        return CreativeModeTab.builder().title(Component.translatable(titleKey(id))).icon(icon).withTabsBefore(precedingTab);
    }

    public static String titleKey(ResourceLocation id) {
        return "itemGroup." + id.getNamespace() + "." + id.getPath();
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
