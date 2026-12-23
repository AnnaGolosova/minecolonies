package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.huts.AbstractBlockMinecoloniesDefault;
import com.minecolonies.api.tileentities.AbstractTileEntityScarecrow;
import com.minecolonies.api.tileentities.ScareCrowType;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.blocks.BlockScarecrow;
import com.minecolonies.core.client.model.ScarecrowModel;
import com.minecolonies.core.event.ClientRegistryHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

/**
 * Class to render the scarecrow.
 * 26.1: render state + submitted model; the lantern is a block model submitted with the vanilla block model resolver.
 */
@OnlyIn(Dist.CLIENT)
public class TileEntityScarecrowRenderer implements BlockEntityRenderer<AbstractTileEntityScarecrow, TileEntityScarecrowRenderer.ScarecrowRenderState>
{
    private static final float BLOCK_MIDDLE   = 0.5F;
    private static final float YOFFSET        = 1.5F;
    private static final int   ROTATION       = 180;
    private static final int   BASIC_ROTATION = 90;

    public static final SpriteId SCARECROW_A = new SpriteId(AtlasIds.BLOCKS, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/blockscarecrowpumpkin"));
    public static final SpriteId SCARECROW_B = new SpriteId(AtlasIds.BLOCKS, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/blockscarecrownormal"));

    /**
     * What the renderer copies from the scarecrow.
     */
    public static class ScarecrowRenderState extends BlockEntityRenderState
    {
        public boolean   visible;
        @Nullable
        public Direction facing;
        public boolean   pumpkinHead;
        public boolean   lantern;
        public final BlockModelRenderState lanternModel = new BlockModelRenderState();
    }

    private final ScarecrowModel      model;
    private final SpriteGetter        sprites;
    private final BlockModelResolver  blockModelResolver;

    public TileEntityScarecrowRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.model = new ScarecrowModel(context.bakeLayer(ClientRegistryHandler.SCARECROW));
        this.sprites = context.sprites();
        this.blockModelResolver = context.blockModelResolver();
    }

    @Override
    public ScarecrowRenderState createRenderState()
    {
        return new ScarecrowRenderState();
    }

    @Override
    public void extractRenderState(
      final AbstractTileEntityScarecrow te,
      final ScarecrowRenderState state,
      final float partialTicks,
      final Vec3 cameraPosition,
      @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(te, state, partialTicks, cameraPosition, breakProgress);
        final BlockState blockState = te.getBlockState();
        state.visible = blockState.getBlock() instanceof BlockScarecrow && blockState.getValue(BlockScarecrow.HALF) != DoubleBlockHalf.UPPER;
        if (!state.visible)
        {
            return;
        }
        state.facing = blockState.getValue(AbstractBlockMinecoloniesDefault.FACING);
        state.pumpkinHead = te.getScarecrowType() == ScareCrowType.PUMPKINHEAD;
        state.lantern = blockState.getValue(BlockScarecrow.LANTERN);
        if (state.lantern)
        {
            this.blockModelResolver.update(state.lanternModel, Blocks.LANTERN.defaultBlockState(), AbstractMinecartRenderer.BLOCK_DISPLAY_CONTEXT);
        }
        else
        {
            state.lanternModel.clear();
        }
    }

    @Override
    public void submit(final ScarecrowRenderState state, final PoseStack matrixStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }
        matrixStack.pushPose();
        matrixStack.translate(BLOCK_MIDDLE, YOFFSET, BLOCK_MIDDLE);
        matrixStack.mulPose(Axis.ZP.rotationDegrees(ROTATION));
        if (state.facing != null)
        {
            switch (state.facing)
            {
                case EAST -> matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION));
                case SOUTH -> matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION * 2));
                case WEST -> matrixStack.mulPose(Axis.YP.rotationDegrees(BASIC_ROTATION * 3));
                default -> { }
            }
        }

        collector.submitModel(this.model, Unit.INSTANCE, matrixStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1,
          state.pumpkinHead ? SCARECROW_A : SCARECROW_B, this.sprites, 0, state.breakProgress);

        if (state.lantern && !state.lanternModel.isEmpty())
        {
            matrixStack.pushPose();
            matrixStack.mulPose(Axis.ZP.rotationDegrees(180f));
            matrixStack.translate(0.6f, -0.6f, -0.375f);
            matrixStack.scale(0.75f, 0.65f, 0.75f);
            state.lanternModel.submit(matrixStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            matrixStack.popPose();
        }
        matrixStack.popPose();
    }
}
