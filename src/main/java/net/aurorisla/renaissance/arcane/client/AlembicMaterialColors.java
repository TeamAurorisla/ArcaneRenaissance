package net.aurorisla.renaissance.arcane.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.*;

final class AlembicMaterialColors {
    private static final int NO_COLOR = -1;
    private static final int SAMPLE_LIMIT = 32;
    private static final double COLOR_GROUP_RADIUS_SQUARED = 0.12 * 0.12;
    private static final double LIGHTNESS_WEIGHT = 0.45;
    private static final double LIGHTNESS_QUANTILE = 0.70;

    private final Map<Material, Integer> sampled = new HashMap<>();
    private BakedModel lastMissingModel;
    private List<ItemStack> previousMaterials = List.of();
    private List<Integer> previousOverrides = List.of();
    private int previousColor = NO_COLOR;

    int mixture(List<ItemStack> materials) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel missingModel = minecraft.getModelManager().getMissingModel();
        List<Integer> overrides = materials.stream()
                .map(stack -> stack.getItemHolder().getData(ARDataMaps.ALEMBIC_MATERIAL_COLOR))
                .toList();
        if (missingModel != this.lastMissingModel) {
            this.sampled.clear();
            this.lastMissingModel = missingModel;
        } else if (ItemStack.listMatches(materials, this.previousMaterials) && overrides.equals(this.previousOverrides)) {
            return this.previousColor;
        }
        this.previousMaterials = materials;
        this.previousOverrides = overrides;

