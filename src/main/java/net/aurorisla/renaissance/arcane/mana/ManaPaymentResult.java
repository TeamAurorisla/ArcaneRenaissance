package net.aurorisla.renaissance.arcane.mana;

/**
 * Result of previewing or committing a mana payment.
 */
public enum ManaPaymentResult {
    NORMAL,
    OVERLOADED,
    INSUFFICIENT,
    OVERLOAD_ACTIVE,
    INVALID
}
