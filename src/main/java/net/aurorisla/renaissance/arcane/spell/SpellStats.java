package net.aurorisla.renaissance.arcane.spell;

import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARStats;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

import java.util.HashMap;
import java.util.Map;

public final class SpellStats {
    private SpellStats() {
    }

    public static void recordCast(ServerPlayer player, ResourceLocation spell) {
        player.awardStat(Stats.CUSTOM.get(ARStats.CAST.get()));
        var counts = new HashMap<>(player.getData(ARAttachments.SPELL_CASTS));
        counts.merge(spell, 1, (old, one) -> old == Integer.MAX_VALUE ? old : old + one);
        player.setData(ARAttachments.SPELL_CASTS, Map.copyOf(counts));
    }

    public static int show(ServerPlayer player) {
        int total = player.getStats().getValue(Stats.CUSTOM.get(ARStats.CAST.get()));
        player.sendSystemMessage(Component.translatable("commands.arcane_renaissance.stats.total", total));
        player.getData(ARAttachments.SPELL_CASTS).entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> player.sendSystemMessage(Component.literal(entry.getKey() + " × " + entry.getValue())));
        return total;
    }
}
