package net.aurorisla.renaissance.arcane.spell.combat;

/**
 * Spell damage is either magical (ignores armour) or physical (armour applies).
 */
public enum SpellDamageKind {
    MAGICAL("magical"),
    PHYSICAL("physical");

    private final String id;

    SpellDamageKind(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public static SpellDamageKind byId(int id) {
        SpellDamageKind[] values = values();
        return values[Math.clamp(id, 0, values.length - 1)];
    }
}
