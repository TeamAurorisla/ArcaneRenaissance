package net.aurorisla.renaissance.arcane.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class MortarRenderer implements BlockEntityRenderer<MortarBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final Font font;

    public MortarRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.font = context.getFont();
    }

    @Override
    public void render(MortarBlockEntity mortar, float partialTick, @NotNull PoseStack poses, @NotNull MultiBufferSource buffers,
                       int light, int overlay) {
        ItemStack recent = mortar.recentInput();
        if (recent.isEmpty()) {
            return;
        }

        poses.pushPose();
        poses.translate(0.5, 0.30, 0.5);
        poses.mulPose(Axis.XP.rotationDegrees(90));
        poses.scale(0.32F, 0.32F, 0.32F);
        this.itemRenderer.renderStatic(recent, ItemDisplayContext.FIXED, light, overlay, poses, buffers, mortar.getLevel(), 0);
        poses.popPose();

        int entries = 0;
        for (int slot = 0; slot < MortarBlockEntity.INPUT_SLOTS; slot++) {
            if (!mortar.getInput(slot).isEmpty()) {
                entries++;
            }
        }

        poses.pushPose();
        poses.translate(0.5, 0.72, 0.5);
        poses.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        int index = 0;
        for (int slot = 0; slot < MortarBlockEntity.INPUT_SLOTS; slot++) {
            ItemStack stack = mortar.getInput(slot);
            if (stack.isEmpty()) {
                continue;
            }

            poses.pushPose();
            poses.translate((index++ - (entries - 1) * 0.5) * 0.29 - 0.035, 0.0, 0.0);
            poses.pushPose();
            poses.scale(0.19F, 0.19F, 0.19F);
            this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poses, buffers, mortar.getLevel(), slot);
            poses.popPose();
            poses.translate(0.06, -0.055, 0.02);
            poses.scale(0.012F, -0.012F, 0.012F);
            this.font.drawInBatch(Integer.toString(stack.getCount()), 0.0F, 0.0F, 0xFFFFFFFF, true,
                    poses.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
            poses.popPose();
        }
        poses.popPose();
    }

    @Override
    public int getViewDistance() {
        return 16;
    }
}
