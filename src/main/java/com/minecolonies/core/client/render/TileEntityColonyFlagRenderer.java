package com.minecolonies.core.client.render;

import com.minecolonies.core.blocks.decorative.BlockColonyFlagBanner;
import com.minecolonies.core.blocks.decorative.BlockColonyFlagWallBanner;
import com.minecolonies.core.tileentities.TileEntityColonyFlag;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.object.banner.BannerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Renders the colony flag: a white banner with the colony patterns.
 * 26.1: follows the vanilla BannerRenderer (render state, banner and flag models, submitted pattern layers).
 * A creative player holding a banner also sees a substitution block marker over the flag (as in 1.21.1).
 */
public class TileEntityColonyFlagRenderer implements BlockEntityRenderer<TileEntityColonyFlag, TileEntityColonyFlagRenderer.State>
{
    private final SpriteGetter    sprites;
    private final BannerModel     standingModel;
    private final BannerModel     wallModel;
    private final BannerFlagModel standingFlagModel;
    private final BannerFlagModel wallFlagModel;
    private final net.minecraft.client.renderer.item.ItemModelResolver itemModelResolver;

    /** Banner render state plus the creative marker. */
    public static class State extends BannerRenderState
    {
        public final net.minecraft.client.renderer.item.ItemStackRenderState marker = new net.minecraft.client.renderer.item.ItemStackRenderState();
        public float markerYaw;
    }

    public TileEntityColonyFlagRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.sprites = context.sprites();
        this.standingModel = new BannerModel(context.bakeLayer(ModelLayers.STANDING_BANNER));
        this.wallModel = new BannerModel(context.bakeLayer(ModelLayers.WALL_BANNER));
        this.standingFlagModel = new BannerFlagModel(context.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
        this.wallFlagModel = new BannerFlagModel(context.bakeLayer(ModelLayers.WALL_BANNER_FLAG));
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(
      final TileEntityColonyFlag flag,
      final State state,
      final float partialTicks,
      final Vec3 cameraPosition,
      @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(flag, state, partialTicks, cameraPosition, breakProgress);
        state.baseColor = DyeColor.WHITE;
        state.patterns = flag.getPatterns();
        final BlockState blockState = flag.getBlockState();
        if (blockState.getBlock() instanceof BlockColonyFlagWallBanner)
        {
            state.transformation = BannerRenderer.TRANSFORMATIONS.wallTransformation(blockState.getValue(BlockColonyFlagWallBanner.HORIZONTAL_FACING));
            state.attachmentType = BannerBlock.AttachmentType.WALL;
        }
        else
        {
            state.transformation = BannerRenderer.TRANSFORMATIONS.freeTransformations(blockState.getBlock() instanceof BlockColonyFlagBanner ? blockState.getValue(BlockColonyFlagBanner.ROTATION) : 0);
            state.attachmentType = BannerBlock.AttachmentType.GROUND;
        }
        final long gameTime = flag.getLevel() != null ? flag.getLevel().getGameTime() : 0L;
        final BlockPos pos = flag.getBlockPos();
        state.phase = ((float) Math.floorMod(pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13 + gameTime, 100L) + partialTicks) / 100.0F;

        state.marker.clear();
        final net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null && mc.gameMode != null && mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BannerItem
            && mc.gameMode.getPlayerMode() == net.minecraft.world.level.GameType.CREATIVE)
        {
            itemModelResolver.updateForTopItem(state.marker, new net.minecraft.world.item.ItemStack(com.ldtteam.structurize.blocks.ModBlocks.blockSubstitution.get()),
                net.minecraft.world.item.ItemDisplayContext.FIXED, flag.getLevel(), null, 0);
            state.markerYaw = blockState.getBlock() instanceof BlockColonyFlagWallBanner
                ? -blockState.getValue(BlockColonyFlagWallBanner.HORIZONTAL_FACING).toYRot() : Float.NaN;
        }
    }

    @Override
    public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        if (!state.marker.isEmpty())
        {
            poseStack.pushPose();
            if (Float.isNaN(state.markerYaw))
            {
                poseStack.translate(0.5, 1.0, 0.5);              // over a standing flag
            }
            else
            {
                poseStack.translate(0.5, 0.02, 0.5);             // in front of the wall the flag hangs on
                poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(state.markerYaw));
                poseStack.translate(0.0, 0.0, -0.4375);
            }
            poseStack.scale(0.75f, 0.75f, 0.75f);
            state.marker.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        final boolean wall = state.attachmentType == BannerBlock.AttachmentType.WALL;
        final BannerModel model = wall ? this.wallModel : this.standingModel;
        final BannerFlagModel flagModel = wall ? this.wallFlagModel : this.standingFlagModel;
        poseStack.pushPose();
        poseStack.mulPose(state.transformation);
        collector.submitModel(model, Unit.INSTANCE, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, Sheets.BANNER_BASE, this.sprites, 0, state.breakProgress);
        collector.submitModel(flagModel, state.phase, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, Sheets.BANNER_BASE, this.sprites, 0, state.breakProgress);
        BannerRenderer.submitPatterns(this.sprites, poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, flagModel, state.phase, true, state.baseColor, state.patterns, state.breakProgress);
        poseStack.popPose();
    }
}
