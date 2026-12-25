package com.eerussianguy.firmalife.common.blockentities;

import com.eerussianguy.firmalife.common.FLTags;
import com.eerussianguy.firmalife.common.items.FLFoodTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.common.component.food.FoodTrait;
import net.dries007.tfc.util.Helpers;

public class HangerBlockEntity extends FoodShelfBlockEntity
{
    public HangerBlockEntity(BlockPos pos, BlockState state)
    {
        super(FLBlockEntities.HANGER.get(), pos, state);
    }

    @Override
    public Holder<FoodTrait> getFoodTrait()
    {
        return FLFoodTraits.HUNG;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack)
    {
        return super.isItemValid(slot, stack) && Helpers.isItem(stack, FLTags.Items.CAN_BE_HUNG);
    }
}
