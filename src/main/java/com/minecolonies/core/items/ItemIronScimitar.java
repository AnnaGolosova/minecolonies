package com.minecolonies.core.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item;

/**
 * Class handling the Scimitar item.
 */
public class ItemIronScimitar extends Item
{
    /**
     * Constructor method for the Scimitar Item
     *
     * @param properties the properties.
     */
    public ItemIronScimitar(final Item.Properties properties)
    {
        // 26.1: sword stats come from Item.Properties#sword, set in ModItemsInitializer
        super(properties);
    }
}
