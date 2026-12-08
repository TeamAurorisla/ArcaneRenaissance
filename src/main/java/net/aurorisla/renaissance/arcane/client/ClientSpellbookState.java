package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;

/**
 * The latest spellbook snapshot for the local client player.
 */
public final class ClientSpellbookState {
    private static SpellbookSnapshot current = SpellbookSnapshot.EMPTY;

    private ClientSpellbookState() {
    }

    public static SpellbookSnapshot current() {
        return current;
    }

    public static void update(SpellbookSnapshot snapshot) {
        current = snapshot;
    }

    public static void clear() {
        current = SpellbookSnapshot.EMPTY;
    }
}
