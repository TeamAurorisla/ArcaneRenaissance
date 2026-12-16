package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPaymentResult;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.aurorisla.renaissance.arcane.mana.OverloadPolicy;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class SpellCasting {
    enum Result { SUCCESS, INVALID, MANA }

    private SpellCasting() {
    }

    static Result commit(ServerPlayer player, ResourceLocation id, Runnable advance) {
        var book = SpellbookManager.snapshot(player);
        var definition = SpellDefinitions.get(player.registryAccess(), id).orElse(null);
        if (definition == null || definition.rarity() == SpellRarity.EPIC || !book.unlocked(id)) {
            return Result.INVALID;
        }
        SpellParameters parameters = definition.resolve(book.stage(id));
        var behavior = ARSpellRegistries.behaviors().get(definition.behavior());
        var target = SpellTargeting.resolve(player, parameters.release()).orElse(null);
        if (target == null || behavior == null || !behavior.supports(target.type())
                || !behavior.canRelease(player, target)) {
            return Result.INVALID;
        }
        ManaPaymentResult payment = ManaManager.consume(player, parameters.manaCost(),
                ManaPool.DYNAMIC, OverloadPolicy.ALLOW_OVERLOAD);
        if (payment != ManaPaymentResult.NORMAL && payment != ManaPaymentResult.OVERLOADED) {
            return Result.MANA;
        }
        advance.run();
        behavior.release(player, target, parameters);
        return Result.SUCCESS;
    }
}
