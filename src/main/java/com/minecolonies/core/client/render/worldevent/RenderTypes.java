package com.minecolonies.core.client.render.worldevent;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/**
 * Render types used by MineColonies.
 * 26.1: render types are built from RenderPipelines; the 1.21.1 custom "entity icon" type (position + texture,
 * translucent, always on top) maps to the vanilla see-through text type, which draws the same way.
 */
public final class RenderTypes
{
    private RenderTypes()
    {
    }

    /**
     * Icon above a citizen, visible through walls. Vertices need position, colour, uv and light.
     *
     * @param resLoc texture location
     * @return render type
     */
    public static RenderType worldEntityIcon(final Identifier resLoc)
    {
        return net.minecraft.client.renderer.rendertype.RenderTypes.textSeeThrough(resLoc);
    }
}
