package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.aurorisla.renaissance.arcane.item.DamagedStaffItem;
import net.aurorisla.renaissance.arcane.item.DemonstrationScrollItem;
import net.aurorisla.renaissance.arcane.item.InscriberMoldItem;
import net.aurorisla.renaissance.arcane.item.KilnPluginItem;
import net.aurorisla.renaissance.arcane.item.RuneItem;
import net.aurorisla.renaissance.arcane.item.SpellCardItem;
import net.aurorisla.renaissance.arcane.item.SpellScrollItem;
import net.aurorisla.renaissance.arcane.item.StaffItem;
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
    public static final DeferredItem<BlockItem> INSCRIBER = ITEMS.registerSimpleBlockItem(ARBlocks.INSCRIBER);
    public static final DeferredItem<BlockItem> ARCHIVE = ITEMS.registerSimpleBlockItem(ARBlocks.ARCHIVE);
    public static final DeferredItem<BlockItem> STAFF_ASSEMBLER = ITEMS.registerSimpleBlockItem(ARBlocks.STAFF_ASSEMBLER);
    public static final DeferredItem<BlockItem> CODIFIER_FRAME = ITEMS.registerSimpleBlockItem(ARBlocks.CODIFIER_FRAME);
    public static final DeferredItem<BlockItem> CODIFIER = ITEMS.registerSimpleBlockItem(ARBlocks.CODIFIER);
    public static final DeferredItem<BlockItem> CONCENTRATOR = ITEMS.registerSimpleBlockItem(ARBlocks.CONCENTRATOR);
    public static final DeferredItem<Item> MANA_SALT_COMMON = ITEMS.registerSimpleItem("mana_salt_common");
    public static final DeferredItem<Item> MANA_SALT_RARE = ITEMS.registerSimpleItem("mana_salt_rare");
    public static final DeferredItem<Item> MANA_SALT_EPIC = ITEMS.registerSimpleItem("mana_salt_epic");
    public static final DeferredItem<Item> INK_CRYSTAL_PAGE = ITEMS.registerSimpleItem("ink_crystal_page");
    public static final DeferredItem<Item> ARCANE_SLATE = ITEMS.registerSimpleItem("arcane_slate");
    public static final DeferredItem<InscriberMoldItem> INSCRIBER_MOLD = ITEMS.register("inscriber_mold",
            () -> new InscriberMoldItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ROSE_COPPER = ITEMS.registerSimpleItem("rose_copper_ingot");
    public static final DeferredItem<Item> IRIDESCENT_GLASS = ITEMS.registerSimpleItem("iridescent_glass");
    public static final DeferredItem<Item> BASALT_INGOT = ITEMS.registerSimpleItem("basalt_ingot");
    public static final DeferredItem<Item> SCARLET_FLOSS = ITEMS.registerSimpleItem("scarlet_floss");
    public static final DeferredItem<Item> IMBUED_DRAGONS_BREATH = ITEMS.registerSimpleItem("imbued_dragons_breath");
    public static final DeferredItem<SpellScrollItem> SPELL_SCROLL = ITEMS.register("spell_scroll",
            () -> new SpellScrollItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<StaffItem> STAFF = ITEMS.register("staff",
            () -> new StaffItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<DamagedStaffItem> DAMAGED_STAFF = ITEMS.register("damaged_staff",
            () -> new DamagedStaffItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> STAFF_REMNANT = ITEMS.registerSimpleItem("staff_remnant");
    public static final DeferredItem<DemonstrationScrollItem> DEMONSTRATION_SCROLL = ITEMS.register("demonstration_scroll",
            () -> new DemonstrationScrollItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<SpellCardItem> SPELL_CARD = ITEMS.register("spell_card",
            () -> new SpellCardItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<RuneItem> RUNE = ITEMS.register("rune",
            () -> new RuneItem(new Item.Properties()));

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
