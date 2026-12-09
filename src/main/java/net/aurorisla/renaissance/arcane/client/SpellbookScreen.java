package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.network.SpellbookEditPayload;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spellbook.SpellGroup;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;

/**
 * Portable spellbook: spell list on the left, the eight slots of one saved group on the right.
 * Edits stay local until Save; the server revalidates every request.
 */
public final class SpellbookScreen extends Screen {
    private static final int WIDTH = 340;
    private static final int HEIGHT = 214;
    private static final int ROW = 12;
    private static final int VISIBLE_ROWS = 10;

    private SpellGroup editing;
    private int groupIndex;
    private int scroll;

    public SpellbookScreen() {
        super(Component.translatable("screen.arcane_renaissance.spellbook"));
        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        this.groupIndex = snapshot.groups().isEmpty() ? 0 : snapshot.currentGroup();
        this.editing = groupAt(snapshot, this.groupIndex);
    }

    @Override
    protected void init() {
        int left = (this.width - WIDTH) / 2;
        int bottom = (this.height - HEIGHT) / 2 + HEIGHT - 24;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.spellbook.save"),
                        button -> this.send(SpellbookEditPayload.Action.SAVE, this.editing))
                .bounds(left + 8, bottom, 56, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.spellbook.select"),
                        button -> this.send(SpellbookEditPayload.Action.SELECT, SpellGroup.empty()))
                .bounds(left + 68, bottom, 56, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.spellbook.create"),
                        button -> this.createGroup())
                .bounds(left + 128, bottom, 44, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> this.stepGroup(-1))
                .bounds(left + 176, bottom, 20, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), button -> this.stepGroup(1))
                .bounds(left + 198, bottom, 20, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.arcane_renaissance.spellbook.close"),
                        button -> this.onClose())
                .bounds(left + WIDTH - 56, bottom, 48, 18).build());
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - WIDTH) / 2;
        int top = (this.height - HEIGHT) / 2;
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF0101010);
        graphics.drawString(this.font, this.title, left + 8, top + 8, 0xFFFFFF, false);

        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        Component groupLabel = Component.translatable("screen.arcane_renaissance.spellbook.group",
                this.groupIndex + 1, Math.max(1, snapshot.groups().size()));
        graphics.drawString(this.font, groupLabel, left + 8 + this.font.width(this.title) + 10, top + 8,
                0x9AA0A6, false);
        graphics.drawString(this.font, Component.translatable("screen.arcane_renaissance.spellbook.hint"),
                left + 8, top + 20, 0x777777, false);

        this.renderSpellList(graphics, snapshot, left + 8, top + 34, mouseX, mouseY);
        this.renderSlots(graphics, left + 170, top + 34, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSpellList(GuiGraphics graphics, SpellbookSnapshot snapshot, int x, int y,
                                 int mouseX, int mouseY) {
        List<ResourceLocation> spells = snapshot.unlocks().keySet().stream()
                .sorted(Comparator.comparing(spell -> Component.translatable(SpellDefinitions.nameKey(spell))
                        .getString()))
                .toList();
        int maxScroll = Math.max(0, spells.size() - VISIBLE_ROWS);
        this.scroll = Math.clamp(this.scroll, 0, maxScroll);
        for (int row = 0; row < VISIBLE_ROWS && this.scroll + row < spells.size(); row++) {
            ResourceLocation spell = spells.get(this.scroll + row);
            int rowY = y + row * ROW;
            boolean hovered = mouseX >= x - 2 && mouseX < x + 150 && mouseY >= rowY && mouseY < rowY + ROW;
            if (hovered) {
                graphics.fill(x - 2, rowY - 1, x + 150, rowY + ROW - 1, 0x30FFFFFF);
            }
            boolean inGroup = this.editing.spells().contains(spell);
            graphics.drawString(this.font, Component.translatable(SpellDefinitions.nameKey(spell)), x, rowY,
                    inGroup ? 0x777777 : 0xFFFFFF, false);
        }
        if (maxScroll > 0) {
            graphics.drawString(this.font, Component.literal("↕"), x + 154, y - 10, 0x777777, false);
        }
    }

    private void renderSlots(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        for (int index = 0; index < SpellGroup.SLOTS; index++) {
            int slotX = x + (index % 2) * 84;
            int slotY = y + (index / 2) * 18;
            boolean hovered = mouseX >= slotX && mouseX < slotX + 80 && mouseY >= slotY && mouseY < slotY + 16;
            graphics.fill(slotX, slotY, slotX + 80, slotY + 16, hovered ? 0x60404040 : 0x40202020);
            this.editing.at(index).ifPresentOrElse(
                    spell -> graphics.drawString(this.font, Component.translatable(SpellDefinitions.nameKey(spell)),
                            slotX + 3, slotY + 4, 0xFFFFFF, false),
                    () -> graphics.drawString(this.font, Component.literal("-"), slotX + 3, slotY + 4, 0x666666, false));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = (this.width - WIDTH) / 2;
        int top = (this.height - HEIGHT) / 2;
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button != 0) {
            return false;
        }

        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        List<ResourceLocation> spells = snapshot.unlocks().keySet().stream()
                .sorted(Comparator.comparing(spell -> Component.translatable(SpellDefinitions.nameKey(spell))
                        .getString()))
                .toList();
        for (int row = 0; row < VISIBLE_ROWS && this.scroll + row < spells.size(); row++) {
            int rowY = top + 34 + row * ROW;
            if (mouseX >= left + 6 && mouseX < left + 158 && mouseY >= rowY && mouseY < rowY + ROW) {
                this.addSpell(spells.get(this.scroll + row));
                return true;
            }
        }
        for (int index = 0; index < SpellGroup.SLOTS; index++) {
            int slotX = left + 170 + (index % 2) * 84;
            int slotY = top + 34 + (index / 2) * 18;
            if (mouseX >= slotX && mouseX < slotX + 80 && mouseY >= slotY && mouseY < slotY + 16) {
                this.editing = this.editing.without(index);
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
    public boolean isPauseScreen() {
        return false;
    }

    private void addSpell(ResourceLocation spell) {
        if (this.editing.spells().contains(spell)) {
            return;
        }
        for (int index = 0; index < SpellGroup.SLOTS; index++) {
            if (this.editing.at(index).isEmpty()) {
                this.editing = this.editing.with(index, spell);
                return;
            }
        }
    }

    private void send(SpellbookEditPayload.Action action, SpellGroup group) {
        PacketDistributor.sendToServer(new SpellbookEditPayload(action, this.groupIndex, group));
    }

    private void createGroup() {
        PacketDistributor.sendToServer(new SpellbookEditPayload(SpellbookEditPayload.Action.CREATE, -1,
                SpellGroup.empty()));
        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        this.groupIndex = snapshot.groups().size();
        this.editing = defaultGroup(snapshot);
    }

    private void stepGroup(int delta) {
        SpellbookSnapshot snapshot = ClientSpellbookState.current();
        int size = Math.max(1, snapshot.groups().size());
        this.groupIndex = Math.clamp(this.groupIndex + delta, 0, size - 1);
        this.editing = groupAt(snapshot, this.groupIndex);
        this.scroll = 0;
    }

    private static SpellGroup groupAt(SpellbookSnapshot snapshot, int index) {
        if (index < 0 || index >= snapshot.groups().size()) {
            return SpellGroup.empty();
        }
        return snapshot.groups().get(index);
    }

    private static SpellGroup defaultGroup(SpellbookSnapshot snapshot) {
        return SpellGroup.of(snapshot.unlocks().keySet().stream()
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .toList());
    }
}
