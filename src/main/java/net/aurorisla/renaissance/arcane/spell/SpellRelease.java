package net.aurorisla.renaissance.arcane.spell;

import com.iafenvoy.saturn.data.ability.TargetSelector;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

/**
 * Where a spell takes effect and which Saturn selector locks its initial target.
 */
public record SpellRelease(SpellReleaseType type, Optional<TargetSelector> targetSelector) {
    public static final Codec<SpellRelease> CODEC = RecordCodecBuilder.<SpellRelease>create(instance -> instance.group(
            SpellReleaseType.CODEC.fieldOf("type").forGetter(SpellRelease::type),
            TargetSelector.CODEC.optionalFieldOf("target_selector").forGetter(SpellRelease::targetSelector)
    ).apply(instance, SpellRelease::new)).validate(SpellRelease::validate);

    public static SpellRelease of(SpellReleaseType type) {
        return new SpellRelease(type, Optional.empty());
    }

    public static SpellRelease targeted(SpellReleaseType type, TargetSelector selector) {
        return new SpellRelease(type, Optional.of(selector));
    }

    private static DataResult<SpellRelease> validate(SpellRelease release) {
        if (release.type.requiresTargetSelector() && release.targetSelector.isEmpty()) {
            return DataResult.error(() -> "release.target_selector is required by release type "
                    + release.type.getSerializedName());
        }
        if (!release.type.requiresTargetSelector() && release.targetSelector.isPresent()) {
            return DataResult.error(() -> "release.target_selector is not used by release type "
                    + release.type.getSerializedName());
        }
        return DataResult.success(release);
    }
}
