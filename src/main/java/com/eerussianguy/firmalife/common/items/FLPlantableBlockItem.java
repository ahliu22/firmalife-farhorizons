package com.eerussianguy.firmalife.common.items;

import java.util.List;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeSaplingBlock;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.dries007.tfc.common.items.PlantableInfo;
import net.dries007.tfc.util.climate.ClimateRange;

public class FLPlantableBlockItem extends BlockItem implements PlantableInfo
{
    private final Supplier<ClimateRange> climateRange;
    private final List<Lifecycle> stages;
    private final LongSupplier ticksToGrow;

    public FLPlantableBlockItem(Block block, Supplier<ClimateRange> climateRange, Lifecycle[] stages)
    {
        super(block, new Item.Properties());
        this.climateRange = climateRange;
        this.stages = List.of(stages);
        this.ticksToGrow = block instanceof FruitTreeSaplingBlock sapling ? sapling::getTicksToGrow : () -> -1;
    }

    @Override
    public @Nullable ClimateRange getClimateRangeInfo()
    {
        return climateRange.get();
    }

    @Override
    public @Nullable List<Lifecycle> getLifecycleInfo()
    {
        return stages;
    }

    @Override
    public int getGrowthTimeInfo()
    {
        return (int) ticksToGrow.getAsLong();
    }
}
