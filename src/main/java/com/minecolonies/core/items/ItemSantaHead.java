package com.minecolonies.core.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

/**
 * Class handling the Santa hat.
 */
public class ItemSantaHead extends Item
{
    /**
     * Constructor method for the Chief Sword Item
     *
     * @param name            the name.
     * @param materialIn      the material.
     * @param equipmentSlotIn the equipment slot.
     * @param properties      the item properties.
     */
    public ItemSantaHead(
      @NotNull final String name,
      final Item.Properties properties)
    {
        super(properties);
    }
}
