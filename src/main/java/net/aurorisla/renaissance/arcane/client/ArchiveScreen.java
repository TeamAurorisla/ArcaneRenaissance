package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.block.utility.archive.ArchiveMenu;
import net.aurorisla.renaissance.arcane.network.MasteryUpgradePayload;
import net.aurorisla.renaissance.arcane.spell.ConditionMode;
import net.aurorisla.renaissance.arcane.spell.MasteryStage;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.StageCondition;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * Archive table: spell list on the left, selected spell details and the mastery button on the right.
 */
public final class ArchiveScreen extends AbstractContainerScreen<ArchiveMenu> {
    private static final int ROW = 12;
    private static final int VISIBLE_ROWS = 12;

    @Nullable
    private ResourceLocation selected;
    private int scroll;

    public ArchiveScreen(ArchiveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 360;
        this.imageHeight = 220;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.archive.group"),
                button -> Minecraft.getInstance().setScreen(new SpellbookScreen()))
                .bounds(this.leftPos + 8, this.topPos + this.imageHeight - 24, 56, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.archive.upgrade"),
                button -> this.upgrade())
                .bounds(this.leftPos + 68, this.topPos + this.imageHeight - 24, 56, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.archive.close"),
                button -> this.onClose())
                .bounds(this.leftPos + this.imageWidth - 56, this.topPos + this.imageHeight - 24, 48, 18).build());
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight,
                0xF0101010);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 8, 0xFFFFFF, false);
        graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.hint"),
                8, 20, 0x777777, false);

        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        List<ResourceLocation> spells = this.sortedSpells(snapshot);
        if (this.selected == null && !spells.isEmpty()) {
            this.selected = spells.get(0);
        }
        this.renderList(graphics, spells, mouseX - this.leftPos, mouseY - this.topPos);
        this.renderDetails(graphics, snapshot);
    }

    private List<ResourceLocation> sortedSpells(SpellbookSnapshot snapshot) {
        return snapshot.unlocks().keySet().stream()
                .sorted(Comparator.comparing(spell -> Component.translatable(SpellDefinitions.nameKey(spell))
                        .getString()))
                .toList();
    }

    private void renderList(GuiGraphics graphics, List<ResourceLocation> spells, int mouseX, int mouseY) {
        int x = 8;
        int y = 34;
        if (spells.isEmpty()) {
            graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.no_spell"),
                    x, y, 0x777777, false);
            return;
        }
        int maxScroll = Math.max(0, spells.size() - VISIBLE_ROWS);
        this.scroll = Math.clamp(this.scroll, 0, maxScroll);
        for (int row = 0; row < VISIBLE_ROWS && this.scroll + row < spells.size(); row++) {
            ResourceLocation spell = spells.get(this.scroll + row);
            int rowY = y + row * ROW;
            boolean hovered = mouseX >= x - 2 && mouseX < x + 150 && mouseY >= rowY && mouseY < rowY + ROW;
            if (spell.equals(this.selected)) {
                graphics.fill(x - 2, rowY - 1, x + 150, rowY + ROW - 1, 0x40FFD47A);
            } else if (hovered) {
                graphics.fill(x - 2, rowY - 1, x + 150, rowY + ROW - 1, 0x30FFFFFF);
            }
            graphics.drawString(this.font, Component.translatable(SpellDefinitions.nameKey(spell)), x, rowY,
                    0xFFFFFF, false);
        }
    }

    private void renderDetails(GuiGraphics graphics, SpellbookSnapshot snapshot) {
        ResourceLocation spell = this.selected;
        if (spell == null) {
            return;
        }
        SpellDefinition definition = this.definition(spell);
        if (definition == null) {
            return;
        }
        int x = 168;
        int y = 34;
        graphics.drawString(this.font, Component.translatable(SpellDefinitions.nameKey(spell)), x, y, 0xFFFFFF,
                false);
        graphics.drawString(this.font, Component.translatable(SpellDefinitions.schoolNameKey(definition.school())),
                x, y + 12, 0x9AA0A6, false);

        SpellMastery current = snapshot.stage(spell);
        if (current == null) {
            current = SpellMastery.NOVICE;
        }
        graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.current",
                Component.translatable(SpellDefinitions.masteryKey(current))), x, y + 26, 0xFFFFFF, false);

        SpellMastery next = nextStage(definition, current);
        if (next == null) {
            graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.max"),
                    x, y + 38, 0x9AA0A6, false);
            return;
        }
        graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.next",
                Component.translatable(SpellDefinitions.masteryKey(next))), x, y + 38, 0xFFD47A, false);
        MasteryStage stage = definition.mastery().get(next);
        if (stage == null) {
            return;
        }

        int line = y + 56;
        graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.archive.materials"), x, line,
                0x9AA0A6, false);
        line += 12;
        boolean conditionMet = snapshot.conditionMet(spell, next);
        List<CountedIngredient> materials = stage.condition()
                .flatMap(StageCondition::materialsIfMet)
                .filter(ignored -> conditionMet)
                .orElse(stage.materials());
        for (CountedIngredient required : materials) {
            int have = this.count(required);
            ItemStack[] items = required.ingredient().getItems();
            Component name = items.length == 0 ? Component.literal("?") : items[0].getHoverName();
            graphics.drawString(this.font, Component.literal("")
                    .append(name)
                    .append(" " + have + "/" + required.count()), x, line,
                    have >= required.count() ? 0xA8D48A : 0xD48A8A, false);
            line += 12;
        }
        if (stage.condition().isPresent()) {
            String key = stage.condition().get().mode() == ConditionMode.REQUIRED
                    ? "screen.arcane_renaissance.archive.condition_required"
                    : "screen.arcane_renaissance.archive.condition_optional";
            graphics.drawString(this.font, Component.translatable(key), x, line + 4, 0xD4B98A, false);
            graphics.drawString(this.font, Component.translatable(conditionMet
                    ? "screen.arcane_renaissance.archive.condition_met"
                    : "screen.arcane_renaissance.archive.condition_unmet"), x, line + 16,
                    conditionMet ? 0xA8D48A : 0xD48A8A, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button) || button != 0) {
            return true;
        }
        double relativeX = mouseX - this.leftPos;
        double relativeY = mouseY - this.topPos;
        List<ResourceLocation> spells = this.sortedSpells(ClientSpellbookState.current());
        for (int row = 0; row < VISIBLE_ROWS && this.scroll + row < spells.size(); row++) {
            int rowY = 34 + row * ROW;
            if (relativeX >= 6 && relativeX < 158 && relativeY >= rowY && relativeY < rowY + ROW) {
                this.selected = spells.get(this.scroll + row);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll -= (int) Math.signum(scrollY) * 2;
        return true;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void upgrade() {
        if (this.selected != null) {
            PacketDistributor.sendToServer(new MasteryUpgradePayload(this.selected));
        }
    }

    @Nullable
    private SpellDefinition definition(ResourceLocation spell) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null) {
            return null;
        }
        return SpellDefinitions.get(game.level.registryAccess(), spell).orElse(null);
    }

    @Nullable
    private static SpellMastery nextStage(SpellDefinition definition, SpellMastery current) {
        int next = current.ordinal() + 1;
        if (next >= SpellMastery.values().length) {
            return null;
        }
        SpellMastery stage = SpellMastery.values()[next];
        return definition.mastery().containsKey(stage) ? stage : null;
    }

    private int count(CountedIngredient required) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return 0;
        }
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
}
