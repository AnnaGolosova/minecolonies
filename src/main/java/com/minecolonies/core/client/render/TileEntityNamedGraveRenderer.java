package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.ModBlocks;
import com.minecolonies.api.blocks.huts.AbstractBlockMinecoloniesDefault;
import com.minecolonies.core.tileentities.TileEntityNamedGrave;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class TileEntityNamedGraveRenderer implements BlockEntityRenderer<TileEntityNamedGrave, TileEntityNamedGraveRenderer.GraveRenderState>
{
    /**
     * Basic rotation to achieve a certain direction.
     */
    private static final int BASIC_ROTATION = 90;

    /**
     * 26.1: what the renderer copies from the grave.
     */
    public static class GraveRenderState extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
    {
        @org.jetbrains.annotations.Nullable
        public Direction             facing;
        public java.util.List<String> lines = java.util.List.of();
    }

    public TileEntityNamedGraveRenderer(final BlockEntityRendererProvider.Context context)
    {
        super();
    }

    @Override
    public GraveRenderState createRenderState()
    {
        return new GraveRenderState();
    }

    @Override
    public void extractRenderState(
      final TileEntityNamedGrave tileEntity,
      final GraveRenderState state,
      final float partialTicks,
      final net.minecraft.world.phys.Vec3 cameraPosition,
      @org.jetbrains.annotations.Nullable final net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        final BlockState blockState = tileEntity.getBlockState();
        state.facing = blockState.getBlock() == ModBlocks.blockNamedGrave ? blockState.getValue(AbstractBlockMinecoloniesDefault.FACING) : null;
        state.lines = tileEntity.getTextLines().isEmpty() ? java.util.List.of("Unknown Citizen") : java.util.List.copyOf(tileEntity.getTextLines());
    }

    @Override
    public void submit(final GraveRenderState state, final PoseStack matrixStack, final net.minecraft.client.renderer.SubmitNodeCollector collector, final net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (state.facing == null)
        {
            return;
        }
        matrixStack.pushPose();
        switch (state.facing)
        {
            case NORTH:
                matrixStack.translate(0.5f, 1.18F, 0.48F); //in front of the center point of the name plate
                matrixStack.scale(0.006F, -0.006F, 0.006F); //size of the text font
                matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION * 2));
                break;
            case SOUTH:
                matrixStack.translate(0.5f, 1.18F, 0.54F);
                matrixStack.scale(0.006F, -0.006F, 0.006F);
                break;
            case EAST:
                matrixStack.translate(0.54f, 1.18F, 0.5F);
                matrixStack.scale(0.006F, -0.006F, 0.006F);
                matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION));
                break;
            case WEST:
                matrixStack.translate(0.48f, 1.18F, 0.5F);
                matrixStack.scale(0.006F, -0.006F, 0.006F);
                matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION * 3));
                break;
            default:
                break;
        }

        final Font font = Minecraft.getInstance().font;
        for (int i = 0; i < state.lines.size(); i++)
        {
            String text = state.lines.get(i);
            if (text.length() > 20)
            {
                text = text.substring(0, 20);
            }
            final FormattedCharSequence line = FormattedCharSequence.forward(text, Style.EMPTY);
            final float x = (float) (-font.width(line) / 2);
            collector.submitText(matrixStack, x, i * 10f, line, false, Font.DisplayMode.NORMAL, state.lightCoords, 0xdcdcdc00, 0, 0);
        }
        matrixStack.popPose();
    }
}
