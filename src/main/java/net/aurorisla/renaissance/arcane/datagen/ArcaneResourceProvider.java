package net.aurorisla.renaissance.arcane.datagen;

import com.iafenvoy.saturn.Saturn;
import com.iafenvoy.saturn.data.SpriteIcon;
import com.iafenvoy.saturn.data.resource.Resource;
import com.iafenvoy.saturn.data.resource.ResourceBar;
import com.iafenvoy.saturn.data.resourcebar.ResourceBarVisibility;
import com.iafenvoy.saturn.data.resourcebar.builtin.context.SelfHudContext;
import com.iafenvoy.saturn.data.resourcebar.builtin.renderdata.TexturedRenderData;
import com.iafenvoy.saturn.data.resourcebar.builtin.visibility.AlwaysVisibility;
import com.iafenvoy.saturn.data.resourcebar.builtin.visibility.NonZeroVisibility;
import com.iafenvoy.saturn.registry.SaturnResourceKeys;
import com.iafenvoy.saturn.util.formula.number.Constant;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ARResources;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the Saturn resources and self HUD bars for the mana pools.
 *
 * <p>The bars reuse Saturn's {@code gui/resource_bar} sheet. Each style is a 71x5 bar at x 0..70, one style every
 * ten pixels from y 0: the dark row is used as the empty track and the coloured rows as the fill.
 */
public final class ArcaneResourceProvider extends DatapackBuiltinEntriesProvider {
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath(Saturn.MOD_ID, "textures/gui/resource_bar.png");
    private static final int SHEET_SIZE = 256;
    private static final int BAR_WIDTH = 71;
    private static final int BAR_HEIGHT = 5;
    private static final int TRACK_ROW = 0;
    private static final int STABLE_ROW = 20;
    private static final int DYNAMIC_ROW = 40;
    private static final int OVERLOAD_ROW = 80;
    private static final int TEXT_COLOR = 0xFFFFFF;

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(SaturnResourceKeys.RESOURCE, ArcaneResourceProvider::bootstrap);

    public ArcaneResourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(ArcaneRenaissance.MOD_ID));
    }

    @Override
    public @NotNull String getName() {
        return "Arcane Saturn Resources";
    }

    private static void bootstrap(BootstrapContext<Resource> context) {
        context.register(ARResources.STABLE_MANA_KEY, resource(10.0, bar(0, STABLE_ROW, AlwaysVisibility.INSTANCE)));
        context.register(ARResources.DYNAMIC_MANA_KEY, resource(10.0, bar(1, DYNAMIC_ROW, AlwaysVisibility.INSTANCE)));
        context.register(ARResources.MANA_OVERLOAD_KEY, resource(60.0, bar(2, OVERLOAD_ROW, NonZeroVisibility.INSTANCE)));
    }

    private static Resource resource(double maximum, ResourceBar bar) {
        return new Resource(new Constant(0.0), new Constant(0.0), new Constant(maximum), Optional.empty(),
                TEXT_COLOR, List.of(bar));
    }

    private static ResourceBar bar(int order, int fillRow, ResourceBarVisibility visibility) {
        TexturedRenderData renderer = new TexturedRenderData(icon(TRACK_ROW), icon(fillRow), BAR_WIDTH, BAR_HEIGHT,
                TEXT_COLOR, true);
        return new ResourceBar(SelfHudContext.INSTANCE, ResourceBar.Anchor.RIGHT, order, visibility, renderer,
                ResourceBar.ValueDisplay.NONE, OptionalDouble.empty());
    }

    private static SpriteIcon icon(int row) {
        return new SpriteIcon(Optional.empty(), Optional.of(SHEET),
                Optional.of(new SpriteIcon.Region(0, row, SHEET_SIZE, SHEET_SIZE)), 0, 0);
    }
}
