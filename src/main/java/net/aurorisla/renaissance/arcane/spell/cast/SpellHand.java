package net.aurorisla.renaissance.arcane.spell.cast;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The hand survives closing the chooser. Only a successful cast advances it. */
public record SpellHand(List<ResourceLocation> cards, Optional<ResourceLocation> previewSlot) {
    public static final int SIZE = 4;
    public static final SpellHand EMPTY = new SpellHand(List.of(), Optional.empty());

    public SpellHand {
        cards = List.copyOf(cards);
    }

    public static SpellHand draw(List<ResourceLocation> pool, RandomSource random) {
        var remaining = new ArrayList<>(pool);
        var cards = new ArrayList<ResourceLocation>();
        while (cards.size() < SIZE && !remaining.isEmpty()) {
            cards.add(remaining.remove(random.nextInt(remaining.size())));
        }
        return new SpellHand(cards, pick(remaining, random));
    }

    public SpellHand advance(int slot, List<ResourceLocation> pool, RandomSource random) {
        if (previewSlot.isEmpty()) {
            return this;
        }
        var next = new ArrayList<>(cards);
        next.set(slot, previewSlot.get());
        var remaining = new ArrayList<>(pool);
        remaining.removeAll(next);
        return new SpellHand(next, pick(remaining, random));
    }

    private static Optional<ResourceLocation> pick(List<ResourceLocation> choices, RandomSource random) {
        return choices.isEmpty() ? Optional.empty() : Optional.of(choices.get(random.nextInt(choices.size())));
    }
}
