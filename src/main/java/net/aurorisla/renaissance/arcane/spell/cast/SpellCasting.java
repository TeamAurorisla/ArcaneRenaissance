package net.aurorisla.renaissance.arcane.spell.cast;

import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPaymentResult;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.aurorisla.renaissance.arcane.mana.OverloadPolicy;
import net.aurorisla.renaissance.arcane.momentum.MomentumManager;
import net.aurorisla.renaissance.arcane.network.CastStatePayload;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spellstats.SpellStatsManager;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side casting session: candidate draw, selection, payment and release.
 */
public final class SpellCasting {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<UUID, CastSession> SESSIONS = new HashMap<>();
    private static final int CAST_COOLDOWN_TICKS = 10;
    private static int nextSessionId = 1;

    private SpellCasting() {
    }

    public static void tick(ServerPlayer player) {
        if (!player.isAlive()) {
            return;
        }
        CastSession session = SESSIONS.computeIfAbsent(player.getUUID(), uuid -> new CastSession(nextSessionId++));
        List<ResourceLocation> source = SpellbookManager.candidateSource(player);
        if (session.needsRebuild(source)) {
            session.rebuild(source);
        }
        CastStatePayload state = session.state(MomentumManager.value(player));
        if (!state.equals(session.lastSent())) {
            CastStatePayload.sendTo(player, state);
            session.setLastSent(state);
        }
        if (session.cooldown() > 0) {
            session.setCooldown(session.cooldown() - 1);
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        CastSession session = SESSIONS.get(player.getUUID());
        if (session != null) {
            session.setLastSent(null);
        }
    }

    /**
     * Cycles the selected candidate on the server thread.
     */
    public static void cycle(ServerPlayer player, int delta) {
        CastSession session = SESSIONS.get(player.getUUID());
        if (session != null) {
            session.cycle(delta);
        }
    }

    /**
     * Session id the client must quote in selection requests, or 0 when no session is open.
     */
    public static int sessionId(ServerPlayer player) {
        CastSession session = SESSIONS.get(player.getUUID());
        return session == null ? 0 : session.id();
    }

    /**
     * Pays for and releases the selected candidate. Candidates stay unchanged on failure.
     */
    public static CastResult cast(ServerPlayer player) {
        CastSession session = SESSIONS.get(player.getUUID());
        if (session == null || session.candidates().isEmpty()) {
            return CastResult.NO_SPELLS;
        }
        if (session.cooldown() > 0) {
            return CastResult.COOLDOWN;
        }
        ResourceLocation spellId = session.selectedSpell();
        if (spellId == null) {
            return CastResult.NO_SPELLS;
        }
        SpellDefinition definition = SpellDefinitions.get(player.level().registryAccess(), spellId).orElse(null);
        if (definition == null) {
            return CastResult.UNAVAILABLE;
        }
        SpellBehavior behavior = ARSpellRegistries.behaviors() == null ? null
                : ARSpellRegistries.behaviors().get(definition.behavior());
        if (behavior == null) {
            return CastResult.UNAVAILABLE;
        }

        SpellMastery stage = SpellbookManager.stage(player, spellId);
        int momentum = MomentumManager.value(player);
        if (definition.rarity() == SpellRarity.EPIC && momentum <= MomentumManager.EPIC_THRESHOLD) {
            return CastResult.NO_MOMENTUM;
        }
        double cost = adjustedCost(player, definition.manaCostFor(stage));
        ManaPaymentResult preview = ManaManager.previewConsumption(player, cost, ManaPool.STABLE,
                OverloadPolicy.ALLOW_OVERLOAD);
        if (preview == ManaPaymentResult.OVERLOAD_ACTIVE) {
            return CastResult.OVERLOAD_ACTIVE;
        }
        if (preview != ManaPaymentResult.NORMAL && preview != ManaPaymentResult.OVERLOADED) {
            return CastResult.NO_MANA;
        }
        ManaPaymentResult paid = ManaManager.consume(player, cost, ManaPool.STABLE, OverloadPolicy.ALLOW_OVERLOAD);
        if (paid != ManaPaymentResult.NORMAL && paid != ManaPaymentResult.OVERLOADED) {
            return CastResult.NO_MANA;
        }

        release(player, spellId, definition, behavior, stage, MomentumManager.damageMultiplier(momentum));
        MomentumManager.onCast(player, definition.rarity() == SpellRarity.EPIC);
        SpellStatsManager.recordCast(player, spellId);
        session.advance();
        session.setCooldown(CAST_COOLDOWN_TICKS);
        player.swing(InteractionHand.MAIN_HAND, true);
        return CastResult.SUCCESS;
    }

    /**
     * Releases one fixed spell from an item. Mana, cooldown and the epic gate stay with the staff path.
     */
    public static CastResult castItem(ServerPlayer player, ResourceLocation spellId, SpellMastery stage) {
        SpellDefinition definition = SpellDefinitions.get(player.level().registryAccess(), spellId).orElse(null);
        if (definition == null) {
            return CastResult.UNAVAILABLE;
        }
        SpellBehavior behavior = ARSpellRegistries.behaviors() == null ? null
                : ARSpellRegistries.behaviors().get(definition.behavior());
        if (behavior == null) {
            return CastResult.UNAVAILABLE;
        }
        release(player, spellId, definition, behavior, stage, 1.0);
        SpellStatsManager.recordCast(player, spellId);
        return CastResult.SUCCESS;
    }

    private static void release(ServerPlayer player, ResourceLocation spellId, SpellDefinition definition,
                                SpellBehavior behavior, SpellMastery stage, double momentumMultiplier) {
        try {
            behavior.release(new CastContext(player.serverLevel(), player, spellId, definition, stage,
                    momentumMultiplier));
        } catch (RuntimeException exception) {
            LOGGER.error("Spell {} failed to release", spellId, exception);
        }
    }

    /**
     * Applies magic efficiency to the base cost; rounding is still open in the design.
     */
    private static double adjustedCost(ServerPlayer player, double base) {
        double efficiency = player.getAttributeValue(ARAttributes.MAGIC_EFFICIENCY) / 100.0;
        double cost = efficiency >= 0.0 ? base / (1.0 + efficiency) : base * (1.0 - efficiency);
        return Math.max(0.0, cost);
    }

    /**
     * Drops the session on lifecycle changes so the next login or dimension draws again.
     */
    public static void reset(ServerPlayer player) {
        SESSIONS.remove(player.getUUID());
    }
}
