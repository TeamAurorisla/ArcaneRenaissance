package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.aurorisla.renaissance.arcane.network.CastIntent;
import net.aurorisla.renaissance.arcane.network.CastView;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCastContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class CastingHud {
    private static CastView view;
    private static int selected;
    private static boolean choosing;
    private static boolean submitted;
    private static boolean held;
    private static boolean suppressAttack;

    private CastingHud() {
    }

    public static void update(CastView next) {
        if (view == null || next.turn() != view.turn()) {
            selected = 0;
            choosing = false;
            submitted = false;
        }
        view = next;
    }

    public static void clear() {
        view = null;
        choosing = submitted = held = suppressAttack = false;
    }

    private static boolean equipped(Minecraft mc) {
        return mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()
                && mc.player.getMainHandItem().is(ARItems.CASTING_FOCUS.get());
    }

    public static boolean onInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!equipped(mc)) {
            return false;
        }
        if (event.isAttack() && (choosing || submitted || suppressAttack)) {
            if (!suppressAttack) {
                suppressAttack = true;
                cancel();
            }
        } else if (event.isUseItem()) {
            if (!held && !submitted && view != null && event.getHand() == InteractionHand.MAIN_HAND) {
                held = true;
                choosing = !view.hand().cards().isEmpty();
                send(CastIntent.START);
            }
        } else {
            return false;
        }
        event.setSwingHand(false);
        event.setCanceled(true);
        return true;
    }

    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (choosing && view != null && event.getScrollDeltaY() != 0) {
            int direction = event.getScrollDeltaY() > 0 ? -1 : 1;
            selected = Math.floorMod(selected + direction, view.hand().cards().size());
            event.setCanceled(true);
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyAttack.isDown()) {
            suppressAttack = false;
        }
        if (!equipped(mc) || mc.screen != null || !mc.isWindowActive()) {
            if (mc.getConnection() != null && (choosing || submitted)) {
                cancel();
            }
            held = mc.options.keyUse.isDown();
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            held = false;
            if (choosing) {
                choosing = false;
                submitted = true;
                send(selected);
            }
        }
    }

    private static void cancel() {
        send(CastIntent.CANCEL);
        choosing = submitted = false;
    }

    private static void send(int action) {
        PacketDistributor.sendToServer(new CastIntent(view.turn(), action));
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (view == null || !equipped(mc) || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        boolean open = choosing || submitted;
        int center = graphics.guiWidth() / 2;
        int width = Math.min(open ? 80 : 60, (graphics.guiWidth() - 22) / 5);
        int top = graphics.guiHeight() - (open ? 112 : 98);
        graphics.drawCenteredString(mc.font, Component.translatable("casting.arcane_renaissance.points",
                view.momentum(), Momentum.MAX), center, top - 29, 0xFFDB89);
        var cards = view.hand().cards();
        if (cards.isEmpty()) {
            graphics.drawCenteredString(mc.font, Component.translatable("casting.arcane_renaissance.empty"),
                    center, top, 0xFAD9AD);
            return;
        }
        int left = center - width * 2;
        if (view.hand().previewSlot().isPresent()) {
            left = Math.min(left, graphics.guiWidth() - 5 * width - 10);
        }
        for (int i = 0; i < 4; i++) {
            int x = left + width * i;
            boolean active = open && selected == i;
            graphics.fill(x, top, x + width - 2, top + 25, active ? 0xEE345769 : 0xCC111923);
            graphics.fill(x, top, x + width - 2, top + 2, active ? 0xFFFFDB89 : 0xFF557286);
            if (i < cards.size()) {
                ResourceLocation id = cards.get(i);
                if (SpellDefinitions.get(mc.player.registryAccess(), id)
                        .filter(def -> def.rarity() == SpellRarity.EPIC).isPresent()) {
                    int edge = x + (width - 2) * view.momentum() / Momentum.MAX;
                    int color = view.momentum() < Momentum.MIN_EPIC ? 0xFF907441 : 0xFFFFD354;
                    graphics.renderOutline(x, top, width - 2, 25, color);
                    graphics.fill(x, top + 22, edge, top + 24, 0xFFFFD354);
                }
                label(graphics, id, x, top + 5, width);
                String cost = ClientSpellbookState.current().resolve(mc.player.registryAccess(), id)
                        .map(params -> ManaText.formatAmount(SpellCastContext.manaCost(mc.player, params.manaCost()))).orElse("?");
                graphics.drawCenteredString(mc.font, cost, x + width / 2, top + 15, 0x8CE6FF);
            }
        }
        if (view.hand().previewSlot().isPresent()) {
            int x = left + width * 4 + 6;
            graphics.fill(x, top + 2, x + width - 2, top + 25, 0xAB182129);
            graphics.drawCenteredString(mc.font, Component.translatable("casting.arcane_renaissance.next"),
                    x + width / 2, top + 5, 0xABB9CC);
            label(graphics, view.hand().previewSlot().get(), x, top + 15, width);
        }
        int ticks = view.startedAt() < 0 ? 0 : (int) Math.clamp(mc.level.getGameTime() - view.startedAt(),
                0L, (long) CastingSession.CHANT_TICKS);
        if (open) {
            graphics.fill(left, top - 5, left + 4 * width - 2, top - 2, 0xBB14191F);
            graphics.fill(left, top - 5, left + (4 * width - 2) * ticks / CastingSession.CHANT_TICKS,
                    top - 2, 0xFFFFDB89);
            String aim = mc.hitResult instanceof EntityHitResult hit ? hit.getEntity().getName().getString()
                    : mc.hitResult == null ? "-" : mc.hitResult.getType().name();
            graphics.drawString(mc.font, "Cast " + ticks + "/20  #" + (selected + 1) + "  Aim " + aim,
                    6, 98, 0xFFDB89);
        }
        String state = submitted ? "waiting" : choosing ? "ready" : "idle";
        graphics.drawCenteredString(mc.font, Component.translatable("casting.arcane_renaissance." + state),
                center, top - 17, 0xEEEEEE);
    }

    private static void label(GuiGraphics graphics, ResourceLocation id, int x, int y, int width) {
        var font = Minecraft.getInstance().font;
        String name = Component.translatable(SpellDefinitions.nameKey(id)).getString();
        graphics.drawCenteredString(font, font.plainSubstrByWidth(name, width - 5), x + width / 2, y, 0xFFFFFF);
    }
}
