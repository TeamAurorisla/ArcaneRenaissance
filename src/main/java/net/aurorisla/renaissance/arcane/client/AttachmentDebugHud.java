package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class AttachmentDebugHud {
    private static final List<String> bookLines = new ArrayList<>();
    private static SpellbookSnapshot lastBook;
    private static ManaSnapshot lastMana;
    private static String manaLine;

    private AttachmentDebugHud() {
    }

    public static void clear() {
        lastBook = null;
        lastMana = null;
        manaLine = null;
        bookLines.clear();
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        ManaSnapshot mana = ClientManaState.current().orElse(null);
        if (mana != lastMana) {
            lastMana = mana;
            manaLine = mana == null ? null : String.format(Locale.ROOT,
                    "Mana S %.2f/%.2f D %.2f/%.2f Overload %ds", mana.stable(), mana.maxStable(),
                    mana.dynamic(), mana.maxDynamic(), mana.overloadSecondsRemaining());
        }
        SpellbookSnapshot book = ClientSpellbookState.current();
        if (book != lastBook) {
            lastBook = book;
            updateBookLines(book, mc.player.registryAccess());
        }
        int y = 6;
        graphics.drawString(mc.font, manaLine == null ? "Mana pending" : manaLine, 6, y, 0x9DE6FF);
        for (String line : bookLines) {
            y += mc.font.lineHeight + 2;
            graphics.drawString(mc.font, line, 6, y, 0xFFFFFF);
        }
    }

    private static void updateBookLines(SpellbookSnapshot book, HolderLookup.Provider registries) {
        bookLines.clear();
        int groups = book.groups().size();
        bookLines.add("Spells " + book.unlocks().size() + " Group " + (groups == 0 ? "-" : book.currentGroup() + 1)
                + "/" + groups);
        book.unlocks().entrySet().stream().sorted(Map.Entry.comparingByKey()).limit(5).forEach(entry -> {
            String saved = entry.getValue().getSerializedName();
            String effective = book.resolve(registries, entry.getKey())
                    .map(parameters -> parameters.stage().getSerializedName()).orElse("unavailable");
            bookLines.add(entry.getKey() + " " + saved + (saved.equals(effective) ? "" : " -> " + effective));
        });
        if (book.unlocks().size() > 5) {
            bookLines.add("... +" + (book.unlocks().size() - 5));
        }
    }
}
