package com.minecolonies.api.colony.savedata;

import org.jetbrains.annotations.Nullable;
import com.minecolonies.api.util.ValueIOBridge;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.util.Log;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.colony.Colony;
import com.minecolonies.core.colony.ColonyList;
import com.minecolonies.core.util.BackUpHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.minecolonies.api.util.constant.NbtTagConstants.TAG_COLONIES;
import static com.minecolonies.api.util.constant.NbtTagConstants.TAG_COLONY_MANAGER;

/**
 * The implementation of the colonyTagCapability.
 */
public class ServerColonySaveData extends SavedData implements IServerColonySaveData
{
    /**
     * World save data name.
     */
    /**
     * 26.1: saved data is addressed by id and stored as data/minecolonies/colony_manager.dat. 1.21.1 stored it as
     * data/minecolonies_colony_manager.dat; that file is read once when the new one does not exist yet (see migrate).
     */
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "colony_manager");

    /**
     * File name used by 1.21.1 in the same data folder.
     */
    private static final String LEGACY_FILE = ID.toDebugFileName() + ".dat";

    public static final SavedDataType<ServerColonySaveData> TYPE = new SavedDataType<>(
      ID,
      ServerColonySaveData::createOrMigrate,
      level -> CompoundTag.CODEC.xmap(
        tag -> {
            final ServerColonySaveData data = new ServerColonySaveData();
            data.readNBT(provider(level), tag);
            return data;
        },
        data -> data.writeNBT(provider(level), new CompoundTag())));

    private static HolderLookup.Provider provider(@Nullable final ServerLevel level)
    {
        return ValueIOBridge.provider(level);
    }

    /**
     * 1.21.1 kept the data of the overworld in world/data, of the nether in world/DIM-1/data and of the end in
     * world/DIM1/data; 26.1 moves every dimension to world/dimensions/<namespace>/<path>/data and only moves
     * vanilla's own files there. Mod files stay at the old place, so they are looked up there.
     */
    private static java.nio.file.Path legacyDataFolder(final net.minecraft.server.level.ServerLevel level)
    {
        final java.nio.file.Path root = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD)
        {
            return root.resolve("data");
        }
        if (level.dimension() == net.minecraft.world.level.Level.NETHER)
        {
            return root.resolve("DIM-1").resolve("data");
        }
        if (level.dimension() == net.minecraft.world.level.Level.END)
        {
            return root.resolve("DIM1").resolve("data");
        }
        return level.getDataStorage().dataFolder;
    }

    /**
     * Creates the save data of a level that has no file at the 26.1 location; reads the 1.21.1 file if there is one.
     */
    private static ServerColonySaveData createOrMigrate(@Nullable final ServerLevel level)
    {
        final ServerColonySaveData data = new ServerColonySaveData();
        if (level == null)
        {
            return data;
        }
        final Path legacy = legacyDataFolder(level).resolve(LEGACY_FILE);
        if (Files.isRegularFile(legacy))
        {
            try
            {
                final CompoundTag file = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap());
                data.readNBT(provider(level), file.getCompoundOrEmpty("data"));
                data.setDirty();
                Log.getLogger().info("Migrated MineColonies colony data from {} (1.21.1 layout) in {}", legacy, level.dimension().identifier());
            }
            catch (final IOException e)
            {
                Log.getLogger().error("Could not read the 1.21.1 MineColonies colony data {}", legacy, e);
            }
        }
        return data;
    }

    /**
     * The list of all colonies.
     */
    @NotNull
    private final ColonyList<IColony> colonies = new ColonyList<>();

    /**
     * Is this the main overworld cap?
     */
    private boolean overworld;

    private ServerColonySaveData()
    {

    }


    @Override
    public IColony createColony(@NotNull final ServerLevel w, @NotNull final String name, @NotNull final BlockPos pos)
    {
        return colonies.create(w, name, pos);
    }

    @Override
    public void deleteColony(final int id)
    {
        colonies.remove(id);
    }

    @Override
    public IColony getColony(final int id)
    {
        return colonies.get(id);
    }

    @Override
    public List<IColony> getColonies()
    {
        return colonies.getCopyAsList();
    }

    @Override
    public void addColony(final IColony colony)
    {
        colonies.add(colony);
    }

    @Override
    public int getTopID()
    {
        return colonies.getTopID();
    }

    @Override
    public boolean isDirty()
    {
        return true;
    }

    private CompoundTag writeNBT(@NotNull final HolderLookup.Provider provider, final CompoundTag inputTag)
    {
        final CompoundTag compound = new CompoundTag();
        final ListTag colonyTag = new ListTag();
        for (final IColony colony : colonies)
        {
            try
            {
                colonyTag.add(colony.getColonyTag());
            }
            catch (Exception e)
            {
                Log.getLogger()
                  .error("Colony: " + colony.getName() + " id:" + colony.getID() + " owner:" + colony.getPermissions().getOwnerName() + " could not be saved! Error:", e);
            }
        }

        compound.put(TAG_COLONIES, colonyTag);

        if (overworld)
        {
            final CompoundTag managerCompound = new CompoundTag();
            IColonyManager.getInstance().write(provider, managerCompound);
            compound.put(TAG_COLONY_MANAGER, managerCompound);
        }

        inputTag.put(Constants.MOD_ID, compound);
        return inputTag;
    }

    @Override
    public IServerColonySaveData setOverworld(final boolean overworld)
    {
        this.overworld = overworld;
        return this;
    }

    private void readNBT(@NotNull final HolderLookup.Provider provider, final CompoundTag inputTag)
    {
        final CompoundTag compound = inputTag.getCompoundOrEmpty(Constants.MOD_ID);

        if (!compound.contains(TAG_COLONIES))
        {
            BackUpHelper.loadManagerBackup(provider);
            return;
        }

        // Load all colonies from Nbt
        Multimap<BlockPos, IColony> tempColonies = ArrayListMultimap.create();
        for (final Tag tag : compound.getListOrEmpty(TAG_COLONIES))
        {
            final IColony colony = Colony.loadColony((CompoundTag) tag, null, provider);
            if (colony != null)
            {
                tempColonies.put(colony.getCenter(), colony);
                colonies.add(colony);
            }
        }

        if (compound.contains(TAG_COLONY_MANAGER))
        {
            IColonyManager.getInstance().read(provider, compound.getCompoundOrEmpty(TAG_COLONY_MANAGER));
            this.overworld = true;
        }

        // Check colonies for duplicates causing issues.
        for (final BlockPos pos : tempColonies.keySet())
        {
            // Check if any position has more than one colony
            if (tempColonies.get(pos).size() > 1)
            {
                Log.getLogger().warn("Detected duplicate colonies which are at the same position:");
                for (final IColony colony : tempColonies.get(pos))
                {
                    Log.getLogger()
                        .warn(
                        "ID: " + colony.getID() + " name:" + colony.getName() + " citizens:" + colony.getCitizenManager().getCitizens().size() + " building count:" + colony
                                                                                                                                                                        .getCommonBuildingManager()
                                                                                                                                                                        .getBuildings()
                                                                                                                                                                        .size());
                }
                Log.getLogger().warn("Check and remove all except one of the duplicated colonies above!");
            }
        }
    }
}