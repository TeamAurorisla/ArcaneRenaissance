package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.item.DemonstrationScrollItem;
import net.aurorisla.renaissance.arcane.item.SpellCardItem;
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

import java.util.function.Supplier;

public final class ARCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPELLS = TABS.register("spells", id ->
            tab(id, Items.ENCHANTED_BOOK::getDefaultInstance, CreativeModeTabs.SPAWN_EGGS.location())
                    .displayItems((parameters, output) -> {
                        output.accept(ARItems.CASTING_FOCUS.get());
                        var spells = SpellDefinitions.all(parameters.holders()).map(holder -> holder.key().location())
                                .sorted().toList();
                        spells.forEach(spell -> output.accept(SpellScrollItem.create(spell)));
                        spells.forEach(spell -> output.accept(DemonstrationScrollItem.create(spell)));
                        SpellDefinitions.all(parameters.holders()).filter(holder -> holder.value().cardCooldownTicks() > 0)
                                .map(holder -> holder.key().location()).sorted()
                                .forEach(spell -> output.accept(SpellCardItem.create(spell)));
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MATERIALS = TABS.register("materials", id ->
            tab(id, () -> ARItems.ROSE_COPPER.get().getDefaultInstance(), SPELLS.getId())
                    .displayItems((parameters, output) -> {
                        output.accept(ARItems.ROSE_COPPER.get());
                        output.accept(ARItems.IRIDESCENT_GLASS.get());
                        output.accept(ARItems.BASALT_INGOT.get());
                        output.accept(ARItems.SCARLET_FLOSS.get());
                        output.accept(ARItems.IMBUED_DRAGONS_BREATH.get());
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOLS = TABS.register("tools", id ->
            tab(id, () -> ARItems.KILN_CHAMBER.get().getDefaultInstance(), MATERIALS.getId())
                    .displayItems((parameters, output) -> {
                        output.accept(ARItems.MORTAR.get());
                        output.accept(ARItems.KILN_CHAMBER.get());
                        output.accept(ARItems.ALEMBIC.get());
                        output.accept(ARItems.IMBUER_PEDESTAL.get());
                        output.accept(ARItems.IMBUER.get());
                        output.accept(ARItems.INDUCTOR.get());
                        for (KilnPlugin plugin : KilnPlugin.values()) {
                            output.accept(ARItems.kilnPlugin(plugin).get());
                        }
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
