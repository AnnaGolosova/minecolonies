package com.minecolonies.core.client.render;

import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.entity.other.NewBobberEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Renders the bobber of a fisherman citizen and its line to the rod.
 * 26.1: follows the vanilla FishingHookRenderer (render state with the line offset, submitted geometry).
 */
@OnlyIn(Dist.CLIENT)
public class RenderFishHook extends EntityRenderer<NewBobberEntity, FishingHookRenderState>
{
    private static final Identifier TEXTURE     = Identifier.withDefaultNamespace("textures/entity/fishing/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE);

    public RenderFishHook(final EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public FishingHookRenderState createRenderState()
    {
        return new FishingHookRenderState();
    }

    @Override
    public void extractRenderState(final NewBobberEntity entity, final FishingHookRenderState state, final float partialTicks)
    {
        super.extractRenderState(entity, state, partialTicks);
        if (!(entity.getOwner() instanceof final AbstractEntityCitizen citizen))
        {
            state.lineOriginOffset = Vec3.ZERO;
            return;
        }

        int invert = citizen.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (!citizen.getMainHandItem().is(Items.FISHING_ROD))
        {
            invert = -invert;
        }
        final float bodyRot = Mth.lerp(partialTicks, citizen.yBodyRotO, citizen.yBodyRot) * ((float) Math.PI / 180F);
        final double sin = Mth.sin(bodyRot);
        final double cos = Mth.cos(bodyRot);
        final double rightOffset = invert * 0.35D;
        final float yOffset = citizen.isCrouching() ? -0.1875F : 0.0F;
        final Vec3 handPos = citizen.getEyePosition(partialTicks).add(-cos * rightOffset - sin * 0.8D, yOffset - 0.45D, -sin * rightOffset + cos * 0.8D);
        final Vec3 hookPos = entity.getPosition(partialTicks).add(0.0, 0.25, 0.0);
        state.lineOriginOffset = handPos.subtract(hookPos);
    }

    @Override
    public void submit(final FishingHookRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(camera.orientation);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            vertex(buffer, pose, state.lightCoords, 0.0F, 0, 0, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 0, 1, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 1, 1, 0);
            vertex(buffer, pose, state.lightCoords, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();
        final float xa = (float) state.lineOriginOffset.x;
        final float ya = (float) state.lineOriginOffset.y;
        final float za = (float) state.lineOriginOffset.z;
        final float width = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            for (int i = 0; i < 16; i++)
            {
                final float a0 = i / 16.0F;
                final float a1 = (i + 1) / 16.0F;
                stringVertex(xa, ya, za, buffer, pose, a0, a1, width);
                stringVertex(xa, ya, za, buffer, pose, a1, a0, width);
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected boolean affectedByCulling(final NewBobberEntity entity)
    {
        return false;
    }

    private static void vertex(final VertexConsumer builder, final PoseStack.Pose pose, final int light, final float x, final int y, final int u, final int v)
    {
        builder.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
          .setColor(-1)
          .setUv(u, v)
          .setOverlay(OverlayTexture.NO_OVERLAY)
          .setLight(light)
          .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void stringVertex(final float xa, final float ya, final float za, final VertexConsumer buffer, final PoseStack.Pose pose, final float aa, final float nexta, final float width)
    {
        final float x = xa * aa;
        final float y = ya * (aa * aa + aa) * 0.5F + 0.25F;
        final float z = za * aa;
        float nx = xa * nexta - x;
        float ny = ya * (nexta * nexta + nexta) * 0.5F + 0.25F - y;
        float nz = za * nexta - z;
        final float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length;
        ny /= length;
        nz /= length;
        buffer.addVertex(pose, x, y, z).setColor(-16777216).setNormal(pose, nx, ny, nz).setLineWidth(width);
    }
}
