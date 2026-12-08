package net.aurorisla.renaissance.arcane.event.spell;

import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.momentum.MomentumManager;
import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCasting;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageKind;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageTypes;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.aurorisla.renaissance.arcane.staff.StaffMaterial;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = ArcaneRenaissance.MOD_ID)
public final class SpellEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    private SpellEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isAlive()) {
            SpellbookManager.tick(player);
            SpellCasting.tick(player);
            MomentumManager.tick(player);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.grantInitial(player);
            SpellbookManager.ensureGroup(player);
            SpellbookManager.requestSnapshot(player);
            SpellCasting.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellCasting.reset(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.copyOnDeath(original, player);
            SpellCasting.reset(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.requestSnapshot(player);
            SpellCasting.reset(player);
            SpellCasting.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellbookManager.requestSnapshot(player);
            SpellCasting.reset(player);
            SpellCasting.requestSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        SpellDefinitions.validateOnce(event.getPlayerList().getServer());
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        SpellDefinitions.validateOnce(event.getServer());
        Registry<DamageType> damageTypes = event.getServer().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        int bound = 0;
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            for (SpellDamageKind kind : SpellDamageKind.values()) {
                if (damageTypes.containsKey(SpellDamageTypes.key(school, kind))) {
                    ++bound;
                }
            }
        }
        LOGGER.info("Bound {} spell damage type(s)", bound);
        int inscriberRecipes = event.getServer().getRecipeManager()
                .getAllRecipesFor(ARRecipeTypes.INSCRIBER.get()).size();
        LOGGER.info("Loaded {} inscriber recipe(s)", inscriberRecipes);
        int concentratorRecipes = event.getServer().getRecipeManager()
                .getAllRecipesFor(ARRecipeTypes.CONCENTRATOR.get()).size();
        LOGGER.info("Loaded {} concentrator recipe(s)", concentratorRecipes);
        StaffMaterial gold = Items.GOLD_INGOT.builtInRegistryHolder().getData(ARDataMaps.STAFF_MATERIAL);
        LOGGER.info("Staff material map bound: {}", gold != null);
        int runes = event.getServer().registryAccess().registryOrThrow(ARSpellRegistries.RUNE).size();
        LOGGER.info("Loaded {} rune(s)", runes);
    }
}
