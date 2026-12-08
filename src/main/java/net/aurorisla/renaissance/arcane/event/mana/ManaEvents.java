package net.aurorisla.renaissance.arcane.event.mana;

import com.iafenvoy.saturn.registry.SaturnDatapackRegistries;
import com.iafenvoy.saturn.registry.SaturnResourceKeys;
import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.mana.ManaGainContext;
import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = ArcaneRenaissance.MOD_ID)
public final class ManaEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double BASE_DYNAMIC_GAIN_PER_HIT = 1.0;

    private ManaEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isAlive()) {
            ManaManager.tick(player);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (event.getNewDamage() <= 0.0F) {
            return;
        }
        if (source.getDirectEntity() instanceof ServerPlayer player && source.is(DamageTypes.PLAYER_ATTACK)
                && event.getEntity() != player) {
            ManaGainContext context = new ManaGainContext(ManaGainContext.Source.MELEE_HIT, event.getEntity(), source);
            ManaManager.gain(player, ManaPool.DYNAMIC, BASE_DYNAMIC_GAIN_PER_HIT, context);
        }
        // Damage taken grants one dynamic point. The prototype counts every damaging hit that passes
        // through the living damage pipeline; the final filter stays with the mana design.
        if (event.getEntity() instanceof ServerPlayer victim && victim.isAlive()) {
            ManaGainContext context = new ManaGainContext(ManaGainContext.Source.DAMAGE_TAKEN, null, source);
            ManaManager.gain(victim, ManaPool.DYNAMIC, BASE_DYNAMIC_GAIN_PER_HIT, context);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaManager.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer player) {
            ManaManager.copyOverloadOnDeath(original, player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaManager.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaManager.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        int resources = SaturnDatapackRegistries
                .holders(event.getServer().registryAccess(), SaturnResourceKeys.RESOURCE)
                .toList().size();
        LOGGER.info("Loaded {} Saturn resource(s) for the mana HUD", resources);
    }
}
