package net.aurorisla.renaissance.arcane.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spellbook.SpellGroup;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookData;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

final class CastingCommands {
    private static final List<String> SAMPLES = List.of("fireball", "frost_shard", "flame_wave", "frost_armor",
            "lightning", "gale", "rock_shot", "stone_guardian", "heal", "sanctuary", "ember_eruption");

    private static final List<String> EXAMPLES = List.of("frost_fan", "ember_seal", "afterglow");

    private CastingCommands() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> root() {
        var root = Commands.literal("cast").requires(source -> source.hasPermission(2));
        root.then(Commands.literal("examples").executes(c -> examples(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("setup").executes(c -> setup(c.getSource().getPlayerOrException(), SAMPLES.size()))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, SAMPLES.size()))
                        .executes(c -> setup(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "count")))));
        root.then(Commands.literal("clear").then(Commands.literal("confirm").executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            SpellbookManager.clearForDebug(player);
            return status(player, true);
        })));
        root.then(Commands.literal("group").then(Commands.argument("index", IntegerArgumentType.integer(1, SpellbookData.MAX_GROUPS))
                .then(Commands.argument("slots", StringArgumentType.greedyString()).executes(c ->
                        save(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "index") - 1,
                                StringArgumentType.getString(c, "slots").trim().split("\\s+"))))));
        root.then(Commands.literal("select").then(Commands.argument("index", IntegerArgumentType.integer(1, SpellbookData.MAX_GROUPS))
                .executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    return status(player, SpellbookManager.selectGroup(player, IntegerArgumentType.getInteger(c, "index") - 1));
                })));
        root.then(Commands.literal("stage").then(Commands.argument("spell", StringArgumentType.word())
                .suggests((c, builder) -> SharedSuggestionProvider.suggest(SAMPLES, builder))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, SpellMastery.values().length)).executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    String name = StringArgumentType.getString(c, "spell");
                    return status(player, SAMPLES.contains(name) && SpellbookManager.setDebugStage(player,
                            ARSpellRegistries.id(name), SpellMastery.values()[IntegerArgumentType.getInteger(c, "level") - 1]));
                }))));
        root.then(Commands.literal("momentum").then(Commands.argument("points", IntegerArgumentType.integer(0, Momentum.MAX))
                .executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    player.setData(ARAttachments.MOMENTUM, IntegerArgumentType.getInteger(c, "points"));
                    CastingSession.of(player).resetTurn();
                    return status(player, true);
                })));
        root.then(Commands.literal("redraw").executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            CastingSession.of(player).refresh(player, true);
            return status(player, true);
        }));
        return root.then(Commands.literal("show").executes(c -> status(c.getSource().getPlayerOrException(), true)));
    }

    private static int setup(ServerPlayer player, int count) {
        for (String name : SAMPLES.subList(0, count)) {
            SpellbookManager.unlock(player, ARSpellRegistries.id(name));
        }
        giveFocus(player);
        return setupGroups(player);
    }

    private static int examples(ServerPlayer player) {
        var ids = EXAMPLES.stream().map(ARSpellRegistries::id).toList();
        var book = SpellbookManager.snapshot(player);
        if (ids.stream().anyMatch(id -> SpellDefinitions.get(player.registryAccess(), id).isEmpty())) {
            return status(player, false);
        }
        var selected = new ArrayList<>(ids);
        book.unlocks().keySet().stream().filter(id -> !ids.contains(id))
                .filter(id -> SpellDefinitions.get(player.registryAccess(), id).isPresent())
                .sorted().limit(SpellGroup.SLOTS - ids.size()).forEach(selected::add);
        SpellGroup demo = group(selected);
        int index = book.groups().indexOf(demo);
        if (index < 0 && book.groups().size() >= SpellbookData.MAX_GROUPS) {
            return status(player, false);
        }
        ids.forEach(id -> SpellbookManager.unlock(player, id));
        if (index < 0) {
            index = book.groups().size();
            if (!SpellbookManager.saveGroup(player, index, demo)) {
                return status(player, false);
            }
        }
        giveFocus(player);
        return status(player, SpellbookManager.selectGroup(player, index));
    }

    private static void giveFocus(ServerPlayer player) {
        if (!player.getInventory().contains(new ItemStack(ARItems.CASTING_FOCUS.get()))) {
            ItemStack focus = new ItemStack(ARItems.CASTING_FOCUS.get());
            if (!player.addItem(focus)) {
                player.drop(focus, false);
            }
        }
    }

    private static int setupGroups(ServerPlayer player) {
        // Never replace a player's custom group during setup.
        SpellbookSnapshot book = SpellbookManager.snapshot(player);
        if (book.groups().isEmpty()) {
            var available = SAMPLES.stream().map(ARSpellRegistries::id).filter(book::unlocked)
                    .filter(id -> SpellDefinitions.get(player.registryAccess(), id).isPresent()).toList();
            if (!available.isEmpty()) {
                SpellbookManager.saveGroup(player, 0, group(available.subList(0, Math.min(8, available.size()))));
                if (available.size() > 8) {
                    SpellbookManager.saveGroup(player, 1, group(available.subList(available.size() - 8, available.size())));
                }
            }
        }
        return status(player, !SpellbookManager.snapshot(player).groups().isEmpty());
    }

    private static SpellGroup group(List<ResourceLocation> ids) {
        var slots = new ArrayList<Optional<ResourceLocation>>();
        ids.forEach(id -> slots.add(Optional.of(id)));
        while (slots.size() < SpellGroup.SLOTS) {
            slots.add(Optional.empty());
        }
        return new SpellGroup(slots);
    }

    private static int save(ServerPlayer player, int index, String[] names) {
        if (names.length > SpellGroup.SLOTS) {
            return status(player, false);
        }
        var seen = new HashSet<ResourceLocation>();
        var slots = new ArrayList<Optional<ResourceLocation>>();
        for (int slot = 0; slot < SpellGroup.SLOTS; slot++) {
            if (slot >= names.length || names[slot].equals("-")) {
                slots.add(Optional.empty());
                continue;
            }
            var id = ResourceLocation.tryParse(names[slot].contains(":") ? names[slot] : "arcane_renaissance:" + names[slot]);
            if (id == null || id.getPath().isEmpty() || !seen.add(id)) {
                return status(player, false);
            }
            slots.add(Optional.of(id));
        }
        return status(player, SpellbookManager.saveGroup(player, index, new SpellGroup(slots)));
    }

    private static int status(ServerPlayer player, boolean success) {
        var session = CastingSession.of(player);
        session.refresh(player, false);
        var book = SpellbookManager.snapshot(player);
        player.sendSystemMessage(Component.literal((success ? "OK" : "Rejected") + " | Spells " + book.unlocks().size()
                + " | Group " + (book.groups().isEmpty() ? 0 : book.currentGroup() + 1) + "/" + book.groups().size()
                + " | " + session.view(player).hand().cards().stream().map(ResourceLocation::getPath).toList()
                + " -> " + session.view(player).hand().previewSlot().map(ResourceLocation::getPath).orElse("-")));
        return success ? 1 : 0;
    }
}
