package net.aurorisla.renaissance.arcane.spellstats;

import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * Counters are only written on a settled cast or a settled mastery upgrade; failures, cancels and
 * expired requests never reach these calls.
 */
public final class SpellStatsManager {
    private SpellStatsManager() {
    }

    public static void recordCast(ServerPlayer player, ResourceLocation spell) {
        player.getData(ARAttachments.SPELL_STATS).addCast(spell);
    }

    public static void recordMastery(ServerPlayer player, ResourceLocation spell) {
        player.getData(ARAttachments.SPELL_STATS).addMastery(spell);
    }

    public static Map<ResourceLocation, Integer> casts(ServerPlayer player) {
        return player.getData(ARAttachments.SPELL_STATS).casts();
    }

    public static Map<ResourceLocation, Integer> mastery(ServerPlayer player) {
        return player.getData(ARAttachments.SPELL_STATS).mastery();
    }
}
