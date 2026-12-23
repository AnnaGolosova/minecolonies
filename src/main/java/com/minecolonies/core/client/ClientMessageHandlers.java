package com.minecolonies.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/**
 * 26.1: client-only bodies of network messages. FML 11 no longer strips @OnlyIn(Dist.CLIENT) members, and the
 * dedicated server fails to verify a message class whose body converts client types, so that code lives here and
 * is only loaded when the message runs on the client.
 */
public final class ClientMessageHandlers
{
    private ClientMessageHandlers()
    {
    }

    /**
     * Play a sound at a position for the local player (PlayAudioMessage).
     */
    public static void playAudio(final net.minecraft.resources.Identifier soundEvent, final SoundSource category, final double x, final double y, final double z)
    {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(
          soundEvent, category, 1.0F, 1.0F, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, x, y, z, true));
    }
}
