package com.minecolonies.api.util;

import com.minecolonies.api.util.constant.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

/**
 * 26.1: a block needs its id in its Properties before it is constructed (BlockBehaviour derives the translation key
 * and the loot table from it). MineColonies blocks only know their name after construction (getRegistryName() of
 * the instance), so they are built with a placeholder id and fixed in registerBlock, before Registry.register.
 */
public final class BlockIds
{
    private static final Identifier            PLACEHOLDER    = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "unnamed_block");
    private static final ResourceKey<Block>    PLACEHOLDER_ID = ResourceKey.create(Registries.BLOCK, PLACEHOLDER);
    private static final String                PLACEHOLDER_DESCRIPTION = Util.makeDescriptionId("block", PLACEHOLDER);
    private static final Optional<ResourceKey<LootTable>> PLACEHOLDER_DROPS = Optional.of(ResourceKey.create(Registries.LOOT_TABLE, PLACEHOLDER.withPrefix("blocks/")));

    private BlockIds()
    {
    }

    /**
     * @param properties the block properties.
     * @return the same properties with the placeholder id.
     */
    public static BlockBehaviour.Properties placeholder(final BlockBehaviour.Properties properties)
    {
        return properties.setId(PLACEHOLDER_ID);
    }

    /**
     * Replace the placeholder translation key and loot table of a block with the ones of its real id. Values the
     * block set itself (overrideDescription, noLootTable, overrideLootTable) are kept.
     *
     * @param block the block.
     * @param id    its registry name.
     */
    public static void fix(final Block block, final Identifier id)
    {
        if (PLACEHOLDER_DESCRIPTION.equals(block.descriptionId))
        {
            block.descriptionId = Util.makeDescriptionId("block", id);
        }
        if (PLACEHOLDER_DROPS.equals(block.drops))
        {
            block.drops = Optional.of(ResourceKey.create(Registries.LOOT_TABLE, id.withPrefix("blocks/")));
        }
    }

    /**
     * Give the item of a block its id (and the block translation key, as BlockItem did before 1.21.2).
     *
     * @param properties the item properties.
     * @param id         the registry name of the block and its item.
     * @return the same properties.
     */
    public static net.minecraft.world.item.Item.Properties itemProps(final net.minecraft.world.item.Item.Properties properties, final Identifier id)
    {
        return properties.setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix();
    }
}
