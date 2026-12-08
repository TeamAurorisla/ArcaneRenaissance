package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * The latest server snapshot for the local client player.
 */
public final class ClientManaState {
    private static @Nullable ManaSnapshot current;

    private ClientManaState() {
    }

    public static Optional<ManaSnapshot> current() {
        return Optional.ofNullable(current);
    }

    public static void update(ManaSnapshot snapshot) {
        current = snapshot;
    }

    public static void clear() {
        current = null;
    }
}
