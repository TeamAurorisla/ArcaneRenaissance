package net.aurorisla.renaissance.arcane.event.spell;

import net.aurorisla.renaissance.arcane.ARConfig;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = ArcaneRenaissance.MOD_ID)
public final class SpellEvents {
    private SpellEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isAlive()) {
            SpellbookManager.tick(player);
            CastingSession.of(player).tick(player);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.grantInitial(player, ARConfig.INITIAL_SPELLS.get());
            SpellbookManager.requestSnapshot(player);
            CastingSession.of(player).clearEffects();
            CastingSession.of(player).resetTurn();
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.copyOnDeath(original, player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.requestSnapshot(player);
            CastingSession.of(player).clearEffects();
            CastingSession.of(player).resetTurn();
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.requestSnapshot(player);
            CastingSession.of(player).clearEffects();
            CastingSession.of(player).resetTurn();
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        SpellDefinitions.validateOnce(event.getPlayerList().getServer());
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        SpellDefinitions.validateOnce(event.getServer());
    }
}
