package com.minecolonies.api.inventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows a MineColonies {@link IItemHandler} to hoppers and other mods as a NeoForge 26.1
 * {@code ResourceHandler<ItemResource>} (the item capability).
 *
 * <p>NeoForge 26.1 only ships the opposite adapter ({@code IItemHandler.of}). Changes are applied to the legacy
 * handler right away; before the first change in a transaction every slot is copied, and an aborted transaction
 * writes the copies back. That needs {@link IItemHandlerModifiable}: for other handlers {@link #of} returns null and
 * nothing is exposed.
 */
@SuppressWarnings("removal")
public final class LegacyItemHandlerResource implements ResourceHandler<ItemResource>
{
    private final IItemHandlerModifiable handler;
    private final Journal               journal = new Journal();

    private LegacyItemHandlerResource(final IItemHandlerModifiable handler)
    {
        this.handler = handler;
    }

    /**
     * @param handler a MineColonies inventory, may be null
     * @return the inventory as an item resource handler, or null if it cannot be exposed safely
     */
    @Nullable
    public static ResourceHandler<ItemResource> of(@Nullable final IItemHandler handler)
    {
        return handler instanceof final IItemHandlerModifiable modifiable ? new LegacyItemHandlerResource(modifiable) : null;
    }

    @Override
    public int size()
    {
        return handler.getSlots();
    }

    @Override
    public ItemResource getResource(final int index)
    {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(final int index)
    {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(final int index, final ItemResource resource)
    {
        final int limit = handler.getSlotLimit(index);
        return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(final int index, final ItemResource resource)
    {
        return !resource.isEmpty() && handler.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction)
    {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || index < 0 || index >= handler.getSlots())
        {
            return 0;
        }
        final ItemStack offer = resource.toStack(amount);
        final int accepted = amount - handler.insertItem(index, offer, true).getCount();
        if (accepted <= 0)
        {
            return 0;
        }
        journal.updateSnapshots(transaction);
        return accepted - handler.insertItem(index, resource.toStack(accepted), false).getCount();
    }

    @Override
    public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction)
    {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || index < 0 || index >= handler.getSlots() || !resource.matches(handler.getStackInSlot(index)))
        {
            return 0;
        }
        final int available = handler.extractItem(index, amount, true).getCount();
        if (available <= 0)
        {
            return 0;
        }
        journal.updateSnapshots(transaction);
        return handler.extractItem(index, available, false).getCount();
    }

    /**
     * Copies of all slots, taken before the first change of a transaction.
     */
    private final class Journal extends SnapshotJournal<List<ItemStack>>
    {
        @Override
        protected List<ItemStack> createSnapshot()
        {
            final List<ItemStack> copy = new ArrayList<>(handler.getSlots());
            for (int i = 0; i < handler.getSlots(); i++)
            {
                copy.add(handler.getStackInSlot(i).copy());
            }
            return copy;
        }

        @Override
        protected void revertToSnapshot(final List<ItemStack> snapshot)
        {
            for (int i = 0; i < snapshot.size() && i < handler.getSlots(); i++)
            {
                handler.setStackInSlot(i, snapshot.get(i));
            }
        }
    }
}