        Set<Material> activeSamples = new HashSet<>();
        int red = 0;
        int green = 0;
        int blue = 0;
        int total = 0;
        for (int index = 0; index < materials.size(); index++) {
            ItemStack stack = materials.get(index);
            Integer explicit = overrides.get(index);
            int color;
            if (explicit == null) {
                Material material = new Material(stack.copyWithCount(1));
                activeSamples.add(material);
                color = this.sampled.computeIfAbsent(material, key -> sampleModel(minecraft, key.stack()));
            } else {
                color = explicit;
            }
            if (color != NO_COLOR) {
                int count = stack.getCount();
                red += FastColor.ARGB32.red(color) * count;
                green += FastColor.ARGB32.green(color) * count;
                blue += FastColor.ARGB32.blue(color) * count;
                total += count;
            }
        }
        this.sampled.keySet().retainAll(activeSamples);
        this.previousColor = total == 0 ? NO_COLOR : FastColor.ARGB32.color(0,
                (red + total / 2) / total, (green + total / 2) / total, (blue + total / 2) / total);
        return this.previousColor;
    }

    private static int sampleModel(Minecraft minecraft, ItemStack stack) {
        BakedModel model = minecraft.getItemRenderer().getModel(stack, minecraft.level, null, 0);
        if (model == minecraft.getModelManager().getMissingModel()) {
            return NO_COLOR;
        }
        Set<Layer> layers = new LinkedHashSet<>();
        if (!model.isGui3d() && !model.isCustomRenderer()) {
            for (BakedModel pass : model.getRenderPasses(stack, false)) {
                for (BakedQuad quad : pass.getQuads(null, null, RandomSource.create(42))) {
                    if (quad.getDirection() == Direction.SOUTH) {
                        int tint = quad.getTintIndex() < 0 ? -1 : minecraft.getItemColors().getColor(stack, quad.getTintIndex());
                        layers.add(new Layer(quad.getSprite(), tint));
                    }
                }
            }
        }
        if (layers.isEmpty()) {
            layers.add(new Layer(model.getParticleIcon(), minecraft.getItemColors().getColor(stack, 0)));
        }
        layers.removeIf(layer -> layer.sprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()));
        if (layers.isEmpty()) {
            return NO_COLOR;
        }

        int sourceWidth = layers.stream().mapToInt(layer -> layer.sprite().contents().width()).max().orElseThrow();
        int sourceHeight = layers.stream().mapToInt(layer -> layer.sprite().contents().height()).max().orElseThrow();
        float scale = Math.min(1.0F, (float) SAMPLE_LIMIT / Math.max(sourceWidth, sourceHeight));
        int width = Math.max(1, Math.round(sourceWidth * scale));
        int height = Math.max(1, Math.round(sourceHeight * scale));
        int[] pixels = new int[width * height];
        for (Layer layer : layers) {
            layer.compose(pixels, width, height);
        }
        return representativeColor(pixels, width, height);
    }

    private static int representativeColor(int[] pixels, int width, int height) {
        Map<Integer, Double> weights = new HashMap<>();
        int step = Math.max(1, Math.min(width, height) / 16);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = pixels[y * width + x];
                int alpha = FastColor.ARGB32.alpha(pixel);
                if (alpha == 0) {
                    continue;
                }
                int neighboringAlpha = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int neighborX = x + dx * step;
                        int neighborY = y + dy * step;
                        if ((dx != 0 || dy != 0) && neighborX >= 0 && neighborX < width && neighborY >= 0 && neighborY < height) {
                            neighboringAlpha += FastColor.ARGB32.alpha(pixels[neighborY * width + neighborX]);
                        }
                    }
                }
                double coverage = neighboringAlpha / (8.0 * 255);
                double opacity = alpha / 255.0;
                weights.merge(pixel & 0xFFFFFF, opacity * opacity * (0.35 + 0.65 * coverage * coverage), Double::sum);
            }
        }
        if (weights.isEmpty()) {
            return NO_COLOR;
        }
        List<Shade> shades = weights.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(entry -> Shade.of(entry.getKey(), entry.getValue())).toList();
        Shade center = shades.getFirst();
        double bestSupport = -1;
        for (Shade candidate : shades) {
            double support = 0;
            for (Shade shade : shades) {
                support += shade.weight() * Math.max(0, 1 - candidate.distanceSquared(shade) / COLOR_GROUP_RADIUS_SQUARED);
            }
            if (support > bestSupport || (support == bestSupport && candidate.weight() >= center.weight())) {
                center = candidate;
                bestSupport = support;
            }
        }
        Shade dominant = center;
        List<Shade> group = shades.stream().filter(shade -> dominant.distanceSquared(shade) <= COLOR_GROUP_RADIUS_SQUARED)
                .sorted(Comparator.comparingDouble(Shade::lightness).thenComparingInt(Shade::rgb)).toList();
        double target = group.stream().mapToDouble(Shade::weight).sum() * LIGHTNESS_QUANTILE;
        double accumulated = 0;
        for (Shade shade : group) {
            accumulated += shade.weight();
            if (accumulated >= target) {
                return shade.rgb();
            }
        }
        return group.getLast().rgb();
    }

    private record Layer(TextureAtlasSprite sprite, int tint) {
        void compose(int[] canvas, int width, int height) {
            SpriteContents spriteContents = this.sprite.contents();
            NativeImage image = spriteContents.getOriginalImage();
            for (int y = 0; y < height; y++) {
                int sampleY = (2 * y + 1) * spriteContents.height() / (2 * height);
                for (int x = 0; x < width; x++) {
                    int sampleX = (2 * x + 1) * spriteContents.width() / (2 * width);
                    int pixel = image.getPixelRGBA(sampleX, sampleY);
                    int alpha = FastColor.ABGR32.alpha(pixel);
                    if (alpha == 0) {
                        continue;
                    }
                    int red = FastColor.ABGR32.red(pixel) * FastColor.ARGB32.red(this.tint) / 255;
                    int green = FastColor.ABGR32.green(pixel) * FastColor.ARGB32.green(this.tint) / 255;
                    int blue = FastColor.ABGR32.blue(pixel) * FastColor.ARGB32.blue(this.tint) / 255;
                    int index = y * width + x;
                    int background = canvas[index];
                    int foregroundWeight = alpha * 255;
                    int backgroundWeight = FastColor.ARGB32.alpha(background) * (255 - alpha);
                    int weight = foregroundWeight + backgroundWeight;
                    canvas[index] = FastColor.ARGB32.color((weight + 127) / 255,
                            (red * foregroundWeight + FastColor.ARGB32.red(background) * backgroundWeight + weight / 2) / weight,
                            (green * foregroundWeight + FastColor.ARGB32.green(background) * backgroundWeight + weight / 2) / weight,
                            (blue * foregroundWeight + FastColor.ARGB32.blue(background) * backgroundWeight + weight / 2) / weight);
                }
            }
        }
    }

    private record Material(ItemStack stack) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Material(
                    ItemStack stack1
            ) && ItemStack.isSameItemSameComponents(this.stack, stack1);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(this.stack);
        }
    }

    private record Shade(int rgb, double weight, double lightness, double a, double b) {
        static Shade of(int rgb, double weight) {
            double red = linear(FastColor.ARGB32.red(rgb));
            double green = linear(FastColor.ARGB32.green(rgb));
            double blue = linear(FastColor.ARGB32.blue(rgb));
            // Björn Ottosson's linear sRGB to Oklab transform.
            double l = Math.cbrt(0.4122214708 * red + 0.5363325363 * green + 0.0514459929 * blue);
            double m = Math.cbrt(0.2119034982 * red + 0.6806995451 * green + 0.1073969566 * blue);
            double s = Math.cbrt(0.0883024619 * red + 0.2817188376 * green + 0.6299787005 * blue);
            return new Shade(rgb, weight,
                    0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
                    1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
                    0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s);
        }

        double distanceSquared(Shade other) {
            double dl = LIGHTNESS_WEIGHT * (this.lightness - other.lightness);
            double da = this.a - other.a;
            double db = this.b - other.b;
            return dl * dl + da * da + db * db;
        }

        private static double linear(int channel) {
            double value = channel / 255.0;
            return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
        }
    }
}
