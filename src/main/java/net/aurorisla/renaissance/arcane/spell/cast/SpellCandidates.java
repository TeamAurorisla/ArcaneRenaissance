package net.aurorisla.renaissance.arcane.spell.cast;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The deal survives closing the chooser. Only a successful cast advances it. */
public record SpellCandidates(List<ResourceLocation> cards, Optional<ResourceLocation> preview) {
    public static final int SIZE = 4;
    public static final SpellCandidates EMPTY = new SpellCandidates(List.of(), Optional.empty());

    public SpellCandidates {
        cards = List.copyOf(cards);
    }

    public static SpellCandidates draw(List<ResourceLocation> pool, RandomSource random) {
        var remaining = new ArrayList<>(pool);
        var cards = new ArrayList<ResourceLocation>();
        while (cards.size() < SIZE && !remaining.isEmpty()) {
            cards.add(remaining.remove(random.nextInt(remaining.size())));
        }
        return new SpellCandidates(cards, pick(remaining, random));
    }

    public SpellCandidates advance(int slot, List<ResourceLocation> pool, RandomSource random) {
        if (preview.isEmpty()) {
            return this;
        }
        var next = new ArrayList<>(cards);
        next.set(slot, preview.get());
        var remaining = new ArrayList<>(pool);
        remaining.removeAll(next);
        return new SpellCandidates(next, pick(remaining, random));
    }

    private static Optional<ResourceLocation> pick(List<ResourceLocation> choices, RandomSource random) {
        return choices.isEmpty() ? Optional.empty() : Optional.of(choices.get(random.nextInt(choices.size())));
    }
}
