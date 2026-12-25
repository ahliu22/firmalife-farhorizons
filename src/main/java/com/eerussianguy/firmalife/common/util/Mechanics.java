package com.eerussianguy.firmalife.common.util;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.function.Predicate;
import com.eerussianguy.firmalife.common.FLTags;
import com.eerussianguy.firmalife.common.blockentities.ClimateStationBlockEntity;
import com.eerussianguy.firmalife.common.blocks.FLBlocks;
import com.eerussianguy.firmalife.config.FLConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.TriPredicate;

import net.dries007.tfc.util.Helpers;

public final class Mechanics
{
    public static Set<BlockPos> floodfill(Level level, BlockPos startPos, BlockPos.MutableBlockPos mutable, BoundingBox bounds, TriPredicate<BlockState, BlockPos, Direction> wallPredicate, Predicate<BlockState> interiorPredicate, boolean testOrigin, int lastSize, Direction[] checkDirections)
    {
        if (testOrigin && !wallPredicate.test(level.getBlockState(startPos), startPos, Direction.UP))
        {
            return Collections.emptySet();
        }

        final int maxSize = bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan();
        final Set<BlockPos> filled = lastSize == -1 ? new HashSet<>() : new HashSet<>(lastSize);
        final LinkedList<BlockPos> queue = new LinkedList<>();
        filled.add(startPos);
        queue.addFirst(startPos);

        while (!queue.isEmpty())
        {
            if (filled.size() > maxSize)
            {
                return Collections.emptySet(); // this means the floodfill failed to contain itself
            }
            BlockPos testPos = queue.removeFirst();
            for (Direction direction : checkDirections)
            {
                mutable.set(testPos).move(direction);
                if (!filled.contains(mutable))
                {
                    final BlockState stateAt = level.getBlockState(mutable);
                    if (!wallPredicate.test(stateAt, mutable, direction)) // proper walls prevent adding new blocks to the floodfill, essentially bounding it
                    {
                        if (interiorPredicate.test(stateAt)) // only add positions that match our 'inside' predicate.
                        {
                            if (!bounds.isInside(mutable))
                            {
                                return Collections.emptySet(); // we are way outside the realm of possibility...
                            }
                            else
                            {
                                // Valid flood fill location
                                BlockPos posNext = mutable.immutable();
                                queue.addFirst(posNext);
                                filled.add(posNext);
                            }
                        }
                        else
                        {
                            return Collections.emptySet(); // we ran into a block that can't be inside or outside
                        }
                    }

                }
            }
        }
        return filled;
    }

    @Nullable
    public static Set<BlockPos> getCellar(Level level, BlockPos pos, BlockState state)
    {
        return getCellar(level, pos, state, -1);
    }

    @Nullable
    public static Set<BlockPos> getCellar(Level level, BlockPos pos, BlockState state, int lastSize)
    {
        final BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (Direction d : Helpers.DIRECTIONS)
        {
            mutable.setWithOffset(pos, d);
            if (CELLAR.test(level.getBlockState(mutable)))
            {
                return tryFindCellarInfo(level, pos, lastSize, mutable);
            }
        }
        if (level.getBlockEntity(pos) instanceof ClimateStationBlockEntity station && station.favoriteIsCellar())
        {
            return tryFindCellarInfo(level, pos, lastSize, mutable);
        }
        return null;
    }

    @Nullable
    private static Set<BlockPos> tryFindCellarInfo(Level level, BlockPos pos, int lastSize, BlockPos.MutableBlockPos mutable)
    {
        final BoundingBox box = new BoundingBox(pos).inflatedBy(FLConfig.SERVER.greenhouseRadius.get());
        final Set<BlockPos> filled = floodfill(level, pos, mutable, box, (s, p, dir) -> CELLAR.test(s), s -> !Helpers.isBlock(s, FLBlocks.CLIMATE_STATION.get()), false, lastSize, Helpers.DIRECTIONS);
        return filled.isEmpty() ? null : filled;
    }


    @Nullable
    public static GreenhouseInfo getGreenhouse(Level level, BlockPos pos, BlockState state)
    {
        final BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (Direction d : Helpers.DIRECTIONS)
        {
            mutable.setWithOffset(pos, d);
            final GreenhouseType greenhouse = GreenhouseType.get(level.getBlockState(mutable));
            if (greenhouse != null)
            {
                return tryFindGreenhouseInfo(level, pos, mutable, greenhouse);
            }
        }
        if (level.getBlockEntity(pos) instanceof ClimateStationBlockEntity station && station.getFavoriteType() != null)
        {
            return tryFindGreenhouseInfo(level, pos, mutable, station.getFavoriteType());
        }
        return null;
    }

    @Nullable
    private static GreenhouseInfo tryFindGreenhouseInfo(Level level, BlockPos pos, BlockPos.MutableBlockPos mutable, GreenhouseType greenhouse)
    {
        final BoundingBox box = new BoundingBox(pos).inflatedBy(FLConfig.SERVER.greenhouseRadius.get());
        // Partial blocks (panels, stairs, slabs) can be entered through an open face, so the face being exited also has to be checked
        final TriPredicate<BlockState, BlockPos, Direction> predicate = (wallState, wallPos, direction) -> {
            final BlockPos fromPos = wallPos.relative(direction.getOpposite());
            final BlockState fromState = level.getBlockState(fromPos);
            if (greenhouse.ingredient().test(fromState) && fromState.isFaceSturdy(level, fromPos, direction))
                return true;
            if (Helpers.isBlock(wallState, FLTags.Blocks.ALWAYS_VALID_GREENHOUSE_WALL))
                return true; // short circuit for stuff we know will pass (plus exempt doors)
            if (direction == Direction.DOWN)
                return (!wallState.isAir() && !wallState.canBeReplaced()) || !wallState.getFluidState().isEmpty();
            if (!greenhouse.ingredient().test(wallState))
                return false;
            if (direction == Direction.UP && wallState.getBlock() instanceof SlabBlock)
                return true;
            return wallState.isFaceSturdy(level, wallPos, direction.getOpposite());
        };
        Set<BlockPos> filled = floodfill(level, pos, mutable, box, predicate, s -> !Helpers.isBlock(s, FLBlocks.CLIMATE_STATION.get()), false, 120, Helpers.DIRECTIONS);
        if (filled.isEmpty())
        {
            return null;
        }
        if (level.getBlockEntity(pos) instanceof ClimateStationBlockEntity station)
        {
            station.setFavorite(greenhouse);
        }
        return new GreenhouseInfo(greenhouse, filled);
    }

    public record GreenhouseInfo(GreenhouseType type, Set<BlockPos> positions) {}

    public static final Predicate<BlockState> CELLAR = state -> Helpers.isBlock(state, FLTags.Blocks.CELLAR_INSULATION);

}
