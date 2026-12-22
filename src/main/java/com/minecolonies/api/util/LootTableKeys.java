package com.minecolonies.api.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Loot table keys removed from vanilla.
 */
public final class LootTableKeys
{
    /**
     * The 1.21.1 com.minecolonies.api.util.LootTableKeys.EMPTY ("minecraft:empty"). A key without a table yields no loot. Since 1.21.2
     * Block#getLootTable returns an empty Optional instead.
     */
    public static final ResourceKey<LootTable> EMPTY = ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("empty"));

    private LootTableKeys()
    {
    }
}
