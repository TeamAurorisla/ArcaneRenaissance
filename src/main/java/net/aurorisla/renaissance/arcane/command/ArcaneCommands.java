package net.aurorisla.renaissance.arcane.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.aurorisla.renaissance.arcane.mana.*;
import net.aurorisla.renaissance.arcane.momentum.MomentumData;
import net.aurorisla.renaissance.arcane.momentum.MomentumManager;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spellstats.SpellStatsManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class ArcaneCommands {
    private static final int OP_PERMISSION = 2;
    private static final String MANA_MESSAGE = "commands.arcane_renaissance.mana.";
    private static final SimpleCommandExceptionType DEAD_PLAYER = new SimpleCommandExceptionType(
            Component.translatable(MANA_MESSAGE + "dead_player"));
    private static final ManaGainContext COMMAND_GAIN = new ManaGainContext(ManaGainContext.Source.EXTERNAL, null, null);

    private ArcaneCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> root() {
        LiteralArgumentBuilder<CommandSourceStack> momentumSet = Commands.literal("set")
                .requires(source -> source.hasPermission(OP_PERMISSION))
                .then(Commands.argument("value", IntegerArgumentType.integer(0, MomentumData.MAX))
                        .executes(ctx -> setMomentum(ctx.getSource(), ctx.getSource().getPlayerOrException(),
                                IntegerArgumentType.getInteger(ctx, "value"))));
        LiteralArgumentBuilder<CommandSourceStack> momentum = Commands.literal("momentum")
                .executes(ctx -> momentum(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(momentumSet);

        LiteralArgumentBuilder<CommandSourceStack> mana = Commands.literal("mana")
                .executes(ctx -> query(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("get")
                        .executes(ctx -> query(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(OP_PERMISSION))
                                .executes(ctx -> query(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(poolCommand("set", ArcaneCommands::set))
                .then(poolCommand("add", ArcaneCommands::add))
                .then(poolCommand("deduct", ArcaneCommands::deduct))
                .then(poolCommand("consume", ArcaneCommands::consume))
                .then(Commands.literal("overload")
                        .requires(source -> source.hasPermission(OP_PERMISSION))
                        .executes(ctx -> overload(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> overload(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(momentum);
        LiteralArgumentBuilder<CommandSourceStack> stats = Commands.literal("stats")
                .executes(ctx -> stats(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> stats(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))));
        return Commands.literal("arcane").then(mana).then(stats);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> poolCommand(String name, PoolCommand command) {
        return Commands.literal(name)
                .requires(source -> source.hasPermission(OP_PERMISSION))
                .then(poolArgument("stable", ManaPool.STABLE, command))
                .then(poolArgument("dynamic", ManaPool.DYNAMIC, command));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> poolArgument(String name, ManaPool pool, PoolCommand command) {
        return Commands.literal(name).then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0))
                .executes(ctx -> command.run(ctx.getSource(), ctx.getSource().getPlayerOrException(), pool,
                        DoubleArgumentType.getDouble(ctx, "amount")))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> command.run(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), pool,
                                DoubleArgumentType.getDouble(ctx, "amount")))));
    }

    private static int query(CommandSourceStack source, ServerPlayer target) {
        ManaSnapshot snapshot = ManaManager.snapshot(target);
        sendState(source, target, snapshot, MANA_MESSAGE + "get", false);
        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandSourceStack source, ServerPlayer target, ManaPool pool, double amount)
            throws CommandSyntaxException {
        requireAlive(target);
        ManaSnapshot snapshot = ManaManager.set(target, pool, amount);
        sendState(source, target, snapshot, MANA_MESSAGE + "set", true);
        return Command.SINGLE_SUCCESS;
    }

    private static int add(CommandSourceStack source, ServerPlayer target, ManaPool pool, double amount)
            throws CommandSyntaxException {
        requireAlive(target);
        double added = ManaManager.gain(target, pool, amount, COMMAND_GAIN);
        sendAdjustment(source, target, added, MANA_MESSAGE + "add");
        return Command.SINGLE_SUCCESS;
    }

    private static int deduct(CommandSourceStack source, ServerPlayer target, ManaPool pool, double amount)
            throws CommandSyntaxException {
        requireAlive(target);
        double deducted = ManaManager.deduct(target, pool, amount);
        sendAdjustment(source, target, deducted, MANA_MESSAGE + "deduct");
        return Command.SINGLE_SUCCESS;
    }

    private static int consume(CommandSourceStack source, ServerPlayer target, ManaPool first, double amount)
            throws CommandSyntaxException {
        requireAlive(target);
        ManaPaymentResult result = ManaManager.consume(target, amount, first, OverloadPolicy.ALLOW_OVERLOAD);
        String key = MANA_MESSAGE + switch (result) {
            case NORMAL -> "consume";
            case OVERLOADED -> "overloaded";
            case INSUFFICIENT -> "insufficient";
            case OVERLOAD_ACTIVE -> "overload_active";
            case INVALID -> "invalid_payment";
        };
        if (result == ManaPaymentResult.NORMAL || result == ManaPaymentResult.OVERLOADED) {
            sendState(source, target, ManaManager.snapshot(target), key, true);
            return Command.SINGLE_SUCCESS;
        }

        source.sendFailure(Component.translatable(key, target.getDisplayName()));
        return 0;
    }

    private static int overload(CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        double cost = ManaManager.snapshot(target).total() + 1.0;
        return consume(source, target, ManaPool.STABLE, cost);
    }

    private static int momentum(CommandSourceStack source, ServerPlayer target) {
        source.sendSuccess(() -> Component.translatable("commands.arcane_renaissance.momentum.get",
                target.getDisplayName(), MomentumManager.value(target), MomentumData.MAX), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int setMomentum(CommandSourceStack source, ServerPlayer target, int value) {
        MomentumManager.set(target, value);
        source.sendSuccess(() -> Component.translatable("commands.arcane_renaissance.momentum.set",
                target.getDisplayName(), MomentumManager.value(target), MomentumData.MAX), true);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * Prints the per-spell cast and mastery counters of one player.
     */
    private static int stats(CommandSourceStack source, ServerPlayer target) {
        Map<ResourceLocation, Integer> casts = SpellStatsManager.casts(target);
        Map<ResourceLocation, Integer> mastery = SpellStatsManager.mastery(target);
        if (casts.isEmpty() && mastery.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.arcane_renaissance.stats.empty",
                    target.getDisplayName()), false);
            return Command.SINGLE_SUCCESS;
        }
        source.sendSuccess(() -> Component.translatable("commands.arcane_renaissance.stats.header",
                target.getDisplayName()), false);
        Set<ResourceLocation> spells = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
        spells.addAll(casts.keySet());
        spells.addAll(mastery.keySet());
        for (ResourceLocation spell : spells) {
            source.sendSuccess(() -> Component.translatable("commands.arcane_renaissance.stats.line",
                    Component.translatable(SpellDefinitions.nameKey(spell)),
                    casts.getOrDefault(spell, 0), mastery.getOrDefault(spell, 0)), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static void requireAlive(ServerPlayer target) throws CommandSyntaxException {
        if (!target.isAlive()) {
            throw DEAD_PLAYER.create();
        }
    }

    private static void sendAdjustment(CommandSourceStack source, ServerPlayer target, double changed, String key) {
        ManaSnapshot snapshot = ManaManager.snapshot(target);
        source.sendSuccess(() -> Component.translatable(key, target.getDisplayName(), ManaText.formatAmount(changed),
                ManaText.stable(snapshot), ManaText.dynamic(snapshot)), true);
    }

    private static void sendState(CommandSourceStack source, ServerPlayer target, ManaSnapshot snapshot, String key,
                                  boolean broadcastToOps) {
        source.sendSuccess(() -> Component.translatable(key, target.getDisplayName(), ManaText.stable(snapshot),
                ManaText.dynamic(snapshot)), broadcastToOps);
    }

    @FunctionalInterface
    private interface PoolCommand {
        int run(CommandSourceStack source, ServerPlayer target, ManaPool pool, double amount) throws CommandSyntaxException;
    }
}
