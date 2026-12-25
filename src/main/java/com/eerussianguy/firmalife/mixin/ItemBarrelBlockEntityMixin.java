package com.eerussianguy.firmalife.mixin;

import java.util.function.Consumer;
import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.ahliu22.tfc_wooden_item_barrels.common.blockentity.ItemBarrelBlockEntity", remap = false)
public abstract class ItemBarrelBlockEntityMixin implements CellarStorage
{
    @Unique
    private boolean firmalife$cellarValid;

    @Unique
    private boolean firmalife$isClientSide()
    {
        final Level level = ((BlockEntity) (Object) this).getLevel();
        return level != null && level.isClientSide;
    }

    @Unique
    private Container firmalife$container()
    {
        return (Container) (Object) this;
    }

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
        final Container container = firmalife$container();
        for (int i = 0; i < container.getContainerSize(); i++)
        {
            consumer.accept(container.getItem(i));
        }
    }

    @Inject(method = "setItem", at = @At("TAIL"))
    private void firmalife$updateCellarOnSetItem(int slot, ItemStack stack, CallbackInfo ci)
    {
        if (firmalife$isClientSide())
        {
            return;
        }
        final ItemStack stored = firmalife$container().getItem(slot);
        if (isCellarValid())
        {
            CellarStorageHelper.applyCellarTrait(stored);
        }
        else
        {
            CellarStorageHelper.removeCellarTrait(stored);
        }
    }

    @Inject(method = "removeItem", at = @At("RETURN"))
    private void firmalife$removeCellarOnRemoveItem(int slot, int count, CallbackInfoReturnable<ItemStack> cir)
    {
        if (!firmalife$isClientSide())
        {
            CellarStorageHelper.removeCellarTrait(cir.getReturnValue());
        }
    }

    @Inject(method = "removeItemNoUpdate", at = @At("RETURN"))
    private void firmalife$removeCellarOnRemoveItemNoUpdate(int slot, CallbackInfoReturnable<ItemStack> cir)
    {
        if (!firmalife$isClientSide())
        {
            CellarStorageHelper.removeCellarTrait(cir.getReturnValue());
        }
    }

    @Inject(method = "removePreservation", at = @At("HEAD"))
    private void firmalife$stripCellarOnDrop(CallbackInfo ci)
    {
        CellarStorageHelper.removeCellarTrait(this);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void firmalife$saveCellarValidity(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci)
    {
        tag.putBoolean(CellarStorageHelper.VALID_TAG, isCellarValid());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void firmalife$loadCellarValidity(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci)
    {
        setCellarValid(tag.getBoolean(CellarStorageHelper.VALID_TAG));
    }
}
