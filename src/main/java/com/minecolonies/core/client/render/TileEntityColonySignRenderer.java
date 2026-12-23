package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.ModBlocks;
import com.minecolonies.core.client.render.worldevent.WorldEventContext;
import com.minecolonies.core.tileentities.TileEntityColonySign;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Style;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.List;

import static com.minecolonies.api.util.constant.TranslationConstants.NEXT;
import static com.minecolonies.api.util.constant.TranslationConstants.PREVIOUS;
import static com.minecolonies.core.blocks.BlockColonySign.CONNECTED;

@OnlyIn(Dist.CLIENT)
public class TileEntityColonySignRenderer implements BlockEntityRenderer<TileEntityColonySign, TileEntityColonySignRenderer.SignRenderState>
{
    /**
     * 26.1: what the renderer copies from the colony sign. The text is prepared here, the sign block model is
     * resolved by the vanilla block model resolver and drawn rotated towards the colony.
     */
    public static class SignRenderState extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
    {
        public boolean visible;
        public float   rotation;
        public final net.minecraft.client.renderer.block.BlockModelRenderState signModel = new net.minecraft.client.renderer.block.BlockModelRenderState();
        /** Lines of text with their line number and vertical offset. */
        public final List<SignLine> lines = new java.util.ArrayList<>();
    }

    public record SignLine(String text, int line, float offset) {}

    private final net.minecraft.client.renderer.block.BlockModelResolver blockModelResolver;

