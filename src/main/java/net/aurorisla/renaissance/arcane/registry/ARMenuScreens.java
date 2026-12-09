package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.*;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public final class ARMenuScreens {
    private ARMenuScreens() {
    }

    public static void register(RegisterMenuScreensEvent event) {
        event.register(ARMenus.KILN.get(), KilnScreen::new);
        event.register(ARMenus.ALEMBIC.get(), AlembicScreen::new);
        event.register(ARMenus.IMBUER.get(), ImbuerScreen::new);
        event.register(ARMenus.INSCRIBER.get(), InscriberScreen::new);
        event.register(ARMenus.ARCHIVE.get(), ArchiveScreen::new);
        event.register(ARMenus.STAFF_ASSEMBLER.get(), StaffAssemblerScreen::new);
        event.register(ARMenus.CONCENTRATOR.get(), ConcentratorScreen::new);
    }
}
