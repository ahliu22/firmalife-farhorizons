package com.eerussianguy.firmalife.common.cellar;

import com.eerussianguy.firmalife.common.blockentities.ClimateReceiver;
import com.eerussianguy.firmalife.common.blockentities.ClimateType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class CellarReceiver implements ClimateReceiver
{
    private final CellarStorage storage;

    public CellarReceiver(CellarStorage storage)
    {
        this.storage = storage;
    }

    @Override
    public void setValid(Level level, BlockPos pos, boolean valid, int tier, ClimateType climate)
    {
        if (climate == ClimateType.CELLAR)
        {
            storage.setCellarValid(valid);
        }
    }
}
