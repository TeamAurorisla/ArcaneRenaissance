package net.aurorisla.renaissance.arcane.spell;

/** Effective stage and common parameters for a single spell definition. */
public record SpellParameters(SpellMastery stage, double manaCost, double strengthScale, SpellRelease release) {
}
