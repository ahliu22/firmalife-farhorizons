package com.eerussianguy.firmalife.mixin;

import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.common.blockentities.InventoryBlockEntity;

@Mixin(value = InventoryBlockEntity.class, remap = false)
public abstract class InventoryBlockEntityMixin
{
    @Inject(method = "setAndUpdateSlots", at = @At("HEAD"))
    private void firmalife$updateCellarOnContentsChanged(int slot, CallbackInfo ci)
    {
        if ((Object) this instanceof CellarStorage storage)
        {
            CellarStorageHelper.updateCellarTraits(storage);
        }
    }

    @Inject(method = "ejectInventory", at = @At("HEAD"))
    private void firmalife$removeCellarBeforeEject(CallbackInfo ci)
    {
        if ((Object) this instanceof CellarStorage storage)
        {
            CellarStorageHelper.removeCellarTrait(storage);
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void firmalife$saveCellarValidity(CompoundTag nbt, HolderLookup.Provider provider, CallbackInfo ci)
    {
        if ((Object) this instanceof CellarStorage storage)
        {
            nbt.putBoolean(CellarStorageHelper.VALID_TAG, storage.isCellarValid());
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void firmalife$loadCellarValidity(CompoundTag nbt, HolderLookup.Provider provider, CallbackInfo ci)
    {
        if ((Object) this instanceof CellarStorage storage)
        {
            storage.setCellarValid(nbt.getBoolean(CellarStorageHelper.VALID_TAG));
        }
    }
}
