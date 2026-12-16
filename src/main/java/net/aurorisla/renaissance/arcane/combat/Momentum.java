package net.aurorisla.renaissance.arcane.combat;

import net.aurorisla.renaissance.arcane.spell.SpellRarity;

public final class Momentum {
    public static final int MAX = 20;
    public static final int MIN_EPIC = 5;
    private static final int NEUTRAL = 12;

    private Momentum() {
    }

    public static int afterCast(int current, SpellRarity rarity) {
        return switch (rarity) {
            case COMMON -> Math.min(MAX, current + 1);
            case RARE -> Math.min(MAX, current + 2);
            case EPIC -> 0;
        };
    }

    public static double bonus(int points) {
        int delta = points - NEUTRAL;
        return delta < 0 ? 0.5 * delta / (NEUTRAL - MIN_EPIC) : 0.25 * delta / (MAX - NEUTRAL);
    }
}
