package com.eerussianguy.firmalife.mixin;

import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.dries007.tfc.common.capabilities.InventoryItemHandler;
import net.dries007.tfc.common.container.ISlotCallback;

@Mixin(value = InventoryItemHandler.class, remap = false)
public abstract class InventoryItemHandlerMixin extends ItemStackHandler
{
    @Shadow
    @Final
    private ISlotCallback callback;

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate)
    {
        final ItemStack stack = super.extractItem(slot, amount, simulate);
        if (callback instanceof CellarStorage)
        {
            CellarStorageHelper.stripTraitsForExtraction(stack, callback);
        }
        return stack;
    }
}
