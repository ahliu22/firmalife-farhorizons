package com.eerussianguy.firmalife.common.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.common.blockentities.CropBlockEntity;

public class FLHerbCropBlockEntity extends CropBlockEntity
{
    public static void serverTick(Level level, BlockPos pos, BlockState state, CropBlockEntity crop)
    {
        CropBlockEntity.serverTick(level, pos, state, crop);
    }

    public FLHerbCropBlockEntity(BlockPos pos, BlockState state)
    {
        this(FLBlockEntities.HERB_CROP.get(), pos, state);
    }

    public FLHerbCropBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }
}