    public TileEntityColonySignRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.blockModelResolver = context.blockModelResolver();
    }

    @Override
    public SignRenderState createRenderState()
    {
        return new SignRenderState();
    }

    @Override
    public void extractRenderState(
      final TileEntityColonySign tileEntity,
      final SignRenderState state,
      final float partialTicks,
      final Vec3 cameraPosition,
      @org.jetbrains.annotations.Nullable final net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        final BlockState blockState = tileEntity.getBlockState();
        state.visible = blockState.getBlock() == ModBlocks.blockColonySign;
        state.lines.clear();
        if (!state.visible)
        {
            return;
        }
        state.rotation = tileEntity.getRelativeRotation();
        final boolean connected = tileEntity.getTargetColonyId() != tileEntity.getCachedSignAboveColony();
        this.blockModelResolver.update(state.signModel, ModBlocks.blockColonySign.defaultBlockState().setValue(CONNECTED, connected),
          net.minecraft.client.renderer.entity.AbstractMinecartRenderer.BLOCK_DISPLAY_CONTEXT);

        final String colonyName = tileEntity.getColonyName();
        final int distance = tileEntity.getColonyDistance();
        if (colonyName.isEmpty())
        {
            state.lines.add(new SignLine("Unknown Colony", 0, 0));
            state.lines.add(new SignLine(Component.translatable("com.minecolonies.coremod.dist.blocks", distance).getString(), 3, 0));
        }
        else
        {
            final String targetColonyName = tileEntity.getTargetColonyName();
            if (!targetColonyName.isEmpty() && connected)
            {
                addColonyName(state, colonyName, distance, -10);
                addColonyName(state, targetColonyName, tileEntity.getTargetColonyDistance(), -60);
            }
            else
            {
                addColonyName(state, colonyName, distance, -35);
            }
        }
    }

    /**
     * The name (split in up to two lines) and distance of a colony at an offset.
     */
    private static void addColonyName(final SignRenderState state, final String colonyName, final int distance, final int offset)
    {
        final Font font = Minecraft.getInstance().font;
        if (font.width(colonyName) > 90)
        {
            final List<FormattedText> splitName = font.getSplitter().splitLines(colonyName, 90, Style.EMPTY);
            for (int i = 0; i < Math.min(2, splitName.size()); i++)
            {
                state.lines.add(new SignLine(splitName.get(i).getString(), i, offset));
            }
        }
        else
        {
            state.lines.add(new SignLine(colonyName, 0, offset));
        }
        state.lines.add(new SignLine(Component.translatable("com.minecolonies.coremod.dist.blocks", distance).getString(), 3, offset));
    }

    @Override
    public void submit(final SignRenderState state, final PoseStack matrixStack, final net.minecraft.client.renderer.SubmitNodeCollector collector, final net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        matrixStack.mulPose(Axis.YP.rotationDegrees(state.rotation));
        matrixStack.translate(-0.5, -0.5, -0.5);
        if (!state.signModel.isEmpty())
        {
            state.signModel.submit(matrixStack, collector, state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
        }
        matrixStack.popPose();

        submitTextOnSide(state, matrixStack, collector, true);
        submitTextOnSide(state, matrixStack, collector, false);
    }

    private static void submitTextOnSide(final SignRenderState state, final PoseStack matrixStack, final net.minecraft.client.renderer.SubmitNodeCollector collector, final boolean mirrored)
    {
        matrixStack.pushPose();
        matrixStack.translate(0.5f, 0.5F, 0.5f);
        matrixStack.mulPose(Axis.YP.rotationDegrees(state.rotation));
        if (mirrored)
        {
            matrixStack.mulPose(Axis.YP.rotationDegrees(180));
        }
        matrixStack.translate(-0.0f, -0.1F, 0.2f);
        matrixStack.scale(0.007F, -0.007F, 0.007F);

        final Font font = Minecraft.getInstance().font;
        for (final SignLine signLine : state.lines)
        {
            String text = signLine.text();
            if (text.length() > 20)
            {
                text = text.substring(0, 20);
            }
            final FormattedCharSequence line = FormattedCharSequence.forward(text, Style.EMPTY);
            final float x = (float) (-font.width(line) / 2);
            collector.submitText(matrixStack, x, signLine.line() * 8f + signLine.offset(), line, false, Font.DisplayMode.NORMAL, state.lightCoords, 0xdcdcdc00, 0, 0);
        }
        matrixStack.popPose();
    }

    public static void renderSignHover(final WorldEventContext context)
    {
        final HitResult rayTraceResult = Minecraft.getInstance().hitResult;
        if (!(rayTraceResult instanceof final BlockHitResult blockRayTraceResult) || blockRayTraceResult.getType() == HitResult.Type.MISS)
            return;

        final BlockPos posAtCamera = blockRayTraceResult.getBlockPos();
        if (context.clientLevel.getBlockState(posAtCamera).getBlock() != ModBlocks.blockColonySign)
        {
            return;
        }

        if (context.clientLevel.getBlockEntity(posAtCamera) instanceof TileEntityColonySign tileEntityColonySign)
        {
            if (!BlockPos.ZERO.equals(tileEntityColonySign.getPreviousPos()))
            {
                renderTextBoxAtPos(context, tileEntityColonySign.getPreviousPos(), List.of(Component.translatable(PREVIOUS).getString()));
            }
            if (!BlockPos.ZERO.equals(tileEntityColonySign.getNextPosition()))
            {
                renderTextBoxAtPos(context, tileEntityColonySign.getNextPosition(), List.of(Component.translatable(NEXT).getString()));
            }
        }
    }

    private static void renderTextBoxAtPos(final WorldEventContext context, final BlockPos pos, final List<String> text)
    {
        context.pushPoseCameraToPos(pos);
        context.renderLineBoxWithShadow(BlockPos.ZERO, 0xffffffff, WorldEventContext.DEFAULT_LINE_WIDTH * 2);
        context.popPose();
        renderDebugText(pos, text, context.poseStack, true, 3, 2.5f, context.bufferSource, context.cameraPosition);
    }

    public static void renderDebugText(final BlockPos renderPos,
        final List<String> text,
        final PoseStack matrixStack,
        final boolean forceWhite,
        final int mergeEveryXListElements,
        final float scale,
        final MultiBufferSource buffer, final Vec3 cameraPosition)
    {
        if (mergeEveryXListElements < 1)
        {
            throw new IllegalArgumentException("mergeEveryXListElements is less than 1");
        }

        final org.joml.Quaternionf cameraRotation = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        final int cap = text.size();
        if (cap > 0)
        {
            final Font fontrenderer = Minecraft.getInstance().font;

            matrixStack.pushPose();
            matrixStack.translate(renderPos.getX() + 0.5d - cameraPosition.x(), renderPos.getY() + 0.6d - cameraPosition.y(), renderPos.getZ() + 0.5d - cameraPosition.z());
            matrixStack.mulPose(cameraRotation);
            matrixStack.scale(0.014f, -0.014f, 0.014f);

            final float backgroundTextOpacity = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            final int alphaMask = (int) (backgroundTextOpacity * 255.0F) << 24;

            final Matrix4f rawPosMatrix = matrixStack.last().pose();
            rawPosMatrix.scale(scale, scale, scale);

            for (int i = 0; i < cap; i += mergeEveryXListElements)
            {
                final MutableComponent renderText = Component.literal(
                    mergeEveryXListElements == 1 ? text.get(i) : text.subList(i, Math.min(i + mergeEveryXListElements, cap)).toString());
                final float textCenterShift = (float) (-fontrenderer.width(renderText) / 2);

                fontrenderer.drawInBatch(renderText,
                    textCenterShift,
                    0,
                    forceWhite ? 0xffffffff : 0x20ffffff,
                    false,
                    rawPosMatrix,
                    buffer,
                    Font.DisplayMode.SEE_THROUGH,
                    alphaMask,
                    0x00f000f0);
                if (!forceWhite)
                {
                    fontrenderer.drawInBatch(renderText, textCenterShift, 0, 0xffffffff, false, rawPosMatrix, buffer, Font.DisplayMode.NORMAL, 0, 0x00f000f0);
                }
                matrixStack.translate(0.0d, fontrenderer.lineHeight + 1, 0.0d);
            }

            matrixStack.popPose();
        }
    }
}
