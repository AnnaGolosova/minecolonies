package com.minecolonies.core.client.render.mobs;

import com.minecolonies.api.client.render.modeltype.MonsterRenderState;
import com.minecolonies.api.entity.mobs.AbstractEntityMinecoloniesMonster;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.client.render.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Abstract for rendering our raiders.
 * 26.1: renderers draw from a {@link MonsterRenderState}; the item in hand layer comes from HumanoidMobRenderer.
 */
public abstract class RenderMinecoloniesMonster<T extends AbstractEntityMinecoloniesMonster, M extends HumanoidModel<MonsterRenderState>>
  extends HumanoidMobRenderer<T, MonsterRenderState, M>
{
    /**
     * Full humanoid body with the 1.21.1 outer armor inflation (ModelLayers.PLAYER_OUTER_ARMOR), used as the body of
     * the barbarians and pirates. 26.1 split the armor layers per slot, so MineColonies registers its own.
     */
    public static final ModelLayerLocation RAIDER_OUTER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "raider"), "outer");

    /**
     * Full humanoid body with the 1.21.1 inner armor inflation (ModelLayers.PLAYER_INNER_ARMOR).
     */
    public static final ModelLayerLocation RAIDER_INNER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "raider"), "inner");

    public static LayerDefinition createOuterLayer()
    {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F), 64, 32);
    }

    public static LayerDefinition createInnerLayer()
    {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(0.5F), 0.0F), 64, 32);
    }

    public RenderMinecoloniesMonster(final EntityRendererProvider.Context context, final M modelBipedIn, final float shadowSize)
    {
        this(context, modelBipedIn, shadowSize, true);
    }

    public RenderMinecoloniesMonster(final EntityRendererProvider.Context context, final M modelBipedIn, final float shadowSize, final boolean armor)
    {
        super(context, modelBipedIn, shadowSize);
        if (armor)
        {
            // No need to add armor to entities that don't wear any, saves us rendering performance.
            this.addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new), context.getEquipmentRenderer()));
        }
    }

    @Override
    public MonsterRenderState createRenderState()
    {
        return new MonsterRenderState();
    }

    @Override
    public void extractRenderState(final T raider, final MonsterRenderState state, final float partialTicks)
    {
        super.extractRenderState(raider, state, partialTicks);
        state.textureId = raider.getTextureId();
        state.heightScale = (float) raider.getHeight();
    }

    @Override
    protected HumanoidModel.ArmPose getArmPose(final T raider, final HumanoidArm arm)
    {
        return RenderUtils.getArmPose(raider, arm == raider.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    @Override
    protected void scale(final MonsterRenderState state, final PoseStack poseStack)
    {
        super.scale(state, poseStack);
        poseStack.scale(1, state.heightScale, 1);
    }
}
