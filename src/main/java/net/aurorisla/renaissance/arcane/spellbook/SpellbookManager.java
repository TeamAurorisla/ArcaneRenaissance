package net.aurorisla.renaissance.arcane.spellbook;

import net.aurorisla.renaissance.arcane.network.SpellbookStatePayload;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Server-side entry point for spellbook state.
 */
public final class SpellbookManager {
    private SpellbookManager() {
    }

    public static SpellbookSnapshot snapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        return data == null ? SpellbookSnapshot.EMPTY
                : new SpellbookSnapshot(data.unlocks, data.groups, data.currentGroup);
    }

    /**
     * Grants a spell at novice. Returns false when the player already knows it.
     */
    public static boolean unlock(ServerPlayer player, ResourceLocation spell) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.unlocks.containsKey(spell)) {
            return false;
        }
        data.unlocks.put(spell, SpellMastery.NOVICE);
        return true;
    }

    public static void tick(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        SpellbookSnapshot current = snapshot(player);
        if (!current.equals(data.lastSent)) {
            SpellbookStatePayload.sendTo(player, current);
            data.lastSent = current;
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        if (data != null) {
            data.lastSent = null;
        }
    }

    /**
     * Keeps unlocks and saved groups across death. The lifecycle rules are still a Gate topic.
     */
    public static void copyOnDeath(ServerPlayer original, ServerPlayer player) {
        SpellbookData previous = original.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        if (previous == null) {
            return;
        }
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        data.unlocks = new HashMap<>(previous.unlocks);
        data.groups = new ArrayList<>(previous.groups);
        data.currentGroup = previous.currentGroup;
        data.lastSent = null;
    }
}
