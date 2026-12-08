package net.aurorisla.renaissance.arcane.event.mana;

import net.aurorisla.renaissance.arcane.mana.ManaGainContext;
import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;

/**
 * Fired on the game bus on the server thread after a balance changes or overload starts.
 */
public final class ManaChangedEvent extends Event {
    private final ServerPlayer player;
    private final ManaSnapshot before;
    private final ManaSnapshot after;
    private final Reason reason;
    private final @Nullable ManaGainContext gainContext;

    public ManaChangedEvent(ServerPlayer player, ManaSnapshot before, ManaSnapshot after, Reason reason,
                            @Nullable ManaGainContext gainContext) {
        this.player = player;
        this.before = before;
        this.after = after;
        this.reason = reason;
        this.gainContext = gainContext;
    }

    public ServerPlayer getPlayer() {
        return this.player;
    }

    public ManaSnapshot getBefore() {
        return this.before;
    }

    public ManaSnapshot getAfter() {
        return this.after;
    }

    public Reason getReason() {
        return this.reason;
    }

    @Nullable
    public ManaGainContext getGainContext() {
        return this.gainContext;
    }

    public enum Reason {
        GAIN,
        SET,
        DEDUCT,
        CONSUME,
        OVERLOAD,
        CAPACITY_CLAMP
    }
}
