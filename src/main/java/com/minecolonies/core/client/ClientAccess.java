package com.minecolonies.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Hands the client level and player out as plain {@link Level} and {@link Player}, so that classes shared with the
 * dedicated server do not mention ClientLevel or LocalPlayer: the bytecode verifier would load those while checking
 * them and fail on a server.
 */
public final class ClientAccess
{
    private ClientAccess()
    {
    }

    public static Level level()
    {
        return Minecraft.getInstance().level;
    }

    public static Player player()
    {
        return Minecraft.getInstance().player;
    }
}
