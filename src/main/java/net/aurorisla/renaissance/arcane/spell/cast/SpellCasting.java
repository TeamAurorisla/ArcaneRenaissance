package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPaymentResult;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.aurorisla.renaissance.arcane.mana.OverloadPolicy;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext.Origin;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public final class SpellCasting {
    enum Result { SUCCESS, INVALID, MANA, MOMENTUM }

    private SpellCasting() {
    }

    private record Release(SpellBehavior behavior, SpellTargeting target, SpellCastContext cast) {
        void execute(ServerPlayer player) {
            behavior.release(player, target, cast);
        }
    }

    @javax.annotation.Nullable
    private static Release prepare(ServerPlayer player, ResourceLocation id, SpellDefinition definition,
                                   SpellMastery stage, Origin origin, int momentum) {
        SpellParameters parameters = definition.resolve(stage);
        var behavior = ARSpellRegistries.behaviors().get(definition.behavior());
        var target = SpellTargeting.resolve(player, parameters.release()).orElse(null);
        if (target == null || behavior == null || !behavior.supports(target.type())
                || !behavior.canRelease(player, target)) {
            return null;
        }
        return new Release(behavior, target,
                SpellCastContext.snapshot(player, id, definition, origin, parameters, momentum));
    }

    public static boolean demonstrate(ServerPlayer player, ResourceLocation id, SpellDefinition definition) {
        var stage = SpellbookManager.snapshot(player).unlocks().getOrDefault(id, SpellMastery.NOVICE);
        var release = prepare(player, id, definition, stage, Origin.DEMONSTRATION, 0);
        if (release == null) {
            return false;
        }
        release.execute(player);
        return true;
    }

    /** Returns remaining ticks on rejection, -1 for invalid input, or zero on success. */
    public static long useCard(ServerPlayer player, ResourceLocation id, SpellDefinition definition) {
        if (!player.isAlive() || player.isSpectator() || definition.cardCooldownTicks() <= 0) {
            return -1;
        }
        long now = player.level().getGameTime();
        var cooldowns = player.getData(ARAttachments.CARD_COOLDOWNS);
        long expires = cooldowns.getOrDefault(id, 0L);
        if (expires > now) {
            return expires - now;
        }
        var release = prepare(player, id, definition, SpellMastery.NOVICE, Origin.CARD, 0);
        if (release == null) {
            return -1;
        }
        var updated = new HashMap<>(cooldowns);
        updated.values().removeIf(end -> end <= now);
        updated.put(id, now + definition.cardCooldownTicks());
        player.setData(ARAttachments.CARD_COOLDOWNS, Map.copyOf(updated));
        release.execute(player);
        return 0;
    }

    static Result commit(ServerPlayer player, ResourceLocation id, Runnable advance) {
        var book = SpellbookManager.snapshot(player);
        var definition = SpellDefinitions.get(player.registryAccess(), id).orElse(null);
        if (definition == null || !book.unlocked(id)) {
            return Result.INVALID;
        }
        int momentum = player.getData(ARAttachments.MOMENTUM);
        if (definition.rarity() == SpellRarity.EPIC && momentum < Momentum.MIN_EPIC) {
            return Result.MOMENTUM;
        }
        var release = prepare(player, id, definition, book.stage(id), Origin.NORMAL, momentum);
        if (release == null) {
            return Result.INVALID;
        }
        ManaPaymentResult payment = ManaManager.consume(player, release.cast().parameters().manaCost(),
                ManaPool.DYNAMIC, OverloadPolicy.ALLOW_OVERLOAD);
        if (payment != ManaPaymentResult.NORMAL && payment != ManaPaymentResult.OVERLOADED) {
            return Result.MANA;
        }
        player.setData(ARAttachments.MOMENTUM, Momentum.afterCast(momentum, definition.rarity()));
        advance.run();
        release.execute(player);
        return Result.SUCCESS;
    }
}
