package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPaymentResult;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.aurorisla.renaissance.arcane.mana.OverloadPolicy;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class SpellCasting {
    enum Result { SUCCESS, INVALID, MANA }

    private SpellCasting() {
    }

    private record Release(SpellBehavior behavior, SpellTargeting target, SpellParameters parameters) {
        void execute(ServerPlayer player) {
            behavior.release(player, target, parameters);
        }
    }

    @javax.annotation.Nullable
    private static Release prepare(ServerPlayer player, SpellDefinition definition, SpellMastery stage) {
        SpellParameters parameters = definition.resolve(stage);
        var behavior = ARSpellRegistries.behaviors().get(definition.behavior());
        var target = SpellTargeting.resolve(player, parameters.release()).orElse(null);
        if (target == null || behavior == null || !behavior.supports(target.type())
                || !behavior.canRelease(player, target)) {
            return null;
        }
        return new Release(behavior, target, parameters);
    }

    public static boolean demonstrate(ServerPlayer player, ResourceLocation id, SpellDefinition definition) {
        var stage = SpellbookManager.snapshot(player).unlocks().getOrDefault(id, SpellMastery.NOVICE);
        var release = prepare(player, definition, stage);
        if (release == null) {
            return false;
        }
        release.execute(player);
        return true;
    }

    static Result commit(ServerPlayer player, ResourceLocation id, Runnable advance) {
        var book = SpellbookManager.snapshot(player);
        var definition = SpellDefinitions.get(player.registryAccess(), id).orElse(null);
        if (definition == null || definition.rarity() == SpellRarity.EPIC || !book.unlocked(id)) {
            return Result.INVALID;
        }
        var release = prepare(player, definition, book.stage(id));
        if (release == null) {
            return Result.INVALID;
        }
        ManaPaymentResult payment = ManaManager.consume(player, release.parameters().manaCost(),
                ManaPool.DYNAMIC, OverloadPolicy.ALLOW_OVERLOAD);
        if (payment != ManaPaymentResult.NORMAL && payment != ManaPaymentResult.OVERLOADED) {
            return Result.MANA;
        }
        advance.run();
        release.execute(player);
        return Result.SUCCESS;
    }
}
