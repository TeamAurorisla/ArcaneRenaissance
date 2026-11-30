package net.aurorisla.renaissance.arcane.client;

import java.util.Optional;

import javax.annotation.Nullable;

import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;

/** The latest server snapshot for the local client player. */
public final class ClientManaState {
    private static @Nullable ManaSnapshot current;

    private ClientManaState() {}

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
