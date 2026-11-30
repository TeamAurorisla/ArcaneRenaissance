package net.aurorisla.renaissance.arcane.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.aurorisla.renaissance.arcane.mana.ManaManager;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;
import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ArcaneCommands {
    private static final int OP_PERMISSION = 2;
    private static final SimpleCommandExceptionType DEAD_PLAYER = new SimpleCommandExceptionType(
            Component.translatable("commands.arcane_renaissance.mana.dead_player"));

    private ArcaneCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> root() {
        return Commands.literal("arcane").then(Commands.literal("mana")
                .executes(ctx -> query(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("get")
                        .executes(ctx -> query(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(OP_PERMISSION))
                                .executes(ctx -> query(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(OP_PERMISSION))
                        .then(setPool("stable", ManaPool.STABLE))
                        .then(setPool("dynamic", ManaPool.DYNAMIC))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> setPool(String name, ManaPool pool) {
        return Commands.literal(name).then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0))
                .executes(ctx -> set(ctx.getSource(), ctx.getSource().getPlayerOrException(), pool,
                        DoubleArgumentType.getDouble(ctx, "amount")))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), pool,
                                DoubleArgumentType.getDouble(ctx, "amount")))));
    }

    private static int query(CommandSourceStack source, ServerPlayer target) {
        ManaSnapshot snapshot = ManaManager.snapshot(target);
        sendState(source, target, snapshot, "commands.arcane_renaissance.mana.get", false);
        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandSourceStack source, ServerPlayer target, ManaPool pool, double amount)
            throws CommandSyntaxException {
        if (!target.isAlive()) {
            throw DEAD_PLAYER.create();
        }
        ManaSnapshot snapshot = ManaManager.set(target, pool, amount);
        sendState(source, target, snapshot, "commands.arcane_renaissance.mana.set", true);
        return Command.SINGLE_SUCCESS;
    }

    private static void sendState(CommandSourceStack source, ServerPlayer target, ManaSnapshot snapshot, String key,
                                  boolean broadcastToOps) {
        source.sendSuccess(() -> Component.translatable(key, target.getDisplayName(), ManaText.stable(snapshot),
                ManaText.dynamic(snapshot)), broadcastToOps);
    }
}
