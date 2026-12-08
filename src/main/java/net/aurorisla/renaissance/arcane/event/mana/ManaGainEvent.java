package net.aurorisla.renaissance.arcane.event.mana;

import net.aurorisla.renaissance.arcane.mana.ManaGainContext;
import net.aurorisla.renaissance.arcane.mana.ManaPool;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class ManaGainEvent extends Event {
    private final ServerPlayer player;
    private final ManaPool pool;
    private final ManaGainContext context;

    private ManaGainEvent(ServerPlayer player, ManaPool pool, ManaGainContext context) {
        this.player = player;
        this.pool = pool;
        this.context = context;
    }

    public ServerPlayer getPlayer() {
        return this.player;
    }

    public ManaPool getPool() {
        return this.pool;
    }

    public ManaGainContext getContext() {
        return this.context;
    }

    /**
     * Fired on the game bus on the server thread, before the gain is clamped to capacity.
     */
    public static final class Pre extends ManaGainEvent implements ICancellableEvent {
        private double amount;

        public Pre(ServerPlayer player, ManaPool pool, double amount, ManaGainContext context) {
            super(player, pool, context);
            this.amount = amount;
        }

        public double getAmount() {
            return this.amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }
    }
}
