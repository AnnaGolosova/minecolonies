package com.minecolonies.api.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import java.util.List;
import java.util.Optional;

/**
 * Reads vanilla recipes the way MineColonies did on 1.21.1 (getIngredients, getResultItem, canCraftInDimensions),
 * all removed by the 1.21.2 recipe rework.
 */
public final class RecipeCompat
{
    private RecipeCompat()
    {
    }

    /**
     * @return the ingredients in grid order; empty slots of a shaped recipe are empty Optionals (Ingredient.EMPTY in 1.21.1).
     */
    public static List<Optional<Ingredient>> ingredients(final Recipe<?> recipe)
    {
        if (recipe instanceof final ShapedRecipe shaped)
        {
            return shaped.getIngredients();
        }
        return recipe.placementInfo().ingredients().stream().map(Optional::of).toList();
    }

    /**
     * @return the stacks an ingredient slot accepts, empty for an empty slot.
     */
    public static List<ItemStack> stacks(final Optional<Ingredient> ingredient)
    {
        return ingredient.map(RecipeCompat::stacks).orElse(List.of());
    }

    public static List<ItemStack> stacks(final Ingredient ingredient)
    {
        return ingredient.items().map(ItemStack::new).toList();
    }

    /**
     * @return the result of a crafting, shapeless, smelting-like or stonecutting recipe; empty for special recipes.
     */
    public static ItemStack result(final Recipe<?> recipe)
    {
        if (recipe instanceof final ShapedRecipe shaped)
        {
            return shaped.assemble(CraftingInput.EMPTY);
        }
        if (recipe instanceof final ShapelessRecipe shapeless)
        {
            return shapeless.result() == null ? ItemStack.EMPTY : shapeless.result().create();
        }
        if (recipe instanceof final SingleItemRecipe single)
        {
            return single.assemble(new SingleRecipeInput(ItemStack.EMPTY));
        }
        return ItemStack.EMPTY;
    }

    /**
     * @return true if the recipe fits a crafting grid of the given size (the 1.21.1 canCraftInDimensions).
     */
    public static boolean fits(final Recipe<?> recipe, final int width, final int height)
    {
        if (recipe instanceof final ShapedRecipe shaped)
        {
            return shaped.getWidth() <= width && shaped.getHeight() <= height;
        }
        return recipe.placementInfo().ingredients().size() <= width * height;
    }
}
