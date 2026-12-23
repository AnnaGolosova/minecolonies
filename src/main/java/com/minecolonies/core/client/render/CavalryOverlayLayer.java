package com.minecolonies.core.client.render;

import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.entity.other.cavalry.CavalryHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.animal.equine.Horse;

/**
 * Combat readiness overlay (0-5 segments) on a cavalry horse.
 * 26.1: the vanilla HorseRenderer is final and draws from a HorseRenderState, so the number of segments is put into
 * the state by a NeoForge render state modifier ({@link #modifyState}, registered in ClientRegistryHandler).
 */
public class CavalryOverlayLayer extends RenderLayer<HorseRenderState, HorseModel>
{
    /**
     * Number of readiness segments, or absent for a horse that is not a cavalry horse.
     */
    public static final ContextKey<Integer> SEGMENTS = new ContextKey<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "cavalry_segments"));

    public CavalryOverlayLayer(final RenderLayerParent<HorseRenderState, HorseModel> parent)
    {
        super(parent);
    }

    /**
     * Render state modifier for the horse renderer: stores the readiness segments of a cavalry horse.
     */
    public static void modifyState(final Horse horse, final HorseRenderState state)
    {
        if (!(horse instanceof final CavalryHorseEntity cavhorse))
        {
            state.setRenderData(SEGMENTS, null);
            return;
        }
        final float threshold = horse.getMaxHealth() * CavalryHorseEntity.COMBAT_READINESS_THRESHOLD;
        final float cooldown = Math.max(0f, cavhorse.getAnimalDataView() == null ? 0 : cavhorse.getAnimalDataView().getCombatCooldown());
        final float readiness = Mth.clamp(1.0f - (cooldown / Math.max(0.001f, threshold)), 0f, 1f);
        state.setRenderData(SEGMENTS, Mth.clamp((int) Math.floor(readiness * 5f + 0.0001f), 0, 5));
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final HorseRenderState state, final float yRot, final float xRot)
    {
        final Integer segments = state.getRenderData(SEGMENTS);
        if (segments == null || state.isInvisible)
        {
            return;
        }
        final Identifier texture = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/horse/cavalry_overlay_layer" + segments + ".png");
        // 0.85 alpha
        final int color = ARGB.color((int) (0.85f * 255.0f), 255, 255, 255);
        collector.order(2).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(texture), lightCoords,
          LivingEntityRenderer.getOverlayCoords(state, 0.0F), color, null, state.outlineColor, null);
    }
}
