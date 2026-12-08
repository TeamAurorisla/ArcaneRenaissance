package net.aurorisla.renaissance.arcane.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

final class AlembicLiquidRenderer {
    private static final int TILE_SIZE = 16;
    private static final int MATERIAL_ALPHA = Math.round(255 * 0.35F);
    private final AlembicMaterialColors materialColors = new AlembicMaterialColors();

    int render(GuiGraphics graphics, AlembicMenu.View contents, int x, int y, int width, int height) {
        FluidStack solvent = contents.solvent();
        if (solvent.isEmpty()) {
            return 0;
        }
        int fill = Mth.clamp(Mth.ceil((float) solvent.getAmount() * height / AlembicBlockEntity.SOLVENT_CAPACITY), 1, height);
        int bottom = y + height;
        int liquidTop = bottom - fill;
        IClientFluidTypeExtensions extension = IClientFluidTypeExtensions.of(solvent.getFluid());
        int tint = extension.getTintColor(solvent);
        ResourceLocation texture = extension.getStillTexture(solvent);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
        if (sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            graphics.fill(x, liquidTop, x + width, bottom, tint);
        } else {
            if ((tint & 0xFFFFFF) != 0xFFFFFF) {
                // Translucent tinted sprites such as water blend with the liquid's color inside the tower.
                graphics.fill(x, liquidTop, x + width, bottom, tint | 0xFF000000);
            }
            float red = FastColor.ARGB32.red(tint) / 255.0F;
            float green = FastColor.ARGB32.green(tint) / 255.0F;
            float blue = FastColor.ARGB32.blue(tint) / 255.0F;
            float alpha = FastColor.ARGB32.alpha(tint) / 255.0F;
            graphics.enableScissor(x, liquidTop, x + width, bottom);
            try {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                for (int tileY = bottom - TILE_SIZE; tileY + TILE_SIZE > liquidTop; tileY -= TILE_SIZE) {
                    for (int tileX = x; tileX < x + width; tileX += TILE_SIZE) {
                        graphics.blit(tileX, tileY, 0, TILE_SIZE, TILE_SIZE, sprite, red, green, blue, alpha);
                    }
                }
            } finally {
                graphics.disableScissor();
                RenderSystem.disableBlend();
            }
        }

        int material = this.materialColors.mixture(contents.materials());
        if (material >= 0) {
            // Keep the solvent's animated pattern and blend its displayed color with the material color.
            graphics.fill(x, liquidTop, x + width, bottom, MATERIAL_ALPHA << 24 | material);
        }
        return fill;
    }
}
