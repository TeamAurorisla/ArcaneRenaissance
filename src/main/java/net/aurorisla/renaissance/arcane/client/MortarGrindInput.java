package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarBlockEntity;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class MortarGrindInput {
    private static final int INITIAL_INTERVAL = 10;
    private static final int FASTEST_INTERVAL = 2;

    @Nullable
    private static BlockPos target;
    @Nullable
    private static ClientLevel targetLevel;
    private static long nextGrind;
    private static int interval;
    private static boolean stopped;

    private MortarGrindInput() {
    }

    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null || game.player.isSpectator()
                || !(game.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !game.level.getBlockState(hit.getBlockPos()).is(ARBlocks.MORTAR.get())) {
            return;
        }
        if (!game.options.keyUse.isDown()) {
            clear();
            return;
        }
        if (target != null) {
            // Vanilla repeats held right-clicks every four ticks. The first click already used the block.
            event.setCanceled(true);
            event.setSwingHand(false);
        } else {
            target = hit.getBlockPos().immutable();
            targetLevel = game.level;
            interval = INITIAL_INTERVAL;
            nextGrind = game.level.getGameTime() + interval;
            stopped = game.player.isSecondaryUseActive() || !game.player.getMainHandItem().isEmpty();
        }
    }

    public static void onMouseRelease(InputEvent.MouseButton.Post event) {
        if (target != null && event.getAction() == GLFW.GLFW_RELEASE
                && Minecraft.getInstance().options.keyUse.matchesMouse(event.getButton())) {
            clear();
        }
    }

    public static void onKeyRelease(InputEvent.Key event) {
        if (target != null && event.getAction() == GLFW.GLFW_RELEASE
                && Minecraft.getInstance().options.keyUse.matches(event.getKey(), event.getScanCode())) {
            clear();
        }
    }

    public static void tick() {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null || game.level != targetLevel || !game.options.keyUse.isDown()) {
            clear();
            return;
        }
        if (target == null || stopped) {
            return;
        }
        if (game.screen != null || game.player == null || game.gameMode == null || game.player.isSpectator()
                || game.player.isSecondaryUseActive() || !game.player.getMainHandItem().isEmpty()
                || !(game.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !target.equals(hit.getBlockPos()) || !game.player.canInteractWithBlock(target, 0.0)
                || !(game.level.getBlockEntity(target) instanceof MortarBlockEntity mortar)) {
            stopped = true;
            return;
        }

        long now = game.level.getGameTime();
        if (now < nextGrind) {
            return;
        }
        if (!mortar.canGrind()) {
            stopped = true;
            return;
        }
        if (game.gameMode.useItemOn(game.player, InteractionHand.MAIN_HAND, hit).shouldSwing()) {
            game.player.swing(InteractionHand.MAIN_HAND);
        }
        interval = Math.max(FASTEST_INTERVAL, interval - 2);
        nextGrind = now + interval;
    }

    public static void clear() {
        target = null;
        targetLevel = null;
    }
}
