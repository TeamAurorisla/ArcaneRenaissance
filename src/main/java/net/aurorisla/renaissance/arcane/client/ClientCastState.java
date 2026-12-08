package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.network.CastStatePayload;

import javax.annotation.Nullable;

/**
 * The latest candidate set synced for the local player.
 */
public final class ClientCastState {
    @Nullable
    private static CastStatePayload current;

    private ClientCastState() {
    }

    @Nullable
    public static CastStatePayload current() {
        return current;
    }

    public static void update(CastStatePayload payload) {
        current = payload;
    }

    public static void clear() {
        current = null;
    }
}
