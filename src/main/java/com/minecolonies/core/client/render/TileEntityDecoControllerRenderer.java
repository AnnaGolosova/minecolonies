package com.minecolonies.core.client.render;

import com.minecolonies.core.blocks.BlockDecorationController;
import com.minecolonies.core.tileentities.TileEntityDecorationController;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

/**
 * Draws the decoration controller block pressed against the block it faces.
 * 26.1: the block is submitted as a moving block (like the vanilla piston head) with the light of the faced block.
 */
@OnlyIn(Dist.CLIENT)
public class TileEntityDecoControllerRenderer implements BlockEntityRenderer<BlockEntity, TileEntityDecoControllerRenderer.DecoRenderState>
{
    public static class DecoRenderState extends BlockEntityRenderState
    {
        @Nullable
        public MovingBlockRenderState block;
        public Vec3 offset = Vec3.ZERO;
    }

    public TileEntityDecoControllerRenderer(final BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public DecoRenderState createRenderState()
    {
        return new DecoRenderState();
    }

    @Override
    public void extractRenderState(
      final BlockEntity blockEntity,
      final DecoRenderState state,
      final float partialTicks,
      final Vec3 cameraPosition,
      @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.block = null;
        if (!(blockEntity instanceof final TileEntityDecorationController controller) || !(blockEntity.getLevel() instanceof final ClientLevel level))
        {
            return;
        }
        final BlockState decoController = controller.getBlockState();
        if (decoController.isAir())
        {
            return;
        }
        final Direction direction = decoController.getValue(BlockDecorationController.FACING);
        final BlockPos offsetPos = blockEntity.getBlockPos().relative(direction);
        final VoxelShape shape = level.getBlockState(offsetPos).getShape(level, offsetPos);
        if (shape.isEmpty() || Block.isShapeFullBlock(shape))
        {
            state.offset = Vec3.ZERO;
        }
        else
        {
            state.offset = switch (direction)
            {
                case UP -> new Vec3(0, shape.min(Direction.Axis.Y), 0);
                case DOWN -> new Vec3(0, shape.max(Direction.Axis.Y) - 1, 0);
                case NORTH -> new Vec3(0, 0, shape.max(Direction.Axis.Z) - 1);
                case SOUTH -> new Vec3(0, 0, shape.min(Direction.Axis.Z));
                case EAST -> new Vec3(shape.min(Direction.Axis.X), 0, 0);
                case WEST -> new Vec3(shape.max(Direction.Axis.X) - 1, 0, 0);
            };
        }

        final MovingBlockRenderState block = new MovingBlockRenderState();
        block.randomSeedPos = offsetPos;
        block.blockPos = offsetPos;
        block.blockState = decoController;
        block.biome = level.getBiome(offsetPos);
        block.cardinalLighting = level.cardinalLighting();
        block.lightEngine = level.getLightEngine();
        state.block = block;
    }

    @Override
    public void submit(final DecoRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        if (state.block == null)
        {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(state.offset.x, state.offset.y, state.offset.z);
        collector.submitMovingBlock(poseStack, state.block);
        poseStack.popPose();
    }
}
