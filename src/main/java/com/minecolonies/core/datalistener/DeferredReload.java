package com.minecolonies.core.datalistener;

import com.minecolonies.api.util.Log;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.1: the default item components (durability, food, ...) are bound after all data reload listeners have run
 * (ReloadableServerResources#updateComponentsAndStaticRegistryTags). The MineColonies listeners build ItemStacks
 * while they apply their data, which fails before that point, so they queue their apply step here and it runs when
 * DefaultDataComponentsBoundEvent is fired for the server data.
 */
public final class DeferredReload
{
    private static final List<Runnable> PENDING = new ArrayList<>();

    private DeferredReload()
    {
    }

    /**
     * Queue the apply step of a reload listener.
     *
     * @param apply the apply step.
     */
    public static synchronized void defer(final Runnable apply)
    {
        PENDING.add(apply);
    }

    /**
     * Run the queued apply steps once the server data has its components.
     *
     * @param event the event.
     */
    @SubscribeEvent
    public static void onComponentsBound(final DefaultDataComponentsBoundEvent event)
    {
        if (event.getUpdateCause() != DefaultDataComponentsBoundEvent.UpdateCause.SERVER_DATA_LOAD)
        {
            return;
        }
        final List<Runnable> toRun;
        synchronized (DeferredReload.class)
        {
            toRun = new ArrayList<>(PENDING);
            PENDING.clear();
        }
        for (final Runnable apply : toRun)
        {
            try
            {
                apply.run();
            }
            catch (final Exception e)
            {
                Log.getLogger().error("Failed to apply MineColonies data", e);
            }
        }
    }
}
