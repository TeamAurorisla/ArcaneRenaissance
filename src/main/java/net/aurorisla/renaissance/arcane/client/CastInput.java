package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.item.StaffItem;
import net.aurorisla.renaissance.arcane.network.CastSelectPayload;
import net.aurorisla.renaissance.arcane.network.CastStatePayload;
import net.aurorisla.renaissance.arcane.network.StaffMissilePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Staff input: the scroll wheel moves the cast selection, and a left click fires the basic missile
 * when ALT is held or the aimed entity is out of melee reach.
 */
public final class CastInput {
    private CastInput() {
    }

    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.screen != null
                || !(game.player.getMainHandItem().getItem() instanceof StaffItem)) {
            return;
        }
        int delta = (int) Math.signum(event.getScrollDeltaY());
        if (delta == 0) {
            return;
        }
        CastStatePayload state = ClientCastState.current();
        if (state == null || state.candidates().size() < 2) {
            return;
        }
        event.setCanceled(true);
        PacketDistributor.sendToServer(new CastSelectPayload(state.sessionId(), delta));
    }

    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.screen != null
                || !(game.player.getMainHandItem().getItem() instanceof StaffItem)) {
            return;
        }
        if (!isAltDown() && !aimsBeyondReach(game)) {
            return;
        }
        event.setCanceled(true);
        game.player.swing(event.getHand());
        PacketDistributor.sendToServer(new StaffMissilePayload());
    }

    private static boolean isAltDown() {
        Minecraft game = Minecraft.getInstance();
        return GLFW.glfwGetKey(game.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(game.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
    }

    /**
     * The aimed entity is farther than the melee reach, so the click turns into a missile.
     */
    private static boolean aimsBeyondReach(Minecraft game) {
        Entity aimed = game.crosshairPickEntity;
        if (aimed == null || game.player == null) {
            return false;
        }
        double reach = game.player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        return game.player.distanceTo(aimed) > reach;
    }
}
