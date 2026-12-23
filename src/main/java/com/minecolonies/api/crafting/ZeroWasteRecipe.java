package com.minecolonies.api.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * A shapeless recipe that discards any remaining items.  Mainly intended for mixing things into bottles or bowls
 * without leaving extra empties behind, but can be used for other things too.
 * 26.1 port: same JSON layout ("result", "ingredients"); the datagen Builder is left out until the data generators
 * are ported.
 */
public class ZeroWasteRecipe extends ShapelessRecipe
{
    public static final MapCodec<ZeroWasteRecipe> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(ZeroWasteRecipe::output),
        Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(ZeroWasteRecipe::inputs)
      ).apply(builder, ZeroWasteRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ZeroWasteRecipe> STREAM_CODEC = StreamCodec.composite(
      ItemStackTemplate.STREAM_CODEC, ZeroWasteRecipe::output,
      Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), ZeroWasteRecipe::inputs,
      ZeroWasteRecipe::new);

    public static final RecipeSerializer<ZeroWasteRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final ItemStackTemplate output;
    private final List<Ingredient>  inputs;

    public ZeroWasteRecipe(@NotNull final ItemStackTemplate output, @NotNull final List<Ingredient> inputs)
    {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""), output, inputs);
        this.output = output;
        this.inputs = List.copyOf(inputs);
    }

    public ItemStackTemplate output()
    {
        return output;
    }

    public List<Ingredient> inputs()
    {
        return inputs;
    }

    @NotNull
    @Override
    public NonNullList<ItemStack> getRemainingItems(@NotNull final CraftingInput input)
    {
        final NonNullList<ItemStack> remainingItems = super.getRemainingItems(input);
        Collections.fill(remainingItems, ItemStack.EMPTY);
        return remainingItems;
    }

    @NotNull
    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer()
    {
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>) SERIALIZER;
    }
}
