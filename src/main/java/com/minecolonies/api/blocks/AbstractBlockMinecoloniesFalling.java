package com.minecolonies.api.blocks;

import com.minecolonies.api.blocks.interfaces.IBlockMinecolonies;
import net.minecraft.core.Registry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;

public abstract class AbstractBlockMinecoloniesFalling<B extends AbstractBlockMinecoloniesFalling<B>> extends FallingBlock implements IBlockMinecolonies<B>
{
    public AbstractBlockMinecoloniesFalling(final Properties properties)
    {
        super(properties);
    }

    @Override
    public void registerBlockItem(final Registry<Item> registry, final Item.Properties properties)
    {
        com.minecolonies.api.util.BlockIds.itemProps(properties, getRegistryName());
        Registry.register(registry, getRegistryName(), new BlockItem(this, properties));
    }

    @Override
    public B registerBlock(final Registry<Block> registry)
    {
        com.minecolonies.api.util.BlockIds.fix(this, getRegistryName());
        Registry.register(registry, getRegistryName(), this);
        return (B) this;
    }

    /**
     * Colour of the falling dust particles (abstract in FallingBlock since 1.21.2).
     */
    @Override
    public int getDustColor(final net.minecraft.world.level.block.state.BlockState state, final net.minecraft.world.level.BlockGetter level, final net.minecraft.core.BlockPos pos)
    {
        return -16777216;
    }
}
