package com.eerussianguy.firmalife.common.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import com.eerussianguy.firmalife.FirmaLife;
import com.eerussianguy.firmalife.common.blocks.plant.IGrape;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.crop.DeadCropBlock;
import net.dries007.tfc.common.blocks.crop.ICropBlock;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeBranchBlock;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeSaplingBlock;
import net.dries007.tfc.common.blocks.plant.fruit.SeasonalPlantBlock;
import net.dries007.tfc.util.climate.ClimateRange;

@EventBusSubscriber(modid = FirmaLife.MOD_ID)
public final class GreenhouseClimate
{
    private static final Map<Level, Map<BlockPos, Integer>> CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Integer> QUERY_BOOST = new ThreadLocal<>();

    private GreenhouseClimate() {}

    @SubscribeEvent
    private static void onLevelUnload(LevelEvent.Unload event)
    {
        if (event.getLevel() instanceof Level level)
        {
            CACHE.remove(level);
        }
    }

    public static void setPositions(Level level, Collection<BlockPos> positions, int boost)
    {
        if (boost <= 0)
        {
            removePositions(level, positions);
            return;
        }
        final Map<BlockPos, Integer> map = CACHE.computeIfAbsent(level, key -> new ConcurrentHashMap<>());
        for (BlockPos pos : positions)
        {
            map.put(pos.immutable(), boost);
        }
    }

    public static void removePositions(Level level, Collection<BlockPos> positions)
    {
        final Map<BlockPos, Integer> map = CACHE.get(level);
        if (map != null)
        {
            for (BlockPos pos : positions)
            {
                map.remove(pos.immutable());
            }
        }
    }

    public static int getBoost(Level level, BlockPos pos)
    {
        final Map<BlockPos, Integer> map = CACHE.get(level);
        if (map == null)
        {
            return 0;
        }
        final Integer boost = map.get(pos);
        return boost == null ? 0 : boost;
    }

    /**
     * @return The greenhouse boost for a temperature query at {@code pos}, or {@code 0} if it is not a climate-sensitive plant
     * in a valid greenhouse. Some plant tooltips query the soil beneath the plant, so the block above is checked as well.
     */
    public static int getPlantBoost(Level level, BlockPos pos)
    {
        final int boost = getBoost(level, pos);
        if (boost > 0 && isClimatePlant(level.getBlockState(pos)))
        {
            return boost;
        }
        final BlockPos abovePos = pos.above();
        final int aboveBoost = getBoost(level, abovePos);
        if (aboveBoost > 0 && isPlantableSoil(level.getBlockState(pos)) && isClimatePlant(level.getBlockState(abovePos)))
        {
            return aboveBoost;
        }
        return 0;
    }

    public static boolean isClimatePlant(BlockState state)
    {
        final Block block = state.getBlock();
        return state.is(BlockTags.CROPS)
            || state.is(TFCTags.Blocks.FRUIT_TREE_BRANCH)
            || state.is(TFCTags.Blocks.FRUIT_TREE_LEAVES)
            || state.is(TFCTags.Blocks.FRUIT_TREE_SAPLING)
            || state.is(TFCTags.Blocks.SPREADING_BUSHES)
            || block instanceof ICropBlock
            || block instanceof DeadCropBlock
            || block instanceof SeasonalPlantBlock
            || block instanceof FruitTreeSaplingBlock
            || block instanceof FruitTreeBranchBlock
            || block instanceof IGrape;
    }

    private static boolean isPlantableSoil(BlockState state)
    {
        return state.is(BlockTags.DIRT)
            || state.is(TFCTags.Blocks.BUSH_PLANTABLE_ON)
            || state.is(TFCTags.Blocks.FARMLANDS)
            || state.is(TFCTags.Blocks.SPREADING_FRUIT_GROWS_ON)
            || state.is(TFCTags.Blocks.SEA_BUSH_PLANTABLE_ON);
    }

    public static ClimateRange widen(ClimateRange range, int boost)
    {
        if (boost <= 0)
        {
            return range;
        }
        return new ClimateRange(
            range.minHydration(),
            range.maxHydration(),
            range.hydrationWiggleRange(),
            range.minTemperature() - boost,
            range.maxTemperature() + boost,
            range.temperatureWiggleRange()
        );
    }

    public static ClimateRange widenForTooltip(Level level, BlockPos pos, ClimateRange range)
    {
        final int boost = getPlantBoost(level, pos);
        // The range is widened here, so the pending query boost must not be applied a second time by ClimateRangeMixin
        clearQueryBoost();
        return widen(range, boost);
    }

    public static void onTemperatureQuery(Level level, BlockPos pos)
    {
        final int boost = getPlantBoost(level, pos);
        if (boost > 0)
        {
            QUERY_BOOST.set(boost);
        }
        else
        {
            QUERY_BOOST.remove();
        }
    }

    public static int getQueryBoost()
    {
        final Integer boost = QUERY_BOOST.get();
        return boost == null ? 0 : boost;
    }

    public static int consumeQueryBoost()
    {
        final Integer boost = QUERY_BOOST.get();
        if (boost != null)
        {
            QUERY_BOOST.remove();
            return boost;
        }
        return 0;
    }

    public static void clearQueryBoost()
    {
        QUERY_BOOST.remove();
    }
}
