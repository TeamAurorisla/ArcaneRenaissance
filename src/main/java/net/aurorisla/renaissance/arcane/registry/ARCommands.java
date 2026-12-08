package net.aurorisla.renaissance.arcane.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.aurorisla.renaissance.arcane.command.ArcaneCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class ARCommands {
    private ARCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> arcane = dispatcher.register(ArcaneCommands.root());
        dispatcher.register(Commands.literal("ar").redirect(arcane));
    }
}
