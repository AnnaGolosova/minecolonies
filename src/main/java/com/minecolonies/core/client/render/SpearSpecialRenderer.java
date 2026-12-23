package com.minecolonies.core.client.render;

import com.minecolonies.api.util.constant.Constants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * Draws the spear item in hand: the trident model with the spear texture.
 * 26.1: replaces SpearItemTileEntityRenderer (BlockEntityWithoutLevelRenderer is gone); used by
 * assets/minecolonies/items/spear.json as the special model "minecolonies:spear".
 */
public class SpearSpecialRenderer implements NoDataSpecialModelRenderer
{
    /**
     * Id of the special model type.
     */
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "spear");

    /**
     * Spear texture.
     */
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/spear.png");

    private final TridentModel model;

    public SpearSpecialRenderer(final TridentModel model)
    {
        this.model = model;
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final int overlayCoords, final boolean hasFoil, final int outlineColor)
    {
        collector.submitModelPart(this.model.root(), poseStack, this.model.renderType(TEXTURE), lightCoords, overlayCoords, null, false, hasFoil, -1, null, outlineColor);
    }

    @Override
    public void getExtents(final Consumer<Vector3fc> output)
    {
        this.model.root().getExtentsForGui(new PoseStack(), output);
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type()
        {
            return MAP_CODEC;
        }

        @Override
        public SpearSpecialRenderer bake(final SpecialModelRenderer.BakingContext context)
        {
            return new SpearSpecialRenderer(new TridentModel(context.entityModelSet().bakeLayer(ModelLayers.TRIDENT)));
        }
    }
}
