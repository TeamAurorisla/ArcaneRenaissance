package net.aurorisla.renaissance.arcane.spell.cast;

public enum CastResult {
    SUCCESS(null),
    NO_SPELLS("no_spells"),
    UNAVAILABLE("unavailable"),
    NO_MANA("no_mana"),
    NO_MOMENTUM("no_momentum"),
    OVERLOAD_ACTIVE("overload_active"),
    COOLDOWN("cooldown");

    private final String messageKey;

    CastResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return this.messageKey;
    }
}
