package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Datapack spell definition. The registry id is the spell id used by scrolls, the spellbook and the
 * casting session.
 */
public record SpellDefinition(ResourceLocation school, SpellCategory category, SpellRarity rarity,
                              SpellVisibility visibility, SpellRelease release, double manaCost,
                              double strengthScale, ResourceLocation behavior,
                              Map<SpellMastery, MasteryStage> mastery) {
    private static final Codec<Double> MANA_COST = Codec.doubleRange(0.0, Double.MAX_VALUE);

    public static final Codec<SpellDefinition> CODEC = RecordCodecBuilder.<SpellDefinition>create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("school").forGetter(SpellDefinition::school),
            SpellCategory.CODEC.fieldOf("category").forGetter(SpellDefinition::category),
            SpellRarity.CODEC.fieldOf("rarity").forGetter(SpellDefinition::rarity),
            SpellVisibility.CODEC.optionalFieldOf("visibility", SpellVisibility.VISIBLE)
                    .forGetter(SpellDefinition::visibility),
            SpellRelease.CODEC.fieldOf("release").forGetter(SpellDefinition::release),
            MANA_COST.fieldOf("mana_cost").forGetter(SpellDefinition::manaCost),
            Codec.DOUBLE.optionalFieldOf("strength_scale", 0.0).forGetter(SpellDefinition::strengthScale),
            ResourceLocation.CODEC.fieldOf("behavior").forGetter(SpellDefinition::behavior),
            Codec.unboundedMap(SpellMastery.CODEC, MasteryStage.CODEC).optionalFieldOf("mastery", Map.of())
                    .forGetter(SpellDefinition::mastery)
    ).apply(instance, SpellDefinition::new)).validate(SpellDefinition::validate);

    /**
     * Highest configured stage, or novice when no mastery stage is declared.
     */
    public SpellMastery maxMastery() {
        return SpellMastery.values()[this.maxMasteryOrdinal()];
    }

    public int maxMasteryOrdinal() {
        int max = 0;
        for (SpellMastery stage : this.mastery.keySet()) {
            max = Math.max(max, stage.ordinal());
        }
        return max;
    }

    /**
     * Effective mana cost at a stage: the newest override at or below it, else the base value.
     */
    public double manaCostFor(SpellMastery stage) {
        for (int index = stage.ordinal(); index > 0; --index) {
            MasteryStage candidate = this.mastery.get(SpellMastery.values()[index]);
            if (candidate != null && candidate.manaCost().isPresent()) {
                return candidate.manaCost().get();
            }
        }
        return this.manaCost;
    }

    /**
     * Effective strength scale at a stage: the newest override at or below it, else the base value.
     */
    public double strengthScaleFor(SpellMastery stage) {
        for (int index = stage.ordinal(); index > 0; --index) {
            MasteryStage candidate = this.mastery.get(SpellMastery.values()[index]);
            if (candidate != null && candidate.strengthScale().isPresent()) {
                return candidate.strengthScale().get();
            }
        }
        return this.strengthScale;
    }

    /**
     * Effective release at a stage: the newest override at or below it, else the base value.
     */
    public SpellRelease releaseFor(SpellMastery stage) {
        for (int index = stage.ordinal(); index > 0; --index) {
            MasteryStage candidate = this.mastery.get(SpellMastery.values()[index]);
            if (candidate != null && candidate.release().isPresent()) {
                return candidate.release().get();
            }
        }
        return this.release;
    }

    private static DataResult<SpellDefinition> validate(SpellDefinition definition) {
        if (!Double.isFinite(definition.strengthScale())) {
            return DataResult.error(() -> "strength_scale must be finite");
        }
        for (SpellMastery stage : definition.mastery.keySet()) {
            if (stage.isBaseStage()) {
                return DataResult.error(() -> "mastery must not declare the novice stage; novice uses the top-level fields");
            }
        }
        for (int index = 1; index <= definition.maxMasteryOrdinal(); ++index) {
            SpellMastery required = SpellMastery.values()[index];
            if (!definition.mastery.containsKey(required)) {
                return DataResult.error(() -> "mastery stages must be contiguous starting at adept; missing "
                        + required.getSerializedName());
            }
        }
        return DataResult.success(definition);
    }
}
