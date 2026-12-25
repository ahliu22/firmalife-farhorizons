package com.eerussianguy.firmalife.common.blockentities;

import java.util.Set;
import java.util.function.Consumer;
import com.eerussianguy.firmalife.FirmaLife;
import com.eerussianguy.firmalife.client.model.InventoryBlockModel;
import com.eerussianguy.firmalife.common.cellar.CellarStorage;
import com.eerussianguy.firmalife.common.cellar.CellarStorageHelper;
import com.eerussianguy.firmalife.common.items.FLFoodTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.dries007.tfc.common.blockentities.InventoryBlockEntity;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodTrait;
import net.dries007.tfc.util.Helpers;

public class FoodShelfBlockEntity extends InventoryBlockEntity<ItemStackHandler> implements ClimateReceiver, CellarStorage
{
    private boolean climateValid = false;

    public FoodShelfBlockEntity(BlockPos pos, BlockState state)
    {
        this(FLBlockEntities.FOOD_SHELF.get(), pos, state);
    }

    public FoodShelfBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state, defaultInventory(1), FirmaLife.MOD_ID);
    }

    @Override
    public void setAndUpdateSlots(int slot)
    {
        super.setAndUpdateSlots(slot);
        updatePreservation(climateValid);
        requestModelDataUpdate();
        markForSync();
    }

    @Override
    public void markForSync()
    {
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        super.markForSync();
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider access)
    {
        climateValid = nbt.getBoolean(CellarStorageHelper.VALID_TAG);
        super.loadAdditional(nbt, access);
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider access)
    {
        super.saveAdditional(nbt, access);
        nbt.putBoolean(CellarStorageHelper.VALID_TAG, climateValid);
    }

    public boolean isClimateValid()
    {
        return climateValid;
    }

    @Override
    public boolean isCellarValid()
    {
        return climateValid;
    }

    @Override
    public void setCellarValid(boolean valid)
    {
        climateValid = valid;
        updatePreservation(valid);
        requestModelDataUpdate();
        markForSync();
    }

    @Override
    public void forEachCellarStack(Consumer<ItemStack> consumer)
    {
        consumer.accept(inventory.getStackInSlot(0));
    }

    @Override
    public void onLoadAdditional()
    {
        updatePreservation(climateValid);
    }

    @Override
    public void ejectInventory()
    {
        updatePreservation(false);
        super.ejectInventory();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack)
    {
        final ItemStack current = inventory.getStackInSlot(slot);
        if (!current.isEmpty())
        {
            return FoodCapability.areStacksStackableExceptCreationDate(normalizeForStorage(stack), normalizeForStorage(current));
        }
        return FoodCapability.get(stack) != null;
    }

    public Holder<FoodTrait> getFoodTrait()
    {
        return FLFoodTraits.SHELVED;
    }

    public Set<DeferredHolder<FoodTrait, FoodTrait>> getPossibleTraits()
    {
        return CellarStorageHelper.SHELF_TRAITS;
    }

    public ItemInteractionResult use(ItemStack held, Player player)
    {
        assert level != null;
        var res = ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!held.isEmpty() && isItemValid(0, held))
        {
            final ItemStack toInsert = normalizeForStorage(held);
            Helpers.playPlaceSound(player, level, player.blockPosition(), Blocks.CAKE.defaultBlockState());
            final ItemStack remainder = Helpers.mergeInsertStack(inventory, 0, toInsert);
            held.setCount(remainder.getCount());
            stripTraits(held);

            res = ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        else if (held.isEmpty())
        {
            final ItemStack stack = inventory.extractItem(0, player.isShiftKeyDown() ? Integer.MAX_VALUE : 1, false);
            if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            stripTraits(stack);
            ItemHandlerHelper.giveItemToPlayer(player, stack);
            res = ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        updatePreservation(climateValid);
        markForSync();
        return res;
    }

    public void updatePreservation(boolean preserved)
    {
        final ItemStack stack = inventory.getStackInSlot(0);
        if (preserved)
        {
            final Holder<FoodTrait> current = getFoodTrait();
            for (Holder<FoodTrait> trait : getPossibleTraits())
            {
                if (trait != current)
                {
                    FoodCapability.removeTrait(stack, trait);
                }
            }
            CellarStorageHelper.applyCellarTrait(stack);
            FoodCapability.applyTrait(stack, current);
        }
        else
        {
            stripTraits(stack);
        }
    }

    @Override
    public void setValid(Level level, BlockPos pos, boolean valid, int tier, ClimateType climate)
    {
        if (climate == ClimateType.CELLAR)
        {
            setCellarValid(valid);
        }
    }

    private ItemStack normalizeForStorage(ItemStack stack)
    {
        final ItemStack copy = stack.copy();
        stripTraits(copy);
        return copy;
    }

    private void stripTraits(ItemStack stack)
    {
        CellarStorageHelper.removeCellarTrait(stack);
        CellarStorageHelper.removeShelfTraits(stack);
    }

    @Override
    public ModelData getModelData()
    {
        assert level != null;
        return InventoryBlockModel.InventoryModelData.of(level, this);
    }
}
