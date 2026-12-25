package com.eerussianguy.firmalife.mixin;

import java.util.function.Consumer;
import com.eerussianguy.firmalife.common.cellar.CellarExcessAccess;
import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;

@Mixin(value = BarrelBlockEntity.class, remap = false)
public abstract class BarrelBlockEntityMixin implements CellarStorage
{
    @Unique
    private boolean firmalife$cellarValid;

    @Override
    public boolean isCellarValid()
    {
        return firmalife$cellarValid;
    }

    @Override
    public void setCellarValid(boolean valid)
    {
        firmalife$cellarValid = valid;
        CellarStorageHelper.updateCellarTraits(this);
        CellarStorageHelper.markChanged(this);
    }

    @Override
    public void forEachCellarStack(Consumer<ItemStack> consumer)
    {
        final BarrelBlockEntity self = (BarrelBlockEntity) (Object) this;
        final BarrelBlockEntity.BarrelInventory inventory = self.getInventory();
        for (int i = 0; i < inventory.getSlots(); i++)
        {
            consumer.accept(inventory.getStackInSlot(i));
        }
        if (inventory instanceof CellarExcessAccess access)
        {
            for (ItemStack stack : access.getExcess())
            {
                consumer.accept(stack);
            }
        }
    }

    @Inject(method = "setAndUpdateSlots", at = @At("TAIL"))
    private void firmalife$updateCellarOnContentsChanged(int slot, CallbackInfo ci)
    {
        CellarStorageHelper.updateCellarTraits(this);
    }

    @Inject(method = "collectImplicitComponents", at = @At("HEAD"))
    private void firmalife$stripCellarFromComponents(DataComponentMap.Builder builder, CallbackInfo ci)
    {
        CellarStorageHelper.removeCellarTrait(this);
    }

    @Inject(method = "collectImplicitComponents", at = @At("TAIL"))
    private void firmalife$restoreCellarAfterComponents(DataComponentMap.Builder builder, CallbackInfo ci)
    {
        if (isCellarValid())
        {
            CellarStorageHelper.applyCellarTrait(this);
        }
    }

    @Inject(method = "applyImplicitComponents", at = @At("HEAD"))
    private void firmalife$resetCellarOnPlacement(CallbackInfo ci)
    {
        setCellarValid(false);
    }

    @Inject(method = "applyImplicitComponents", at = @At("TAIL"))
    private void firmalife$stripCellarAfterPlacement(CallbackInfo ci)
    {
        CellarStorageHelper.removeCellarTrait(this);
    }
}
