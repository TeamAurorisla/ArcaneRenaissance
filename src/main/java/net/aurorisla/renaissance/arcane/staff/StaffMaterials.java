package net.aurorisla.renaissance.arcane.staff;

import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Material lookup and attribute computation. Combination parameters (stability, coupling,
 * proficiency) are not part of the first pass.
 */
public final class StaffMaterials {
    private static final double SPEED_MIN = 0.6;
    private static final double SPEED_MAX = 2.6;
    private static final double SOFT_CAP = 1.5;

    private StaffMaterials() {
    }

    @Nullable
    public static StaffMaterial get(ItemStack stack) {
        return stack.isEmpty() ? null : stack.getItemHolder().getData(ARDataMaps.STAFF_MATERIAL);
    }

    public static boolean validFor(ItemStack stack, StaffPart part) {
        StaffMaterial material = get(stack);
        return material != null && material.parts().contains(part);
    }

    /**
     * Weighted average of the four parts, then the per-attribute curves.
     */
    public static StaffAttributes compute(List<ItemStack> parts) {
        double durability = 0.0;
        double melee = 0.0;
        double missile = 0.0;
        double spellPower = 0.0;
        double efficiency = 0.0;
        double attackSpeed = 0.0;
        Map<ResourceLocation, Double> affinityScores = new HashMap<>();

        StaffPart[] partTypes = StaffPart.values();
        for (int index = 0; index < partTypes.length && index < parts.size(); index++) {
            StaffPart part = partTypes[index];
            StaffMaterial material = get(parts.get(index));
            if (material == null) {
                continue;
            }
            durability += part.durabilityWeight() * material.durability();
            melee += part.meleeWeight() * material.melee();
            missile += part.missileWeight() * material.missile();
            spellPower += part.spellPowerWeight() * material.spellPower();
            efficiency += part.efficiencyWeight() * material.efficiency();
            attackSpeed += part.attackSpeedWeight() * material.attackSpeed();
            material.affinities().forEach((school, value) ->
                    affinityScores.merge(school, part.affinityWeight() * value, Double::sum));
        }

        Map<ResourceLocation, Double> affinities = new HashMap<>();
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            double score = affinityScores.getOrDefault(school, 0.0);
            if (score != 0.0) {
                affinities.put(school, softCap(score));
            }
        }
        return new StaffAttributes(Math.max(1, (int) Math.round(durability)), melee, missile + 1.0,
                curve(spellPower), softCap(efficiency), speed(attackSpeed), affinities);
    }

    /**
     * Spell power: quadratic on the negative side, linear on the positive side, in fractions.
     */
    private static double curve(double score) {
        double value = score / 100.0;
        return value < 0.0 ? -(value * value) : value;
    }

    /**
     * Efficiency and affinity: quadratic when negative, soft capped at +150% when positive.
     */
    private static double softCap(double score) {
        double value = score / 100.0;
        return value < 0.0 ? -(value * value) : SOFT_CAP * value / (1.0 + value);
    }

    private static double speed(double score) {
        double value = Math.clamp(score, 0.0, 100.0);
        return SPEED_MIN + (SPEED_MAX - SPEED_MIN) * value / 100.0;
    }
}
