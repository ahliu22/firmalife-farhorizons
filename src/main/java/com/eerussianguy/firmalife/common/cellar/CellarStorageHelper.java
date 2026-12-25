package com.eerussianguy.firmalife.common.cellar;

import java.util.Set;
import com.eerussianguy.firmalife.common.blockentities.ClimateReceiver;
import com.eerussianguy.firmalife.common.blockentities.FoodShelfBlockEntity;
import com.eerussianguy.firmalife.common.items.FLFoodTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.dries007.tfc.common.blockentities.TFCBlockEntity;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodTrait;
import net.dries007.tfc.common.container.ISlotCallback;

public final class CellarStorageHelper
{
    public static final String VALID_TAG = "climateValid";
    public static final Set<DeferredHolder<FoodTrait, FoodTrait>> SHELF_TRAITS = Set.of(
        FLFoodTraits.SHELVED, FLFoodTraits.SHELVED_2, FLFoodTraits.SHELVED_3,
        FLFoodTraits.HUNG, FLFoodTraits.HUNG_2, FLFoodTraits.HUNG_3
    );

    private CellarStorageHelper() {}

    public static void applyCellarTrait(ItemStack stack)
    {
        if (!stack.isEmpty() && FoodCapability.has(stack) && !FoodCapability.hasTrait(stack, FLFoodTraits.CELLAR))
        {
            FoodCapability.applyTrait(stack, FLFoodTraits.CELLAR);
        }
    }

    public static boolean removeCellarTrait(ItemStack stack)
    {
        if (stack.isEmpty() || !FoodCapability.hasTrait(stack, FLFoodTraits.CELLAR))
        {
            return false;
        }
        FoodCapability.removeTrait(stack, FLFoodTraits.CELLAR);
        return true;
    }

    public static void applyCellarTrait(CellarStorage storage)
    {
        storage.forEachCellarStack(CellarStorageHelper::applyCellarTrait);
    }

    public static void removeCellarTrait(CellarStorage storage)
    {
        storage.forEachCellarStack(stack -> removeCellarTrait(stack));
    }

    public static void updateCellarTraits(CellarStorage storage)
    {
        if (storage.isCellarValid())
        {
            applyCellarTrait(storage);
        }
        else
        {
            removeCellarTrait(storage);
        }
    }

    public static boolean removeShelfTraits(ItemStack stack)
    {
        boolean changed = false;
        for (Holder<FoodTrait> trait : SHELF_TRAITS)
        {
            if (!stack.isEmpty() && FoodCapability.hasTrait(stack, trait))
            {
                FoodCapability.removeTrait(stack, trait);
                changed = true;
            }
        }
        return changed;
    }

    public static void stripTraitsForExtraction(ItemStack stack, ISlotCallback callback)
    {
        removeCellarTrait(stack);
        if (callback instanceof FoodShelfBlockEntity)
        {
            removeShelfTraits(stack);
        }
    }

    public static void markChanged(CellarStorage storage)
    {
        if (storage instanceof BlockEntity blockEntity)
        {
            if (blockEntity instanceof TFCBlockEntity tfc && blockEntity.getLevel() != null && !blockEntity.getLevel().isClientSide())
            {
                tfc.markForSync();
            }
            else
            {
                blockEntity.setChanged();
            }
        }
    }

    public static void onPlaced(Level level, BlockPos pos)
    {
        if (level instanceof ServerLevel server && server.getBlockEntity(pos) instanceof CellarStorage storage)
        {
            if (storage.isCellarValid())
            {
                storage.setCellarValid(false);
            }
            final ClimateReceiver receiver = ClimateReceiver.get(server, pos);
            if (receiver != null)
            {
                receiver.findClimateStation(server, pos);
            }
        }
    }

    public static void stripPlayerInventory(ServerPlayer player)
    {
        boolean changed = false;
        final Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items)
        {
            changed |= removeCellarTrait(stack);
            changed |= removeShelfTraits(stack);
        }
        for (ItemStack stack : inventory.offhand)
        {
            changed |= removeCellarTrait(stack);
            changed |= removeShelfTraits(stack);
        }
        final AbstractContainerMenu menu = player.containerMenu;
        final ItemStack carried = menu == null ? ItemStack.EMPTY : menu.getCarried();
        if (!carried.isEmpty())
        {
            changed |= removeCellarTrait(carried);
            changed |= removeShelfTraits(carried);
        }
        if (changed)
        {
            inventory.setChanged();
            if (menu != null)
            {
                menu.broadcastChanges();
            }
        }
    }
}
