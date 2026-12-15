package net.aurorisla.renaissance.arcane.spell;

import com.iafenvoy.saturn.data.condition.EntityCondition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;

import java.util.List;
import java.util.Optional;

/**
 * A single one-off mastery condition declared by a spell stage.
 */
public record StageCondition(ConditionMode mode, EntityCondition predicate,
                             Optional<List<CountedIngredient>> materialsIfMet) {
    public StageCondition {
        materialsIfMet = materialsIfMet.map(List::copyOf);
    }

    private static final Codec<StageCondition> CODEC = RecordCodecBuilder.<StageCondition>create(instance -> instance.group(
            ConditionMode.CODEC.fieldOf("mode").forGetter(StageCondition::mode),
            EntityCondition.CODEC.fieldOf("predicate").forGetter(StageCondition::predicate),
            CountedIngredient.CODEC.listOf(0, 64).optionalFieldOf("materials_if_met")
                    .forGetter(StageCondition::materialsIfMet)
    ).apply(instance, StageCondition::new)).validate(StageCondition::validate);

    public static Codec<StageCondition> codec() {
        return CODEC;
    }

    private static DataResult<StageCondition> validate(StageCondition condition) {
        if (condition.mode() == ConditionMode.REQUIRED && condition.materialsIfMet().isPresent()) {
            return DataResult.error(() -> "condition.materials_if_met is only valid when condition.mode is optional");
        }
        return DataResult.success(condition);
    }
}
