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

    /**
     * Reads a research cost in the 1.21.1 flat format: {"count": n, "item": "ns:id"} or {"count": n, "tag": "ns:tag"}.
     * NeoForge removed SizedIngredient.FLAT_CODEC, and the research data files still use this format.
     */
    public static net.neoforged.neoforge.common.crafting.SizedIngredient sizedFromLegacyJson(final com.google.gson.JsonElement element)
    {
        final com.google.gson.JsonObject obj = element.getAsJsonObject();
        final int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
        if (obj.has("tag"))
        {
            return sized(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.parse(obj.get("tag").getAsString())), count);
        }
        final net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(obj.get("item").getAsString());
        final net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id)
            .orElseThrow(() -> new com.google.gson.JsonParseException("Unknown item " + id));
        return net.neoforged.neoforge.common.crafting.SizedIngredient.of(item, count);
    }

    /**
     * Writes a research cost in the 1.21.1 flat format, see {@link #sizedFromLegacyJson}.
     */
    public static com.google.gson.JsonObject sizedToLegacyJson(final net.neoforged.neoforge.common.crafting.SizedIngredient sized)
    {
        final com.google.gson.JsonObject obj = new com.google.gson.JsonObject();
        obj.addProperty("count", sized.count());
        sized.ingredient().getValues().unwrap().ifLeft(tag -> obj.addProperty("tag", tag.location().toString()))
            .ifRight(list -> obj.addProperty("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(list.getFirst().value()).toString()));
        return obj;
    }

    /**
     * @return a sized ingredient for an item tag (SizedIngredient.of(TagKey, int) was removed).
     */
    public static net.neoforged.neoforge.common.crafting.SizedIngredient sized(final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag, final int count)
    {
        return new net.neoforged.neoforge.common.crafting.SizedIngredient(Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.getOrThrow(tag)), count);
    }
}
