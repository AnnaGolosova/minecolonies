package com.minecolonies.api.client.render.modeltype;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * 26.1: what the citizen renderer copies from the citizen entity each frame; models and layers read this instead of
 * the entity.
 */
public class CitizenRenderState extends HumanoidRenderState
{
    /** AbstractEntityCitizen#getRenderMetadata, for example "working". */
    public String renderMetadata = "";

    /** Civilian id, used by the April 1st joke. */
    public int civilianId;

    /** The citizen has a custom (player skin) head texture. */
    public boolean customHeadTexture;

    /** The job hat should be shown (see CitizenModel#displayHat before 26.1). */
    public boolean displayHat = true;

    /** The model type of the citizen. */
    public Identifier modelType = ModModelTypes.SETTLER_ID;

    /** Female model. */
    public boolean female;

    /** The texture to draw the citizen with. */
    public Identifier texture;

    /** The citizen uses a custom texture: the custom model type is used. */
    public boolean customTexture;

    /** Height scale of the citizen. */
    public float heightModifier = 1.0F;

    /** Status icon above the name, or null. */
    @Nullable
    public Identifier statusIcon;
}
