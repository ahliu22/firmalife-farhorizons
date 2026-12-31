package com.eerussianguy.firmalife.common.items;

import java.util.Map;
import java.util.function.Supplier;
import com.eerussianguy.firmalife.common.blocks.Herb;
import com.eerussianguy.firmalife.common.util.FLClimateRanges;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.dries007.tfc.common.items.PlantableInfo;
import net.dries007.tfc.util.climate.ClimateRange;

public class HerbPlantItem extends BlockItem implements PlantableInfo
{
    private final Herb herb;
    private final Supplier<Block> cropBlock;
    @Nullable
    private final Supplier<Block> deadCropBlock;

    public HerbPlantItem(Block block, Properties properties, Herb herb, Supplier<Block> cropBlock)
    {
        this(block, properties, herb, cropBlock, null);
    }

    public HerbPlantItem(Block block, Properties properties, Herb herb, Supplier<Block> cropBlock, @Nullable Supplier<Block> deadCropBlock)
    {
        super(block, properties);
        this.herb = herb;
        this.cropBlock = cropBlock;
        this.deadCropBlock = deadCropBlock;
    }

    @Override
    public void registerBlocks(Map<Block, Item> blockToItemMap, Item item)
    {
        super.registerBlocks(blockToItemMap, item);
        blockToItemMap.put(cropBlock.get(), item);
        if (deadCropBlock != null)
        {
            blockToItemMap.put(deadCropBlock.get(), item);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        final Level level = context.getLevel();
        final BlockPlaceContext placeContext = new BlockPlaceContext(context);
        final BlockPos pos = placeContext.getClickedPos();
        if (placeContext.canPlace())
        {
            final BlockState cropState = cropBlock.get().getStateForPlacement(placeContext);
            final Player player = context.getPlayer();
            final CollisionContext collision = player == null ? CollisionContext.empty() : CollisionContext.of(player);
            if (cropState != null && cropState.canSurvive(level, pos) && level.isUnobstructed(cropState, pos, collision) && level.setBlock(pos, cropState, 11))
            {
                final ItemStack stack = context.getItemInHand();
                final SoundType sound = cropState.getSoundType(level, pos, player);
                level.playSound(player, pos, getPlaceSound(cropState, level, pos, player), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
                level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, cropState));
                cropState.getBlock().setPlacedBy(level, pos, cropState, player, stack);
                stack.consume(1, player);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useOn(context);
    }

    @Override
    public PlantNutrients getNutrientsInfo()
    {
        return new PlantNutrients(0.15F, 0.15F, 0.15F);
    }

    @Override
    public ClimateRange getClimateRangeInfo()
    {
        return FLClimateRanges.HERBS.get(herb).get();
    }
}
