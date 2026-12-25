package com.minecolonies.core.generation.defaults;

import com.google.gson.JsonObject;
import com.minecolonies.api.items.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.minecolonies.api.util.constant.Constants.MOD_ID;

/**
 * Datagen for item models.
 * <p>
 * Meadowmark 26.1: NeoForge's ItemModelProvider is gone and the vanilla ModelProvider also writes item definitions and
 * insists on one for every item of the mod. This provider writes only the plain "item/generated" models it wrote before;
 * the item definitions (assets/minecolonies/items, including the goggles' disabled condition) are kept by hand.
 */
public class DefaultItemModelProvider implements DataProvider
{
    private final PackOutput.PathProvider modelPath;

    /**
     * Constructor
     */
    public DefaultItemModelProvider(final PackOutput packOutput)
    {
        this.modelPath = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models/item");
    }

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull final CachedOutput cache)
    {
        final List<CompletableFuture<?>> futures = new ArrayList<>();

        futures.add(basicItem(cache, Identifier.fromNamespaceAndPath(MOD_ID, "build_goggles_disabled"), Identifier.fromNamespaceAndPath(MOD_ID, "item/build_goggles_disabled")));
        final Identifier goggles = BuiltInRegistries.ITEM.getKey(ModItems.buildGoggles);
        futures.add(basicItem(cache, goggles, goggles.withPrefix("item/")));

        for (final Item foodItem : ModItems.getAllIngredients())
        {
            futures.add(foodItem(cache, foodItem));
        }

        for (final Item foodItem : ModItems.getAllFoods())
        {
            futures.add(foodItem(cache, foodItem));
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> foodItem(@NotNull final CachedOutput cache, @NotNull final Item item)
    {
        final Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return basicItem(cache, id, Identifier.fromNamespaceAndPath(MOD_ID, "item/food/" + id.getPath()));
    }

    private CompletableFuture<?> basicItem(@NotNull final CachedOutput cache, @NotNull final Identifier model, @NotNull final Identifier texture)
    {
        final JsonObject json = new JsonObject();
        json.addProperty("parent", "minecraft:item/generated");
        final JsonObject textures = new JsonObject();
        textures.addProperty("layer0", texture.toString());
        json.add("textures", textures);
        return DataProvider.saveStable(cache, json, modelPath.json(model));
    }

    @NotNull
    @Override
    public String getName()
    {
        return "Item Models: " + MOD_ID;
    }
}
