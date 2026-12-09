package net.aurorisla.renaissance.arcane.datagen;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ARSpellSchools;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageKind;
import net.aurorisla.renaissance.arcane.spell.combat.SpellDamageTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Magical spell damage ignores armour; physical spell damage keeps the default behaviour.
 */
public final class ArcaneDamageTypeTagsProvider extends DamageTypeTagsProvider {
    public ArcaneDamageTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                        ExistingFileHelper files) {
        super(output, registries, ArcaneRenaissance.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        TagAppender<DamageType> bypassesArmor = this.tag(DamageTypeTags.BYPASSES_ARMOR);
        for (ResourceLocation school : ARSpellSchools.BUILT_IN) {
            bypassesArmor.add(SpellDamageTypes.key(school, SpellDamageKind.MAGICAL));
        }
    }

    @Override
    public @NotNull String getName() {
        return "Arcane Damage Type Tags";
    }
}
