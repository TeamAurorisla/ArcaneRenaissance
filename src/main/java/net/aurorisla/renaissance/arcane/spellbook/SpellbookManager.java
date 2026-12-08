package net.aurorisla.renaissance.arcane.spellbook;

import com.iafenvoy.saturn.util.formula.FormulaContext;
import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.ARConfig;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.network.SpellbookStatePayload;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.spell.ConditionMode;
import net.aurorisla.renaissance.arcane.spell.MasteryStage;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.StageCondition;
import net.aurorisla.renaissance.arcane.spellstats.SpellStatsManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Server-side entry point for spellbook state.
 */
public final class SpellbookManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    private SpellbookManager() {
    }

    public static SpellbookSnapshot snapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        return data == null ? SpellbookSnapshot.EMPTY
                : new SpellbookSnapshot(data.unlocks, data.groups, data.currentGroup, data.conditionsMet);
    }

    /**
     * Grants a spell at novice. Returns false when the player already knows it.
     */
    public static boolean unlock(ServerPlayer player, ResourceLocation spell) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.unlocks.containsKey(spell)) {
            return false;
        }
        data.unlocks.put(spell, SpellMastery.NOVICE);
        data.lastSent = null;
        if (data.groups.isEmpty()) {
            data.groups.add(defaultGroup(data));
            data.currentGroup = 0;
        } else if (data.groups.get(Math.clamp(data.currentGroup, 0, data.groups.size() - 1)).isEmpty()) {
            data.groups.set(Math.clamp(data.currentGroup, 0, data.groups.size() - 1), defaultGroup(data));
        }
        return true;
    }

    /**
     * Current mastery stage for one spell. Unrecorded spells read as novice.
     */
    public static SpellMastery stage(ServerPlayer player, ResourceLocation spell) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        return data == null ? SpellMastery.NOVICE : data.unlocks.getOrDefault(spell, SpellMastery.NOVICE);
    }

    /**
     * Grants the configured starter spells the first time a player joins. A world that already
     * shipped an empty list stays empty until the config lists spell ids.
     */
    public static void grantInitial(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.initialGranted) {
            return;
        }
        data.initialGranted = true;
        for (String text : ARConfig.INITIAL_SPELLS.get()) {
            ResourceLocation spell = ResourceLocation.tryParse(text);
            if (spell == null) {
                continue;
            }
            if (SpellDefinitions.get(player.level().registryAccess(), spell).isEmpty()) {
                LOGGER.warn("Unknown initial spell id in the config: {}", text);
                continue;
            }
            unlock(player, spell);
        }
        data.lastSent = null;
    }

    /**
     * Creates the first group on login. The current group is the only spell source for casting.
     */
    public static void ensureGroup(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.groups.isEmpty()) {
            data.groups.add(defaultGroup(data));
            data.currentGroup = 0;
            data.lastSent = null;
        }
    }

    /**
     * Ordered spell source for the casting session: the saved current group.
     */
    public static List<ResourceLocation> candidateSource(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.groups.isEmpty()) {
            return List.of();
        }
        SpellGroup group = data.groups.get(Math.clamp(data.currentGroup, 0, data.groups.size() - 1));
        return group.spells().stream().filter(Objects::nonNull).distinct().toList();
    }

    /**
     * Replaces one saved group after validating slot count, unlock state and duplicates.
     */
    public static GroupEditResult saveGroup(ServerPlayer player, int index, SpellGroup group) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (index < 0 || index >= data.groups.size()) {
            return GroupEditResult.NO_GROUP;
        }
        GroupEditResult result = validate(data, group);
        if (result != GroupEditResult.OK) {
            return result;
        }
        data.groups.set(index, group);
        data.lastSent = null;
        return GroupEditResult.OK;
    }

    /**
     * Appends a group filled with every unlocked spell and selects it.
     */
    public static GroupEditResult createGroup(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (data.groups.size() >= SpellbookData.MAX_GROUPS) {
            return GroupEditResult.FULL;
        }
        data.groups.add(defaultGroup(data));
        data.currentGroup = data.groups.size() - 1;
        data.lastSent = null;
        return GroupEditResult.OK;
    }

    public static GroupEditResult selectGroup(ServerPlayer player, int index) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        if (index < 0 || index >= data.groups.size()) {
            return GroupEditResult.NO_GROUP;
        }
        data.currentGroup = index;
        data.lastSent = null;
        return GroupEditResult.OK;
    }

    /**
     * Advances one spell by one mastery stage after checking the stage materials and condition.
     */
    public static MasteryResult upgrade(ServerPlayer player, ResourceLocation spell) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        SpellMastery current = data.unlocks.get(spell);
        if (current == null) {
            return MasteryResult.LOCKED;
        }
        SpellDefinition definition = SpellDefinitions.get(player.level().registryAccess(), spell).orElse(null);
        if (definition == null) {
            return MasteryResult.NO_SPELL;
        }
        int nextOrdinal = current.ordinal() + 1;
        if (nextOrdinal >= SpellMastery.values().length) {
            return MasteryResult.MAX;
        }
        SpellMastery next = SpellMastery.values()[nextOrdinal];
        MasteryStage stage = definition.mastery().get(next);
        if (stage == null) {
            return MasteryResult.MAX;
        }

        List<CountedIngredient> materials = stage.materials();
        boolean alreadyMet = data.conditionMet(spell, next);
        boolean satisfied = false;
        if (stage.condition().isPresent()) {
            StageCondition condition = stage.condition().get();
            satisfied = alreadyMet || condition.predicate().test(player, FormulaContext.of(player));
            if (condition.mode() == ConditionMode.REQUIRED && !satisfied) {
                return MasteryResult.CONDITION;
            }
            if (satisfied && !alreadyMet) {
                data.recordCondition(spell, next);
            }
            if (satisfied && condition.mode() == ConditionMode.OPTIONAL && condition.materialsIfMet().isPresent()) {
                materials = condition.materialsIfMet().get();
            }
        }
        if (!hasMaterials(player, materials)) {
            return MasteryResult.MATERIALS;
        }
        consume(player, materials);
        data.unlocks.put(spell, next);
        data.lastSent = null;
        SpellStatsManager.recordMastery(player, spell);
        return MasteryResult.OK;
    }

    private static boolean hasMaterials(ServerPlayer player, List<CountedIngredient> materials) {
        for (CountedIngredient required : materials) {
            if (countMaterial(player, required) < required.count()) {
                return false;
            }
        }
        return true;
    }

    private static int countMaterial(ServerPlayer player, CountedIngredient required) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (required.ingredient().test(stack)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (required.ingredient().test(stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consume(ServerPlayer player, List<CountedIngredient> materials) {
        for (CountedIngredient required : materials) {
            int remaining = required.count();
            remaining -= takeFrom(player.getInventory().items, required, remaining);
            takeFrom(player.getInventory().offhand, required, remaining);
        }
    }

    private static int takeFrom(Iterable<ItemStack> stacks, CountedIngredient required, int amount) {
        int taken = 0;
        for (ItemStack stack : stacks) {
            if (amount <= 0) {
                break;
            }
            if (!stack.isEmpty() && required.ingredient().test(stack)) {
                int take = Math.min(amount, stack.getCount());
                stack.shrink(take);
                amount -= take;
                taken += take;
            }
        }
        return taken;
    }

    public static void tick(ServerPlayer player) {
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        SpellbookSnapshot current = snapshot(player);
        if (!current.equals(data.lastSent)) {
            SpellbookStatePayload.sendTo(player, current);
            data.lastSent = current;
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        SpellbookData data = player.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        if (data != null) {
            data.lastSent = null;
        }
    }

    /**
     * Keeps unlocks and saved groups across death. The lifecycle rules are still a Gate topic.
     */
    public static void copyOnDeath(ServerPlayer original, ServerPlayer player) {
        SpellbookData previous = original.getExistingDataOrNull(ARAttachments.SPELLBOOK);
        if (previous == null) {
            return;
        }
        SpellbookData data = player.getData(ARAttachments.SPELLBOOK);
        data.unlocks = new HashMap<>(previous.unlocks);
        data.groups = new ArrayList<>(previous.groups);
        data.currentGroup = previous.currentGroup;
        data.conditionsMet = new HashMap<>(previous.conditionsMet);
        data.initialGranted = previous.initialGranted;
        data.lastSent = null;
    }

    private static SpellGroup defaultGroup(SpellbookData data) {
        return SpellGroup.of(data.unlocks.keySet().stream()
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .toList());
    }

    /**
     * A group must use unlocked, distinct spells. With fewer than eight unlocks every unlocked spell
     * has to be present; from eight on the group must be full.
     */
    private static GroupEditResult validate(SpellbookData data, SpellGroup group) {
        Set<ResourceLocation> seen = new HashSet<>();
        for (ResourceLocation spell : group.spells()) {
            if (!data.unlocks.containsKey(spell)) {
                return GroupEditResult.NOT_UNLOCKED;
            }
            if (!seen.add(spell)) {
                return GroupEditResult.DUPLICATE;
            }
        }
        int required = Math.min(SpellGroup.SLOTS, data.unlocks.size());
        if (group.size() != required) {
            return GroupEditResult.INCOMPLETE;
        }
        return GroupEditResult.OK;
    }
}
