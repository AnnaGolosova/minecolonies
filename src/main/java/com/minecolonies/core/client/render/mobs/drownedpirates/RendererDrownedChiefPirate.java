package com.minecolonies.core.client.render.mobs.drownedpirates;

import com.minecolonies.api.client.render.modeltype.MonsterRenderState;
import com.minecolonies.api.entity.mobs.AbstractEntityMinecoloniesMonster;
import com.minecolonies.core.client.render.mobs.RenderMinecoloniesMonster;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Renderer used for Chief Barbarians.
 */
public class RendererDrownedChiefPirate extends RenderMinecoloniesMonster<AbstractEntityMinecoloniesMonster, HumanoidModel<MonsterRenderState>>
{
    /**
     * Texture of the entity.
     */
    private static final Identifier TEXTURE1 = Identifier.fromNamespaceAndPath("minecolonies", "textures/entity/raiders/drowned_pirate_nude.png");


    /**
     * Constructor method for renderer
     *
     * @param context the renderManager
     */
    public RendererDrownedChiefPirate(final EntityRendererProvider.Context context)
    {
        super(context, new HumanoidModel<>(context.bakeLayer(RenderMinecoloniesMonster.RAIDER_INNER)), 0.5F);
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(final MonsterRenderState entity)
    {
        return TEXTURE1;
    }
}
