package com.minecolonies.core.compatibility.jei;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

/**
 * JEI GUI rendering utility helpers
 */
public class RenderHelper
{
    /**
     * Render a block model on a GUI.
     *
     * @param matrixStack matrix
     * @param block the blockstate to render
     * @param x horizontal center position
     * @param y vertical bottom position
     * @param z distance from camera
     * @param pitch rotation forwards
     * @param yaw rotation sideways
     * @param scale scaling factor
     */
    public static void renderBlock(final GuiGraphicsExtractor ctx, final BlockState block, final float x, final float y, final float z, final float pitch, final float yaw, final float scale)
    {
        // 26.1: GUI drawing is 2D; the block is drawn as its item icon (pitch, yaw and z are no longer used).
        final net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(block.getBlock());
        final float size = scale / 16F;
        ctx.pose().pushMatrix();
        ctx.pose().translate(x - 8 * size, y - 16 * size);
        ctx.pose().scale(size, size);
        ctx.item(stack, 0, 0);
        ctx.pose().popMatrix();
    }
}
