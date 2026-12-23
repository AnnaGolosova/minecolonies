package com.minecolonies.core.client.render;

import com.minecolonies.api.client.render.modeltype.CitizenModel;
import com.minecolonies.api.client.render.modeltype.CitizenRenderState;
import com.minecolonies.api.client.render.modeltype.IModelType;
import com.minecolonies.api.client.render.modeltype.ModModelTypes;
import com.minecolonies.api.client.render.modeltype.registry.IModelTypeRegistry;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.api.util.ArmorUtil;
import com.minecolonies.apiimp.initializer.ModModelTypeInitializer;
import com.minecolonies.core.client.render.worldevent.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;
import org.jetbrains.annotations.NotNull;

/**
 * Renderer for the citizens.
 * 26.1: the renderer copies what it needs from the citizen into a {@link CitizenRenderState} and then draws from it.
 * The model is chosen per citizen (job model type, female or male, custom texture) when it is submitted. The 1.21.1
 * CitizenArmorLayer is replaced by filling the equipment of the render state with the display armor of the citizen,
 * and the custom player head by a worn player skull drawn by the vanilla CustomHeadLayer.
 */
public class RenderBipedCitizen extends MobRenderer<AbstractEntityCitizen, CitizenRenderState, CitizenModel<AbstractEntityCitizen>>
{
    private static final double  SHADOW_SIZE   = 0.5F;
    public static        boolean isItGhostTime = false;

    /**
     * Alpha of a citizen in ghost mode.
     */
    private static final int GHOST_TINT = ARGB.color(77, 255, 255, 255);

    /**
     * Renders model, see {@link MobRenderer}.
     *
     * @param context the context for this Renderer.
     */
    public RenderBipedCitizen(final EntityRendererProvider.Context context)
    {
        super(context, new CitizenModel<>(context.bakeLayer(ModelLayers.PLAYER)), (float) SHADOW_SIZE);
        this.addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new), context.getEquipmentRenderer()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new ItemInHandLayer<>(this));
        ModModelTypeInitializer.init(context);
    }

    @Override
    public CitizenRenderState createRenderState()
    {
        return new CitizenRenderState();
    }

    @Override
    public void extractRenderState(final AbstractEntityCitizen citizen, final CitizenRenderState state, final float partialTicks)
    {
        super.extractRenderState(citizen, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(citizen, state, partialTicks, this.itemModelResolver);
        state.rightArmPose = RenderUtils.getArmPose(citizen, citizen.getMainArm() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        state.leftArmPose = RenderUtils.getArmPose(citizen, citizen.getMainArm() == HumanoidArm.LEFT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);

        final ICitizenDataView view = citizen.getCitizenDataView();
        state.renderMetadata = citizen.getRenderMetadata();
        state.civilianId = citizen.getCivilianID();
        state.modelType = citizen.getModelType();
        state.female = citizen.isFemale();
        state.customTexture = view != null && view.getCustomTexture() != null;
        state.texture = state.customTexture ? view.getCustomTexture() : citizen.getTexture();
        state.customHeadTexture = view != null && view.getCustomTextureUUID() != null;
        state.heightModifier = view == null ? 1.0F : (float) view.getHeightModifier();
        state.statusIcon = view != null && view.hasVisibleStatus() ? view.getStatusIcon() : null;

        if (view != null)
        {
            state.headEquipment = displayArmor(citizen, view, EquipmentSlot.HEAD);
            state.chestEquipment = displayArmor(citizen, view, EquipmentSlot.CHEST);
            state.legsEquipment = displayArmor(citizen, view, EquipmentSlot.LEGS);
            state.feetEquipment = displayArmor(citizen, view, EquipmentSlot.FEET);
        }
        state.displayHat = state.headEquipment.isEmpty() && !state.customHeadTexture;

        if (state.customHeadTexture && state.headEquipment.isEmpty())
        {
            // The custom face of the citizen is a player head with the skin of that player.
            state.wornHeadType = SkullBlock.Types.PLAYER;
            state.wornHeadProfile = ResolvableProfile.createUnresolved(view.getCustomTextureUUID());
        }
    }

    /**
     * The armor shown on the citizen: the display armor chosen in the citizen window, else the worn armor.
     */
    private static ItemStack displayArmor(final AbstractEntityCitizen citizen, final ICitizenDataView view, final EquipmentSlot slot)
    {
        final ItemStack display = view.getDisplayArmor(slot);
        final ItemStack stack = display.isEmpty() ? citizen.getItemBySlot(slot) : display;
        return ArmorUtil.isArmor(stack.getItem()) ? stack : ItemStack.EMPTY;
    }

    @Override
    public void submit(final CitizenRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        setupMainModelFrom(state);
        super.submit(state, poseStack, collector, camera);
        submitStatusIcon(state, poseStack, collector, camera);
    }

    private void setupMainModelFrom(@NotNull final CitizenRenderState state)
    {
        final IModelType modelType = IModelTypeRegistry.getInstance().getModelType(state.modelType);
        CitizenModel<AbstractEntityCitizen> chosen = modelType == null ? null : (state.female ? modelType.getFemaleModel() : modelType.getMaleModel());

        if (state.customTexture)
        {
            chosen = IModelTypeRegistry.getInstance().getModelType(ModModelTypes.CUSTOM_ID).getMaleModel();
        }

        if (chosen != null)
        {
            model = chosen;
        }
    }

    @Override
    protected void scale(final CitizenRenderState state, final PoseStack poseStack)
    {
        super.scale(state, poseStack);
        poseStack.scale(1, state.heightModifier, 1);
    }

    @Override
    protected int getModelTint(final CitizenRenderState state)
    {
        return isItGhostTime ? GHOST_TINT : super.getModelTint(state);
    }

    @Override
    protected net.minecraft.client.renderer.rendertype.RenderType getRenderType(
      final CitizenRenderState state,
      final boolean isBodyVisible,
      final boolean forceTransparent,
      final boolean appearGlowing)
    {
        // Ghost mode needs a translucent render type for the tint alpha to show.
        return super.getRenderType(state, isBodyVisible, forceTransparent || (isItGhostTime && isBodyVisible), appearGlowing);
    }

    /**
     * The status icon of the citizen (for example "needs food") above the name tag.
     */
    private void submitStatusIcon(final CitizenRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        if (state.statusIcon == null || state.nameTagAttachment == null || state.distanceToCameraSq > 4096.0D)
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(state.nameTagAttachment.x, state.nameTagAttachment.y + 0.9, state.nameTagAttachment.z);
        poseStack.mulPose(camera.orientation);
        poseStack.scale(0.025F, -0.025F, 0.025F);
        final int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.worldEntityIcon(state.statusIcon), (pose, buffer) -> {
            buffer.addVertex(pose, -5, 0, 0).setColor(-1).setUv(0, 0).setLight(light);
            buffer.addVertex(pose, -5, 10, 0).setColor(-1).setUv(0, 1).setLight(light);
            buffer.addVertex(pose, 5, 10, 0).setColor(-1).setUv(1, 1).setLight(light);
            buffer.addVertex(pose, 5, 0, 0).setColor(-1).setUv(1, 0).setLight(light);
        });
        poseStack.popPose();
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(final CitizenRenderState state)
    {
        return state.texture;
    }
}
