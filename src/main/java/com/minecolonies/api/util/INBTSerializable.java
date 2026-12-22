package com.minecolonies.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.UnknownNullability;

/**
 * The NeoForge 1.21.1 INBTSerializable, kept for MineColonies' own classes. NeoForge 26.1 replaced it with
 * ValueIOSerializable (ValueInput / ValueOutput); colony data still serializes to plain NBT tags.
 *
 * @param <T> the tag type
 */
public interface INBTSerializable<T extends Tag>
{
    @UnknownNullability
    T serializeNBT(HolderLookup.Provider provider);

    void deserializeNBT(HolderLookup.Provider provider, T nbt);
}
