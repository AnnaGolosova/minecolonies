package com.minecolonies.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Keeps MineColonies' CompoundTag based save code working on the ValueInput / ValueOutput API of Minecraft 1.21.6+,
 * with the same NBT layout as in 1.21.1 (worlds from 1.21.1 load unchanged).
 */
public final class ValueIOBridge
{
    private ValueIOBridge()
    {
    }

    /**
     * Runs the old save code on a fresh compound and copies every entry it wrote into the output.
     */
    public static void write(final ValueOutput output, final Consumer<CompoundTag> writer)
    {
        final CompoundTag compound = new CompoundTag();
        writer.accept(compound);
        for (final String key : compound.keySet())
        {
            output.store(key, ExtraCodecs.NBT, compound.get(key));
        }
    }

    /**
     * @return the compound behind the input; vanilla always loads through TagValueInput. Empty for any other input.
     */
    public static CompoundTag toCompound(final ValueInput input)
    {
        if (input instanceof final TagValueInput tagInput)
        {
            return tagInput.input;
        }
        Log.getLogger().warn("Cannot read MineColonies data from a {}", input.getClass().getName());
        return new CompoundTag();
    }

    /**
     * Registry access for save code that needs a provider while the output does not carry one.
     */
    public static HolderLookup.Provider provider(@Nullable final Level level)
    {
        if (level != null)
        {
            return level.registryAccess();
        }
        if (ServerLifecycleHooks.getCurrentServer() != null)
        {
            return ServerLifecycleHooks.getCurrentServer().registryAccess();
        }
        throw new IllegalStateException("No registry access available to save MineColonies data");
    }

    /**
     * The 1.21.1 BlockEntity#saveWithId(Provider): the block entity data with its type id, without the position.
     */
    public static CompoundTag saveWithId(final net.minecraft.world.level.block.entity.BlockEntity blockEntity, final HolderLookup.Provider provider)
    {
        final net.minecraft.world.level.storage.TagValueOutput output =
          net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, provider);
        blockEntity.saveWithId(output);
        return output.buildResult();
    }
}
