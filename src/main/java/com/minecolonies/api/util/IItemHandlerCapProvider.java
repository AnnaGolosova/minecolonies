package com.minecolonies.api.util;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Our class for to join {@link IItemHandler} providers, so we can have type independent code.
 */
@FunctionalInterface
public interface IItemHandlerCapProvider
{
    /**
     * For EntityCap register only
     */
    @Nullable
    default IItemHandler getItemHandlerCap(final Void nothing)
    {
        return getItemHandlerCap();
    }

    /**
     * @return direction-unaware itemHandler
     */
    @Nullable
    default IItemHandler getItemHandlerCap()
    {
        return getItemHandlerCap((Direction) null);
    }

    /**
     * @return direction-aware itemHandler
     */
    @Nullable
    IItemHandler getItemHandlerCap(final Direction direction);

    public static IItemHandlerCapProvider wrap(final BlockEntity blockEntity)
    {
        // 26.1: MineColonies' own block entities hand out their IItemHandler directly; others go through the transfer API
        if (blockEntity instanceof final IItemHandlerCapProvider own)
        {
            return own;
        }
        return direction -> legacy(Capabilities.Item.BLOCK.getCapability(blockEntity.getLevel(), blockEntity.getBlockPos(), blockEntity.getBlockState(), blockEntity, direction));
    }

    /**
     * @param sided if true then will use Direction aware capability, roughly should be true for machine-entities and false for mobs
     */
    public static IItemHandlerCapProvider wrap(final Entity entity, final boolean sided)
    {
        if (entity instanceof final IItemHandlerCapProvider own)
        {
            return own;
        }
        return sided ? direction -> legacy(Capabilities.Item.ENTITY_AUTOMATION.getCapability(entity, direction)) :
            direction -> legacy(Capabilities.Item.ENTITY.getCapability(entity, null));
    }

    public static IItemHandlerCapProvider wrap(final ItemStack itemStack)
    {
        // 26.1: ItemAccess.forStack refuses an empty stack; an empty stack has no item handler anyway
        return direction -> itemStack.isEmpty() ? null : legacy(Capabilities.Item.ITEM.getCapability(itemStack, ItemAccess.forStack(itemStack)));
    }

    /**
     * Wraps a 26.1 resource handler as the IItemHandler MineColonies works with.
     */
    @Nullable
    static IItemHandler legacy(@Nullable final ResourceHandler<ItemResource> handler)
    {
        return handler == null ? null : IItemHandler.of(handler);
    }
}