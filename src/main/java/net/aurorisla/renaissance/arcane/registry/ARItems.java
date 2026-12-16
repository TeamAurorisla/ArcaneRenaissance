package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.item.DemonstrationScrollItem;
import net.aurorisla.renaissance.arcane.item.KilnPluginItem;
import net.aurorisla.renaissance.arcane.item.SpellCardItem;
import net.aurorisla.renaissance.arcane.item.SpellScrollItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ARItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcaneRenaissance.MOD_ID);

    public static final DeferredItem<BlockItem> KILN_CHAMBER = ITEMS.registerSimpleBlockItem(ARBlocks.KILN_CHAMBER);
    public static final DeferredItem<BlockItem> MORTAR = ITEMS.registerSimpleBlockItem(ARBlocks.MORTAR);
    public static final DeferredItem<BlockItem> ALEMBIC = ITEMS.registerSimpleBlockItem(ARBlocks.ALEMBIC);
    public static final DeferredItem<BlockItem> IMBUER = ITEMS.registerSimpleBlockItem(ARBlocks.IMBUER);
    public static final DeferredItem<BlockItem> IMBUER_PEDESTAL = ITEMS.registerSimpleBlockItem(ARBlocks.IMBUER_PEDESTAL);
    public static final DeferredItem<BlockItem> INDUCTOR = ITEMS.registerSimpleBlockItem(ARBlocks.INDUCTOR);
    public static final DeferredItem<Item> ROSE_COPPER = ITEMS.registerSimpleItem("rose_copper_ingot");
    public static final DeferredItem<Item> IRIDESCENT_GLASS = ITEMS.registerSimpleItem("iridescent_glass");
    public static final DeferredItem<Item> BASALT_INGOT = ITEMS.registerSimpleItem("basalt_ingot");
    public static final DeferredItem<Item> SCARLET_FLOSS = ITEMS.registerSimpleItem("scarlet_floss");
    public static final DeferredItem<Item> IMBUED_DRAGONS_BREATH = ITEMS.registerSimpleItem("imbued_dragons_breath");
    public static final DeferredItem<Item> CASTING_FOCUS = ITEMS.registerSimpleItem("casting_focus",
            new Item.Properties().stacksTo(1));
    public static final DeferredItem<DemonstrationScrollItem> DEMONSTRATION_SCROLL = ITEMS.register("demonstration_scroll",
            () -> new DemonstrationScrollItem(new Item.Properties().stacksTo(1)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<SpellCardItem> SPELL_CARD = ITEMS.register("spell_card",
            () -> new SpellCardItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<SpellScrollItem> SPELL_SCROLL = ITEMS.register("spell_scroll",
            () -> new SpellScrollItem(new Item.Properties().stacksTo(1)));

    private static final Map<KilnPlugin, DeferredItem<KilnPluginItem>> KILN_PLUGINS = new EnumMap<>(KilnPlugin.class);

    static {
        for (KilnPlugin plugin : KilnPlugin.values()) {
            KILN_PLUGINS.put(plugin, ITEMS.register("kiln_" + plugin.getSerializedName(),
                    () -> new KilnPluginItem(plugin, new Item.Properties())));
        }
    }

    private ARItems() {
    }

    public static DeferredItem<KilnPluginItem> kilnPlugin(KilnPlugin plugin) {
        return KILN_PLUGINS.get(plugin);
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
