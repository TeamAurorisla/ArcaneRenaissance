package net.aurorisla.renaissance.arcane.spell.cast;

import net.aurorisla.renaissance.arcane.network.CastStatePayload;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Server-side candidate set for one player. The pool is the ordered spell source; the first four
 * distinct spells are candidates and the next one is the preview. Casting rotates the used spell to
 * the end of the pool, which draws the replacement.
 */
public final class CastSession {
    public static final int CANDIDATES = 4;

    private final int id;
    private List<ResourceLocation> pool = List.of();
    private List<ResourceLocation> source = List.of();
    private List<ResourceLocation> candidates = List.of();
    @Nullable
    private ResourceLocation preview;
    private int selected;
    private int cooldown;
    @Nullable
    private CastStatePayload lastSent;

    public CastSession(int id) {
        this.id = id;
    }

    public int id() {
        return this.id;
    }

    public List<ResourceLocation> candidates() {
        return this.candidates;
    }

    @Nullable
    public ResourceLocation preview() {
        return this.preview;
    }

    public int selected() {
        return this.selected;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    @Nullable
    public CastStatePayload lastSent() {
        return this.lastSent;
    }

    public void setLastSent(@Nullable CastStatePayload lastSent) {
        this.lastSent = lastSent;
    }

    /**
     * Returns whether the pool source changed since the last draw.
     */
    public boolean needsRebuild(List<ResourceLocation> sourceSpells) {
        return !this.source.equals(sourceSpells);
    }

    /**
     * Replaces the pool with a new source and draws a fresh candidate set.
     */
    public void rebuild(List<ResourceLocation> sourceSpells) {
        this.source = List.copyOf(sourceSpells);
        this.pool = List.copyOf(sourceSpells);
        this.selected = 0;
        this.redraw();
    }

    /**
     * Moves the selected spell to the back of the pool and redraws.
     */
    public void advance() {
        if (this.selected < this.candidates.size()) {
            ResourceLocation used = this.candidates.get(this.selected);
            List<ResourceLocation> rotated = new ArrayList<>(this.pool);
            rotated.remove(used);
            rotated.add(used);
            this.pool = List.copyOf(rotated);
        }
        this.selected = 0;
        this.redraw();
    }

    public void cycle(int delta) {
        if (this.candidates.isEmpty()) {
            return;
        }
        int size = this.candidates.size();
        this.selected = Math.floorMod(this.selected + delta, size);
    }

    @Nullable
    public ResourceLocation selectedSpell() {
        return this.selected < this.candidates.size() ? this.candidates.get(this.selected) : null;
    }

    public CastStatePayload state(int momentum) {
        return new CastStatePayload(this.id, this.candidates, Optional.ofNullable(this.preview), this.selected,
                momentum);
    }

    private void redraw() {
        List<ResourceLocation> drawn = new ArrayList<>(CANDIDATES);
        for (ResourceLocation spell : this.pool) {
            if (drawn.size() >= CANDIDATES) {
                break;
            }
            if (!drawn.contains(spell)) {
                drawn.add(spell);
            }
        }
        this.candidates = List.copyOf(drawn);
        this.preview = this.pool.stream().filter(spell -> !drawn.contains(spell)).findFirst().orElse(null);
        if (this.selected >= this.candidates.size()) {
            this.selected = Math.max(0, this.candidates.size() - 1);
        }
    }
}
