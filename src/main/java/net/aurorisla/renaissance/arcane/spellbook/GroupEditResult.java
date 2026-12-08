package net.aurorisla.renaissance.arcane.spellbook;

/**
 * Outcome of a spell group edit request.
 */
public enum GroupEditResult {
    OK(null),
    NO_GROUP("no_group"),
    FULL("full"),
    NOT_UNLOCKED("not_unlocked"),
    DUPLICATE("duplicate"),
    INCOMPLETE("incomplete");

    private final String messageKey;

    GroupEditResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return this.messageKey;
    }
}
