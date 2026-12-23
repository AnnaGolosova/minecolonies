package com.minecolonies.api.client.render.modeltype;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.NotNull;

/**
 * Citizen model.
 * 26.1: models are posed from a {@link CitizenRenderState} instead of the entity; the type parameter is kept so the
 * model registry signatures stay as they were.
 */
public class CitizenModel<T> extends HumanoidModel<CitizenRenderState>
{
    /**
     * Working render meta.
     */
    private static final String RENDER_META_WORKING = "working";

    public static boolean isItApril1st = false;

    public CitizenModel(final ModelPart part)
    {
        super(part, net.minecraft.client.renderer.rendertype.RenderTypes::entityCutoutNoCull);
    }

    @Override
    public void setupAnim(@NotNull final CitizenRenderState citizen)
    {
        super.setupAnim(citizen);
        if (body.xRot == 0)
        {
            body.xRot = getActualRotation(citizen);
        }

        if (head.xRot == 0)
        {
            head.xRot = getActualRotation(citizen);
        }

        if (citizen.customHeadTexture)
        {
            head.visible = false;
            hat.visible = false;
        }
        else
        {
            head.visible = true;
            hat.visible = true;
        }

        if (isItApril1st)
        {
            switch (citizen.civilianId % 7)
            {
                case 0:
                    leftArm.visible = false;
                    break;
                case 1:
                    rightArm.visible = false;
                    break;
                case 2:
                    body.visible = false;
                    break;
                case 3:
                    head.visible = false;
                    break;
                case 4:
                    hat.visible = false;
                    break;
                case 5:
                    leftLeg.visible = false;
                    break;
                case 6:
                    rightLeg.visible = false;
                    break;
            }
        }
    }

    public static LayerDefinition createMesh()
    {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    /**
     * 26.1: HumanoidModel takes the hat as a child of the head ("head/hat"); 1.21.1 had it on the root. A citizen model
     * made for 1.21.1 that defines its own root "hat" would draw it unposed, so move it under the head (replacing the
     * vanilla hat) and leave an empty root part. Replacing "head" keeps the children of the old head, so the hat from
     * HumanoidModel.createMesh stays when a model defines none.
     *
     * @param mesh the mesh to fix before LayerDefinition.create.
     * @return the same mesh.
     */
    public static MeshDefinition fixHat(final MeshDefinition mesh)
    {
        final PartDefinition root = mesh.getRoot();
        final PartDefinition rootHat = root.getChildren().stream().filter(e -> e.getKey().equals("hat")).map(java.util.Map.Entry::getValue).findFirst().orElse(null);
        if (rootHat != null)
        {
            root.getChild("head").addOrReplaceChild("hat", rootHat);
            root.clearChild("hat");
        }
        else if (root.getChild("head").getChildren().stream().noneMatch(e -> e.getKey().equals("hat")))
        {
            root.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        }
        return mesh;
    }

    /**
     * Override to change body rotation.
     *
     * @return the rotation.
     */
    public float getActualRotation(@NotNull final CitizenRenderState entity)
    {
        return 0;
    }

    /**
     * Check if the citizen is supposed to be working.
     * @param citizen the citizen render state to check.
     * @return true if so.
     */
    public boolean isWorking(final CitizenRenderState citizen)
    {
        return citizen.renderMetadata.contains(RENDER_META_WORKING);
    }

    /**
     * Check if the hat should be displayed.
     * @param citizen the citizen render state to check.
     * @return true if so.
     */
    public boolean displayHat(final CitizenRenderState citizen)
    {
        return citizen.pose != Pose.SLEEPING && citizen.displayHat;
    }
}
