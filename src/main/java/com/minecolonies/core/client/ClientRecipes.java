package com.minecolonies.core.client;

import net.minecraft.world.item.crafting.RecipeMap;

/**
 * 26.1: the client no longer has a RecipeManager; the server sends only the recipe types that are asked for
 * (DataPackSyncEventHandler asks for smelting, crafting and the Domum Ornamentum architects cutter), and they arrive
 * in RecipesReceivedEvent. Client windows read them from here.
 */
public final class ClientRecipes
{
    private static RecipeMap recipes = RecipeMap.EMPTY;

    private ClientRecipes()
    {
    }

    public static RecipeMap get()
    {
        return recipes;
    }

    public static void set(final RecipeMap map)
    {
        recipes = map;
    }
}
