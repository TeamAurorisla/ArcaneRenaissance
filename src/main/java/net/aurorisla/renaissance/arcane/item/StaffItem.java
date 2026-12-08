package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.cast.CastResult;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCasting;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.staff.RuneDefinition;
import net.aurorisla.renaissance.arcane.staff.RuneDefinitions;
import net.aurorisla.renaissance.arcane.staff.StaffAttributes;
import net.aurorisla.renaissance.arcane.staff.StaffMaterials;
import net.aurorisla.renaissance.arcane.staff.StaffPart;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Casting entry and assembled staff. An assembled staff stores its four parts and the frozen
 * attributes, and exposes the attribute modifiers while held.
 */
public final class StaffItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.staff.";
    /**
     * Durability cost per attack form: 2 for melee, 1 for a spell or a missile.
     */
    private static final int MELEE_COST = 2;
    private static final int CAST_COST = 1;
    /**
     * The player base attack speed, subtracted so the staff total is the computed value.
     */
    private static final double BASE_ATTACK_SPEED = 4.0;

    public StaffItem(Properties properties) {
        super(properties);
    }

    /**
     * Builds a staff from four part stacks in {@link StaffPart} order.
     */
    public static ItemStack assemble(List<ItemStack> parts) {
        StaffAttributes attributes = StaffMaterials.compute(parts);
        ItemStack stack = new ItemStack(ARItems.STAFF.get());
        stack.set(ARDataComponents.STAFF_PARTS.get(), parts.stream().map(part -> part.copyWithCount(1)).toList());
        stack.set(ARDataComponents.STAFF_ATTRIBUTES.get(), attributes);
        stack.set(DataComponents.MAX_DAMAGE, attributes.durability());
        stack.set(DataComponents.DAMAGE, 0);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers(attributes));
        return stack;
    }

    private static ItemAttributeModifiers modifiers(StaffAttributes attributes) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        builder.add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(id("melee"), attributes.melee(), AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.ATTACK_SPEED,
                new AttributeModifier(id("attack_speed"), attributes.attackSpeed() - BASE_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        builder.add(ARAttributes.SPELL_POWER,
                new AttributeModifier(id("spell_power"), attributes.spellPower() * 100.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        builder.add(ARAttributes.MAGIC_EFFICIENCY,
                new AttributeModifier(id("efficiency"), attributes.efficiency() * 100.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        for (Map.Entry<ResourceLocation, Double> entry : attributes.affinities().entrySet()) {
            DeferredHolder<Attribute, RangedAttribute> affinity = ARAttributes.affinity(entry.getKey());
            if (affinity != null) {
                builder.add(affinity,
                        new AttributeModifier(id("affinity." + entry.getKey().getPath()), entry.getValue() * 100.0,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            }
        }
        return builder.build();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "staff." + path);
    }

    /**
     * Applies runes on top of the frozen base attributes. Runes are irreversible, so an already
     * enhanced staff cannot be enhanced again.
     */
    public static ItemStack enhance(ItemStack staff, List<ResourceLocation> runes,
                                    HolderLookup.Provider registries) {
        List<ItemStack> parts = staff.get(ARDataComponents.STAFF_PARTS.get());
        if (parts == null || staff.get(ARDataComponents.STAFF_RUNES.get()) != null) {
            return ItemStack.EMPTY;
        }
        StaffAttributes base = StaffMaterials.compute(parts);
        double durability = base.durability();
        double spellPower = base.spellPower();
        double efficiency = base.efficiency();
        double attackSpeed = base.attackSpeed();
        Map<ResourceLocation, Double> affinities = new HashMap<>(base.affinities());
        ResourceLocation school = null;
        for (ResourceLocation rune : runes) {
            RuneDefinition definition = RuneDefinitions.get(registries, rune).orElse(null);
            if (definition == null) {
                return ItemStack.EMPTY;
            }
            spellPower += definition.spellPower() / 100.0;
            efficiency += definition.efficiency() / 100.0;
            attackSpeed += definition.attackSpeed() / 100.0;
            durability *= 1.0 + definition.durability() / 100.0;
            definition.affinities().forEach((affinitySchool, value) ->
                    affinities.merge(affinitySchool, value / 100.0, Double::sum));
            if (definition.school().isPresent()) {
                if (school != null && !school.equals(definition.school().get())) {
                    return ItemStack.EMPTY;
                }
                school = definition.school().get();
            }
        }
        StaffAttributes attributes = new StaffAttributes(Math.max(1, (int) Math.round(durability)),
                base.melee(), base.missile(), spellPower, efficiency, attackSpeed, affinities);
        ItemStack result = staff.copy();
        result.set(ARDataComponents.STAFF_ATTRIBUTES.get(), attributes);
        result.set(ARDataComponents.STAFF_RUNES.get(), List.copyOf(runes));
        if (school != null) {
            result.set(ARDataComponents.STAFF_SCHOOL.get(), school);
        }
        result.set(DataComponents.MAX_DAMAGE, attributes.durability());
        result.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers(attributes));
        return result;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull net.minecraft.world.level.Level level,
                                                           Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        CastResult result = SpellCasting.cast(serverPlayer);
        if (result.messageKey() != null) {
            serverPlayer.displayClientMessage(Component.translatable(PREFIX + result.messageKey()), true);
            return InteractionResultHolder.success(stack);
        }
        damageStaff(serverPlayer, stack, hand, CAST_COST);
        return InteractionResultHolder.consume(stack);
    }

    /**
     * Melee hits cost two durability. The damage itself comes from the attack damage modifier.
     */
    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull net.minecraft.world.entity.LivingEntity target,
                             @NotNull net.minecraft.world.entity.LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(@NotNull ItemStack stack, @NotNull net.minecraft.world.entity.LivingEntity target,
                              @NotNull net.minecraft.world.entity.LivingEntity attacker) {
        if (attacker instanceof ServerPlayer player) {
            damageStaff(player, stack, InteractionHand.MAIN_HAND, MELEE_COST);
        }
    }

    /**
     * Applies durability to the held staff. A staff that reaches its limit becomes a damaged staff
     * that keeps the original components instead of disappearing.
     */
    public static void damageStaff(ServerPlayer player, ItemStack stack, InteractionHand hand, int amount) {
        if (!stack.isDamageableItem() || !(stack.getItem() instanceof StaffItem)) {
            return;
        }
        int next = stack.getDamageValue() + amount;
        if (next < stack.getMaxDamage()) {
            stack.setDamageValue(next);
            return;
        }
        player.setItemInHand(hand, brokenStaff(stack));
        player.awardStat(net.minecraft.stats.Stats.ITEM_BROKEN.get(stack.getItem()));
    }

    /**
     * Copies the staff into the damaged variant and drops the durability and attribute components.
     */
    public static ItemStack brokenStaff(ItemStack staff) {
        ItemStack damaged = new ItemStack(ARItems.DAMAGED_STAFF.get());
        damaged.applyComponents(staff.getComponentsPatch());
        damaged.remove(DataComponents.MAX_DAMAGE);
        damaged.remove(DataComponents.DAMAGE);
        damaged.remove(DataComponents.ATTRIBUTE_MODIFIERS);
        damaged.remove(DataComponents.REPAIR_COST);
        return damaged;
    }

    /**
     * Fires one basic missile: no mana, one durability and a short cooldown shared by the staff.
     */
    public static boolean fireMissile(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof StaffItem) || player.getCooldowns().isOnCooldown(stack.getItem())) {
            return false;
        }
        StaffMissile missile = StaffMissile.create(player, stack);
        player.level().addFreshEntity(missile);
        player.getCooldowns().addCooldown(stack.getItem(), StaffMissile.COOLDOWN_TICKS);
        damageStaff(player, stack, InteractionHand.MAIN_HAND, CAST_COST);
        return true;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        StaffAttributes attributes = stack.get(ARDataComponents.STAFF_ATTRIBUTES.get());
        if (attributes == null) {
            tooltip.add(Component.translatable(PREFIX + "hint").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(PREFIX + "select").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.translatable(PREFIX + "stats").withStyle(ChatFormatting.GOLD));
        appendStats(stack, tooltip);
        tooltip.add(Component.translatable(PREFIX + "missile_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(PREFIX + "select").withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * Shared attribute, part and rune lines for both the working and the damaged staff.
     */
    static void appendStats(ItemStack stack, List<Component> tooltip) {
        StaffAttributes attributes = stack.get(ARDataComponents.STAFF_ATTRIBUTES.get());
        if (attributes == null) {
            return;
        }
        tooltip.add(Component.translatable(PREFIX + "stat.durability", attributes.durability())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "stat.melee", format(attributes.melee()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "stat.missile", format(attributes.missile()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "stat.spell_power", percent(attributes.spellPower()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "stat.efficiency", percent(attributes.efficiency()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "stat.attack_speed", format(attributes.attackSpeed()))
                .withStyle(ChatFormatting.GRAY));
        attributes.affinities().forEach((school, value) -> tooltip.add(Component
                .translatable(PREFIX + "stat.affinity",
                        Component.translatable(SpellDefinitions.schoolNameKey(school)), percent(value))
                .withStyle(ChatFormatting.DARK_GRAY)));
        List<ItemStack> parts = stack.get(ARDataComponents.STAFF_PARTS.get());
        if (parts != null) {
            tooltip.add(Component.translatable(PREFIX + "parts").withStyle(ChatFormatting.DARK_GRAY));
            for (ItemStack part : parts) {
                tooltip.add(Component.literal(" - ").append(part.getHoverName())
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        List<ResourceLocation> runes = stack.get(ARDataComponents.STAFF_RUNES.get());
        if (runes != null && !runes.isEmpty()) {
            tooltip.add(Component.translatable(PREFIX + "runes").withStyle(ChatFormatting.DARK_GRAY));
            for (ResourceLocation rune : runes) {
                tooltip.add(Component.literal(" - ")
                        .append(Component.translatable(RuneDefinitions.nameKey(rune)))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        ResourceLocation school = stack.get(ARDataComponents.STAFF_SCHOOL.get());
        if (school != null) {
            tooltip.add(Component.translatable(PREFIX + "missile_school",
                            Component.translatable(SpellDefinitions.schoolNameKey(school)))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String percent(double value) {
        return String.format(Locale.ROOT, "%+.0f%%", value * 100.0);
    }
}
