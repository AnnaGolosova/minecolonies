package com.minecolonies.api.util;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Small replacements for 1.21.1 helpers removed in 26.1.
 */
public final class LegacyCompat
{
    /**
     * The item tag "minecraft:dyeable" (com.minecolonies.api.util.LegacyCompat.DYEABLE in 1.21.1); the tag itself is still in vanilla data.
     */
    public static final TagKey<Item> DYEABLE = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("dyeable"));

    private LegacyCompat()
    {
    }

    /**
     * The 1.21.1 FurnaceBlockEntity#isFuel: uses the server's fuel values.
     */
    public static boolean isFuel(final ItemStack stack)
    {
        final var server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.fuelValues().isFuel(stack);
    }

    /**
     * The 1.21.1 Component.Serializer#toJson.
     */
    public static String componentToJson(final Component component, final HolderLookup.Provider provider)
    {
        return ComponentSerialization.CODEC.encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), component).getOrThrow().toString();
    }

    /**
     * The 1.21.1 Component.Serializer#fromJson; null for an empty or invalid string.
     */
    @Nullable
    public static Component componentFromJson(final String json, final HolderLookup.Provider provider)
    {
        if (json == null || json.isEmpty())
        {
            return null;
        }
        return ComponentSerialization.CODEC.parse(provider.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json)).result().orElse(null);
    }
}
