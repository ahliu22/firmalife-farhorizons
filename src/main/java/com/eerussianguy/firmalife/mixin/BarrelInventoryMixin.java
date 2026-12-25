package com.eerussianguy.firmalife.mixin;

import java.util.List;
import com.eerussianguy.firmalife.common.cellar.CellarExcessAccess;
import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.blockentities.BarrelInventoryCallback;

@Mixin(value = BarrelBlockEntity.BarrelInventory.class, remap = false)
public abstract class BarrelInventoryMixin implements CellarExcessAccess
{
    @Shadow
    @Final
    private List<ItemStack> excess;

    @Shadow
    @Final
    private BarrelInventoryCallback callback;

    @Override
    public List<ItemStack> getExcess()
    {
        return excess;
    }

    @Inject(method = "insertItemWithOverflow", at = @At("TAIL"))
    private void firmalife$updateCellarAfterOverflow(ItemStack stack, CallbackInfo ci)
    {
        if (callback instanceof CellarStorage storage)
        {
            CellarStorageHelper.updateCellarTraits(storage);
        }
    }
}
