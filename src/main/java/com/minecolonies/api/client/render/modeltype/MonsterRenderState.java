package com.minecolonies.api.client.render.modeltype;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * 26.1: what the raider renderer copies from AbstractEntityMinecoloniesMonster each frame.
 */
public class MonsterRenderState extends HumanoidRenderState
{
    /** AbstractEntityMinecoloniesMonster#getTextureId. */
    public int textureId;

    /** AbstractEntityMinecoloniesMonster#getHeight, the height scale of the raider. */
    public float heightScale = 1.0F;
}
