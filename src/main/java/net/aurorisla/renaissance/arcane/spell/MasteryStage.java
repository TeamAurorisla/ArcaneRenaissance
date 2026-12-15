package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;

import java.util.List;
import java.util.Optional;

/**
 * One advancement step of a spell. Omitted fields inherit the previous stage.
 */
public record MasteryStage(List<CountedIngredient> materials, Optional<StageCondition> condition,
                           Optional<Double> manaCost, Optional<SpellRelease> release,
                           Optional<Double> strengthScale) {
    public MasteryStage {
        materials = List.copyOf(materials);
    }

    public static final Codec<MasteryStage> CODEC = RecordCodecBuilder.<MasteryStage>create(instance -> instance.group(
            CountedIngredient.CODEC.listOf(0, 64).fieldOf("materials").forGetter(MasteryStage::materials),
            StageCondition.codec().optionalFieldOf("condition").forGetter(MasteryStage::condition),
            Codec.doubleRange(0.0, Double.MAX_VALUE).optionalFieldOf("mana_cost").forGetter(MasteryStage::manaCost),
            SpellRelease.CODEC.optionalFieldOf("release").forGetter(MasteryStage::release),
            Codec.DOUBLE.optionalFieldOf("strength_scale").forGetter(MasteryStage::strengthScale)
    ).apply(instance, MasteryStage::new)).validate(MasteryStage::validate);

    private static DataResult<MasteryStage> validate(MasteryStage stage) {
        if (stage.strengthScale().isPresent() && !Double.isFinite(stage.strengthScale().get())) {
            return DataResult.error(() -> "mastery.strength_scale must be finite");
        }
        return DataResult.success(stage);
    }
}
