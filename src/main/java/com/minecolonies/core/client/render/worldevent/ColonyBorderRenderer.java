package com.minecolonies.core.client.render.worldevent;

/**
 * Renders the colony borders in the world.
 * TODO(meadowmark 26.1): the 1.21.1 renderer baked the border lines into a VertexBuffer, which 26.1 removed. Like the
 * Structurize world rendering (WorldRenderMacros) it is switched off until it is rewritten for the 26.1 render
 * pipelines; the 1.21.1 code is in the history of the fork (ldtteam version/1.21, ColonyBorderRenderer.java).
 */
public class ColonyBorderRenderer
{
    private ColonyBorderRenderer()
    {
    }

    /**
     * Draws the borders of the nearby colonies. Disabled, see the class comment.
     *
     * @param ctx the world event context.
     */
    static void render(final WorldEventContext ctx)
    {
    }

    /**
     * Frees the cached border buffers.
     */
    public static void cleanup()
    {
    }
}
