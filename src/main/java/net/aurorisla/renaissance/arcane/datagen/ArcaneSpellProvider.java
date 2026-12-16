package net.aurorisla.renaissance.arcane.datagen;

import com.iafenvoy.saturn.data.ability.target.RayTargetSelector;
import com.iafenvoy.saturn.data.ability.target.TargetOrder;
import com.iafenvoy.saturn.data.condition.builtin.entity.ExperienceLevelCondition;
import com.iafenvoy.saturn.util.formula.number.Constant;
import com.iafenvoy.saturn.util.math.CompareOperation;
import com.iafenvoy.saturn.util.math.Comparison;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.combat.SpellDamage;
import net.aurorisla.renaissance.arcane.registry.ARSpellBehaviors;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.aurorisla.renaissance.arcane.spell.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the built-in spell datapack entries.
 */
public final class ArcaneSpellProvider extends DatapackBuiltinEntriesProvider {
    public static final ResourceKey<SpellDefinition> FIREBALL = key("fireball");
    public static final ResourceKey<SpellDefinition> FROST_SHARD = key("frost_shard");

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, ArcaneSpellProvider::damageTypes)
            .add(ARSpellRegistries.SPELL, ArcaneSpellProvider::bootstrap);

    public ArcaneSpellProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(ArcaneRenaissance.MOD_ID));
    }

    @Override
    public String getName() {
        return "Arcane Spell Definitions";
    }

    private static void damageTypes(BootstrapContext<DamageType> context) {
        for (var school : ARSpellSchools.BUILT_IN) {
            for (var kind : SpellDamage.Kind.values()) {
                context.register(kind.key(school),
                        new DamageType("arcane_renaissance.spell", DamageScaling.NEVER, 0.1F));
            }
        }
    }

    private static void bootstrap(BootstrapContext<SpellDefinition> context) {
        context.register(FIREBALL, fireball());
        context.register(key("ember_eruption"), new SpellDefinition(ARSpellSchools.BLAZE, SpellCategory.ATTACK,
                SpellRarity.EPIC, SpellVisibility.VISIBLE, SpellRelease.of(SpellReleaseType.SUMMON),
                8, 0.5, ARSpellRegistries.id("ember_eruption"), Map.of()));
        sample(context, "afterglow", ARSpellSchools.DIVINE, SpellCategory.BUFF, SpellReleaseType.SELF, 5);
        sample(context, "ember_seal", ARSpellSchools.BLAZE, SpellCategory.ATTACK, SpellReleaseType.SUMMON, 6);
        sample(context, "frost_fan", ARSpellSchools.FROST, SpellCategory.ATTACK, SpellReleaseType.AREA, 4);
        context.register(FROST_SHARD, frostShard());
        sample(context, "flame_wave", ARSpellSchools.BLAZE, SpellCategory.ATTACK,
                SpellReleaseType.AREA, 5);
        sample(context, "frost_armor", ARSpellSchools.FROST, SpellCategory.DEFENSE,
                SpellReleaseType.SELF, 4);
        sample(context, "lightning", ARSpellSchools.STORM, SpellCategory.ATTACK,
                SpellReleaseType.TARGETED, 7);
        context.register(key("gale"), new SpellDefinition(ARSpellSchools.STORM, SpellCategory.BUFF,
                SpellRarity.COMMON, SpellVisibility.VISIBLE, SpellRelease.of(SpellReleaseType.SELF),
                3, 0, ARSpellRegistries.id("gale"), Map.of(), 600));
        sample(context, "rock_shot", ARSpellSchools.GEO, SpellCategory.ATTACK,
                SpellReleaseType.PROJECTILE, 4);
        sample(context, "stone_guardian", ARSpellSchools.GEO, SpellCategory.SUMMON,
                SpellReleaseType.SUMMON, 8);
        sample(context, "heal", ARSpellSchools.DIVINE, SpellCategory.BUFF,
                SpellReleaseType.SELF, 5);
        sample(context, "sanctuary", ARSpellSchools.DIVINE, SpellCategory.DEFENSE,
                SpellReleaseType.AREA, 6);
    }

    /**
     * Sample definition from the spell data contract, including the adept stage example.
     */
    private static SpellDefinition fireball() {
        RayTargetSelector selector = new RayTargetSelector(new Constant(12.0), new Constant(0.0), false, 1,
                TargetOrder.NEAREST);
        StageCondition condition = new StageCondition(ConditionMode.REQUIRED,
                new ExperienceLevelCondition(new Comparison(CompareOperation.GREATER_THAN_OR_EQUAL, 5.0)),
                Optional.empty());
        MasteryStage adept = new MasteryStage(
                List.of(new CountedIngredient(Ingredient.of(Items.PAPER), 2)),
                Optional.of(condition), Optional.empty(), Optional.empty(), Optional.empty());
        return new SpellDefinition(ARSpellSchools.BLAZE, SpellCategory.ATTACK, SpellRarity.COMMON,
                SpellVisibility.VISIBLE, SpellRelease.targeted(SpellReleaseType.HOMING, selector), 6.0, 0.5,
                ARSpellBehaviors.FIREBALL, Map.of(SpellMastery.ADEPT, adept));
    }

    /**
     * Second R1 sample used to verify loading, scroll construction and the client view.
     */
    private static SpellDefinition frostShard() {
        return new SpellDefinition(ARSpellSchools.FROST, SpellCategory.ATTACK, SpellRarity.COMMON,
                SpellVisibility.VISIBLE, SpellRelease.of(SpellReleaseType.PROJECTILE), 4.0, 0.3,
                ARSpellBehaviors.FROST_SHARD, Map.of(), 400);
    }

    private static void sample(BootstrapContext<SpellDefinition> context, String name,
                               ResourceLocation school, SpellCategory category,
                               SpellReleaseType type, double cost) {
        SpellRelease release = type.requiresTargetSelector()
                ? SpellRelease.targeted(type, new RayTargetSelector(new Constant(12), new Constant(0), false, 1,
                        TargetOrder.NEAREST))
                : SpellRelease.of(type);
        context.register(key(name), new SpellDefinition(school, category,
                cost >= 6 ? SpellRarity.RARE : SpellRarity.COMMON, SpellVisibility.VISIBLE,
                release, cost, 0, ARSpellRegistries.id(name), Map.of()));
    }

    private static ResourceKey<SpellDefinition> key(String path) {
        return ResourceKey.create(ARSpellRegistries.SPELL, ARSpellRegistries.id(path));
    }
}

