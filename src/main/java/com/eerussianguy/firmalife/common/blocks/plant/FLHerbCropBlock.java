package com.eerussianguy.firmalife.common.blocks.plant;

import java.util.function.Supplier;
import com.eerussianguy.firmalife.common.blocks.Herb;
import com.eerussianguy.firmalife.common.util.FLClimateRanges;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.TFCBlockStateProperties;
import net.dries007.tfc.common.blocks.crop.CropBlock;

public class FLHerbCropBlock extends CropBlock
{
    private final Herb herb;

    public FLHerbCropBlock(ExtendedProperties properties, Herb herb, Supplier<? extends Item> plant)
    {
        // No dead crop block is registered; die() removes the crop and drops plants via the loot table.
        super(properties, 1, () -> Blocks.AIR, plant, 0.15F, 0.15F, 0.15F, FLClimateRanges.HERBS.get(herb));
        this.herb = herb;
    }

    public Herb getHerb()
    {
        return herb;
    }

    public Item getSeed()
    {
        return seeds.get();
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state)
    {
        return false;
    }

    @Override
    public IntegerProperty getAgeProperty()
    {
        return TFCBlockStateProperties.AGE_1;
    }

    @Override
    protected void postGrowthTick(Level level, BlockPos pos, BlockState state, CropBlockEntity crop)
    {
        final int age = crop.getGrowth() == 1.0F ? getMaxAge() : (int) (crop.getGrowth() * getMaxAge());
        level.setBlockAndUpdate(pos, state.setValue(getAgeProperty(), age));
    }

    @Override
    public void die(Level level, BlockPos pos, BlockState state, boolean fullyGrown)
    {
        if (!level.isClientSide)
        {
            // Mature crops drop four plants through the loot table; immature crops drop nothing.
            Block.dropResources(state.setValue(getAgeProperty(), fullyGrown ? getMaxAge() : 0), level, pos);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }
}
