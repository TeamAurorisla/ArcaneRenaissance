package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.network.CastIntent;
import net.aurorisla.renaissance.arcane.network.CastView;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spellbook.SpellGroup;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** One hand per player. A short-lived turn authorizes at most one payment. */
public final class CastingSession {
    public static final int CHANT_TICKS = 20;
    private static final AtomicLong NEXT = new AtomicLong();
    private SpellEffects effects;
    private SpellbookSnapshot observed;
    private int groupIndex = -1;
    private SpellGroup group;
    private List<ResourceLocation> pool = List.of();
    private SpellHand hand = SpellHand.EMPTY;
    private ItemStack focus = ItemStack.EMPTY;
    private long turn;
    private long startedAt = -1;
    private int confirmed = -1;
    private boolean dirty;

    public SpellEffects effects() {
        if (effects == null) {
            effects = new SpellEffects();
        }
        return effects;
    }

    public void clearEffects() {
        effects = null;
    }

    public static CastingSession of(ServerPlayer player) {
        return player.getData(ARAttachments.CASTING);
    }

    public CastView view(ServerPlayer player) {
        return new CastView(turn, hand, startedAt, confirmed, player.getData(ARAttachments.MOMENTUM));
    }

    public void resetTurn() {
        startedAt = -1;
        confirmed = -1;
        turn = NEXT.incrementAndGet();
        dirty = true;
    }

    public void refresh(ServerPlayer player, boolean redraw) {
        SpellbookSnapshot book = SpellbookManager.snapshot(player);
        if (!redraw && book == observed) {
            return;
        }
        observed = book;
        SpellGroup current = book.groups().isEmpty() ? null : book.groups().get(book.currentGroup());
        List<ResourceLocation> available = current == null ? List.of() : current.slots().stream()
                .flatMap(Optional::stream).filter(book::unlocked)
                .filter(id -> SpellDefinitions.get(player.registryAccess(), id).isPresent()).toList();
        if (redraw || groupIndex != book.currentGroup() || !Objects.equals(group, current) || !available.equals(pool)) {
            groupIndex = book.currentGroup();
            group = current;
            pool = available;
            hand = SpellHand.draw(pool, player.getRandom());
            resetTurn();
        }
    }

    private boolean ready(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (!player.isAlive() || player.isSpectator() || !held.is(ARItems.CASTING_FOCUS.get())) {
            if (!focus.isEmpty() || startedAt >= 0) {
                focus = ItemStack.EMPTY;
                resetTurn();
            }
            return false;
        }
        if (held != focus) {
            focus = held;
            resetTurn();
        }
        refresh(player, false);
        return true;
    }

    public void input(ServerPlayer player, long id, int action) {
        if (!ready(player) || turn != id) {
            return;
        }
        if (action == CastIntent.START && startedAt < 0) {
            if (hand.cards().isEmpty()) {
                message(player, "empty");
                resetTurn();
            } else {
                startedAt = player.level().getGameTime();
                dirty = true;
            }
        } else if (startedAt >= 0 && action == CastIntent.CANCEL) {
            resetTurn();
            message(player, "cancel");
        } else if (startedAt >= 0 && confirmed < 0 && action >= 0 && action < hand.cards().size()) {
            confirmed = action;
            dirty = true;
        }
    }

    public void tick(ServerPlayer player) {
        if (effects != null) {
            effects.tick(player);
        }
        if (!ready(player)) {
            return;
        }
        long now = player.level().getGameTime();
        if (startedAt >= 0 && confirmed >= 0 && now - startedAt >= CHANT_TICKS) {
            int slot = confirmed;
            ResourceLocation spell = hand.cards().get(slot);
            resetTurn();
            SpellCasting.Result result = SpellCasting.commit(player, spell,
                    () -> hand = hand.advance(slot, pool, player.getRandom()));
            if (result == SpellCasting.Result.SUCCESS) {
                message(player, "success", Component.translatable(SpellDefinitions.nameKey(spell)));
            } else if (result == SpellCasting.Result.FAILED) {
                message(player, "failed");
            } else if (result == SpellCasting.Result.MOMENTUM) {
                message(player, "momentum");
            } else {
                message(player, result == SpellCasting.Result.MANA ? "mana" : "aim");
            }
        }
        if (dirty) {
            PacketDistributor.sendToPlayer(player, view(player));
            dirty = false;
        }
    }

    private static void message(ServerPlayer player, String key, Object... parameters) {
        player.displayClientMessage(Component.translatable("casting.arcane_renaissance." + key, parameters), true);
    }
}
