package net.aurorisla.renaissance.arcane.spellbook;

/**
 * Outcome of a mastery advancement request.
 */
public enum MasteryResult {
    OK(null),
    NO_SPELL("no_spell"),
    LOCKED("locked"),
    MAX("max"),
    CONDITION("condition"),
    MATERIALS("materials");

    private final String messageKey;

    MasteryResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return this.messageKey;
    }
}
