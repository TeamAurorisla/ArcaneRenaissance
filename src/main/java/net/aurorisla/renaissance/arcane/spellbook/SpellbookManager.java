package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.network.SpellbookStatePayload;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

/**
 * Server-side entry point for spellbook state.
 */
public final class SpellbookManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    private SpellbookManager() {
    }

    public static SpellbookSnapshot snapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        return data == null ? SpellbookSnapshot.EMPTY
                : data.snapshot();
    }

    /** Retry incomplete configurations at login without replacing mastery or touching groups. */
    public static void grantInitial(ServerPlayer player, List<? extends String> configured) {
        if (configured.isEmpty()) {
            return;
        }
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.initialGranted()) {
            return;
        }
        var book = data.snapshot();
        var unlocks = new HashMap<>(book.unlocks());
        boolean complete = true;
        for (String name : new LinkedHashSet<>(configured)) {
            var id = ResourceLocation.tryParse(name);
            if (name.indexOf(':') <= 0 || id == null || SpellDefinitions.get(player.registryAccess(), id).isEmpty()) {
                LOGGER.warn("Unknown or invalid initial spell '{}', retrying next login", name);
                complete = false;
                continue;
            }
            unlocks.putIfAbsent(id, SpellMastery.NOVICE);
        }
        if (unlocks.size() != book.unlocks().size()) {
            data.replace(new SpellbookSnapshot(unlocks, book.groups(), book.currentGroup()));
        }
        if (complete) {
            data.markInitialGranted();
        }
    }

    /**
     * Grants a spell at novice. Returns false for unavailable or already known spells.
     */
    public static boolean unlock(ServerPlayer player, ResourceLocation spell) {
        if (SpellDefinitions.get(player.registryAccess(), spell).isEmpty()) {
            return false;
        }
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        SpellbookSnapshot book = data.snapshot();
        if (book.unlocked(spell)) {
            return false;
        }
        var unlocks = new HashMap<>(book.unlocks());
        unlocks.put(spell, SpellMastery.NOVICE);
        data.replace(new SpellbookSnapshot(unlocks, book.groups(), book.currentGroup()));
        return true;
    }

    /** Replace an existing group or append one. Callers own combat and UI access checks. */
    public static boolean saveGroup(ServerPlayer player, int index, SpellGroup group) {
        SpellbookSnapshot book = snapshot(player);
        if (index < 0 || index > book.groups().size() || index >= SpellbookData.MAX_GROUPS) {
            return false;
        }
        var registries = player.registryAccess();
        var spells = group.slots().stream().flatMap(Optional::stream).toList();
        long required = book.unlocks().keySet().stream()
                .filter(id -> SpellDefinitions.get(registries, id).isPresent()).limit(SpellGroup.SLOTS).count();
        if (spells.size() != required || spells.stream().anyMatch(id -> book.resolve(registries, id).isEmpty())) {
            return false;
        }
        if (index < book.groups().size() && group.equals(book.groups().get(index))) {
            return true;
        }
        var groups = new ArrayList<>(book.groups());
        if (index == groups.size()) {
            groups.add(group);
        } else {
            groups.set(index, group);
        }
        player.getData(ARAttachments.SPELLBOOK).replace(new SpellbookSnapshot(book.unlocks(), groups, book.currentGroup()));
        return true;
    }

    public static boolean selectGroup(ServerPlayer player, int index) {
        var book = snapshot(player);
        if (index < 0 || index >= book.groups().size()) {
            return false;
        }
        if (index != book.currentGroup()) {
            player.getData(ARAttachments.SPELLBOOK).replace(new SpellbookSnapshot(book.unlocks(), book.groups(), index));
        }
        return true;
    }

    public static void clearForDebug(ServerPlayer player) {
        player.getData(ARAttachments.SPELLBOOK).replace(SpellbookSnapshot.EMPTY);
    }

    public static boolean setDebugStage(ServerPlayer player, ResourceLocation id, SpellMastery stage) {
        var book = snapshot(player);
        if (!book.unlocked(id) || SpellDefinitions.get(player.registryAccess(), id).isEmpty()) {
            return false;
        }
        var unlocks = new HashMap<>(book.unlocks());
        unlocks.put(id, stage);
        player.getData(ARAttachments.SPELLBOOK).replace(new SpellbookSnapshot(unlocks, book.groups(), book.currentGroup()));
        return true;
    }

    public static void tick(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.needsSync()) {
            SpellbookSnapshot current = data.snapshot();
            SpellbookStatePayload.sendTo(player, current);
            data.markSent(current);
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        if (data != null) {
            data.requestSync();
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
        data.replace(previous.snapshot());
        if (previous.initialGranted()) {
            data.markInitialGranted();
        }
    }
}
