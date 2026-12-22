package com.minecolonies.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The 1.21.1 ItemStack NBT helpers (save, saveOptional, parse, parseOptional), removed in 1.21.5. Same format: the
 * stack codec, and an empty compound for an empty stack.
 */
public final class ItemStackNbt
{
    private ItemStackNbt()
    {
    }

    public static Tag save(final ItemStack stack, final HolderLookup.Provider provider)
    {
        return ItemStack.CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static Tag saveOptional(final ItemStack stack, final HolderLookup.Provider provider)
    {
        return stack.isEmpty() ? new CompoundTag() : save(stack, provider);
    }

    public static Optional<ItemStack> parse(final HolderLookup.Provider provider, final Tag tag)
    {
        return ItemStack.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
          .resultOrPartial(error -> Log.getLogger().error("Tried to load invalid item: '{}'", error));
    }

    public static ItemStack parseOptional(final HolderLookup.Provider provider, final CompoundTag tag)
    {
        return tag.isEmpty() ? ItemStack.EMPTY : parse(provider, tag).orElse(ItemStack.EMPTY);
    }

    /**
     * The 1.21.1 ItemStack#getCraftingRemainingItem: what stays in the grid after crafting with this stack.
     */
    public static ItemStack craftingRemainder(final ItemStack stack)
    {
        final net.minecraft.world.item.ItemStackTemplate template = stack.getItem().getCraftingRemainder(stack);
        return template == null ? ItemStack.EMPTY : template.create();
    }
}
