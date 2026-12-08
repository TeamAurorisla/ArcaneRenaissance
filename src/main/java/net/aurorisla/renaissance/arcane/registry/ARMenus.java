package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicMenu;
import net.aurorisla.renaissance.arcane.block.utility.archive.ArchiveMenu;
import net.aurorisla.renaissance.arcane.block.utility.assembler.StaffAssemblerMenu;
import net.aurorisla.renaissance.arcane.block.utility.concentrator.ConcentratorMenu;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerMenu;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberMenu;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<KilnMenu>> KILN =
            MENUS.register("kiln", () -> new MenuType<>(KilnMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<AlembicMenu>> ALEMBIC =
            MENUS.register("alembic", () -> new MenuType<>(AlembicMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ImbuerMenu>> IMBUER =
            MENUS.register("imbuer", () -> new MenuType<>(ImbuerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<InscriberMenu>> INSCRIBER =
            MENUS.register("inscriber", () -> new MenuType<>(InscriberMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ArchiveMenu>> ARCHIVE =
            MENUS.register("archive", () -> new MenuType<>(ArchiveMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<StaffAssemblerMenu>> STAFF_ASSEMBLER =
            MENUS.register("staff_assembler", () -> new MenuType<>(StaffAssemblerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ConcentratorMenu>> CONCENTRATOR =
            MENUS.register("concentrator", () -> new MenuType<>(ConcentratorMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ARMenus() {
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
