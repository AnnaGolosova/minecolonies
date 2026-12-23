package com.minecolonies.core.client.render;

import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.client.render.worldevent.ColonyBlueprintRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * True while the build goggles do not show the blueprints (the 1.21.1 item property "minecraft:disabled").
 * Used by assets/minecolonies/items/build_goggles.json.
 */
public record BuildGogglesDisabledProperty() implements ConditionalItemModelProperty
{
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "goggles_disabled");

    public static final MapCodec<BuildGogglesDisabledProperty> MAP_CODEC = MapCodec.unit(new BuildGogglesDisabledProperty());

    @Override
    public boolean get(final ItemStack itemStack, @Nullable final ClientLevel level, @Nullable final LivingEntity owner, final int seed, final ItemDisplayContext displayContext)
    {
        return !ColonyBlueprintRenderer.willRenderBlueprints();
    }

    @Override
    public MapCodec<BuildGogglesDisabledProperty> type()
    {
        return MAP_CODEC;
    }
}
