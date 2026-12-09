package net.aurorisla.renaissance.arcane.datagen;

import com.iafenvoy.saturn.data.ability.target.RayTargetSelector;
import com.iafenvoy.saturn.data.ability.target.TargetOrder;
import com.iafenvoy.saturn.data.condition.builtin.entity.ExperienceLevelCondition;
import com.iafenvoy.saturn.util.formula.number.Constant;
import com.iafenvoy.saturn.util.math.CompareOperation;
import com.iafenvoy.saturn.util.math.Comparison;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.registry.ARSpellBehaviors;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.aurorisla.renaissance.arcane.spell.*;
import net.aurorisla.renaissance.arcane.staff.RuneDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import org.jetbrains.annotations.NotNull;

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
            .add(ARSpellRegistries.SPELL, ArcaneSpellProvider::bootstrap)
            .add(ARSpellRegistries.RUNE, ArcaneSpellProvider::bootstrapRunes);

    public ArcaneSpellProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(ArcaneRenaissance.MOD_ID));
    }

    @Override
    public @NotNull String getName() {
        return "Arcane Spell Definitions";
    }

    private static void bootstrap(BootstrapContext<SpellDefinition> context) {
        context.register(FIREBALL, fireball());
        context.register(FROST_SHARD, frostShard());
    }

    /**
     * Elemental runes: each converts the staff missile to its school and adds an affinity bonus.
     */
    private static void bootstrapRunes(BootstrapContext<RuneDefinition> context) {
        rune(context, "blaze_rune", ARSpellSchools.BLAZE);
        rune(context, "frost_rune", ARSpellSchools.FROST);
        rune(context, "storm_rune", ARSpellSchools.STORM);
        rune(context, "geo_rune", ARSpellSchools.GEO);
        rune(context, "divine_rune", ARSpellSchools.DIVINE);
    }

    private static void rune(BootstrapContext<RuneDefinition> context, String path, ResourceLocation school) {
        context.register(ResourceKey.create(ARSpellRegistries.RUNE, ARSpellRegistries.id(path)),
                new RuneDefinition(Optional.of(school), 5.0, 5.0, 0.0, 0.0,
                        Map.of(school, 10.0)));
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
                ARSpellBehaviors.FROST_SHARD, Map.of());
    }

    private static ResourceKey<SpellDefinition> key(String path) {
        return ResourceKey.create(ARSpellRegistries.SPELL, ARSpellRegistries.id(path));
    }
}

