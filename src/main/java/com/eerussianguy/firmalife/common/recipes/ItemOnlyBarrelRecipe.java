package com.eerussianguy.firmalife.common.recipes;

import java.util.Optional;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.recipes.BarrelRecipe;
import net.dries007.tfc.common.recipes.InstantBarrelRecipe;
import net.dries007.tfc.common.recipes.input.BarrelInventory;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.Helpers;

/**
 * An instant barrel recipe with an item input and no fluid input. TFC 1.21 requires barrel recipes to have a non-empty
 * fluid input, which makes item-only instant recipes impossible to express with {@link BarrelRecipe}. This subclass
 * keeps the regular instant barrel recipe type so the barrel can find it, while matching an empty barrel (or one that
 * already contains the output fluid).
 */
public class ItemOnlyBarrelRecipe extends InstantBarrelRecipe
{
    public static final MapCodec<ItemOnlyBarrelRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        SizedIngredient.FLAT_CODEC.fieldOf("input_item").forGetter(ItemOnlyBarrelRecipe::getInputItem),
        ItemStackProvider.CODEC.fieldOf("output_item").forGetter(ItemOnlyBarrelRecipe::getOutputItem),
        FluidStack.CODEC.optionalFieldOf("output_fluid", FluidStack.EMPTY).forGetter(ItemOnlyBarrelRecipe::getOutputFluid),
        SoundEvent.CODEC.optionalFieldOf("sound", Holder.direct(SoundEvents.BREWING_STAND_BREW)).forGetter(ItemOnlyBarrelRecipe::getSound)
    ).apply(i, ItemOnlyBarrelRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemOnlyBarrelRecipe> STREAM_CODEC = StreamCodec.composite(
        SizedIngredient.STREAM_CODEC, ItemOnlyBarrelRecipe::getInputItem,
        ItemStackProvider.STREAM_CODEC, ItemOnlyBarrelRecipe::getOutputItem,
        FluidStack.OPTIONAL_STREAM_CODEC, ItemOnlyBarrelRecipe::getOutputFluid,
        ByteBufCodecs.holderRegistry(Registries.SOUND_EVENT), ItemOnlyBarrelRecipe::getSound,
        ItemOnlyBarrelRecipe::new
    );

    private static final SizedFluidIngredient NO_INPUT_FLUID = new SizedFluidIngredient(FluidIngredient.empty(), 1);

    public ItemOnlyBarrelRecipe(SizedIngredient inputItem, ItemStackProvider outputItem, FluidStack outputFluid, Holder<SoundEvent> sound)
    {
        this(new Base(Optional.of(inputItem), NO_INPUT_FLUID, outputItem, outputFluid, sound));
    }

    public ItemOnlyBarrelRecipe(ItemLike inputItem, ItemLike outputItem, FluidStack outputFluid)
    {
        this(SizedIngredient.of(inputItem, 1), ItemStackProvider.of(outputItem), outputFluid, Holder.direct(SoundEvents.BREWING_STAND_BREW));
    }

    private ItemOnlyBarrelRecipe(BarrelRecipe parent)
    {
        super(parent);
    }

    public Holder<SoundEvent> getSound()
    {
        return sound;
    }

    @Override
    public boolean matches(BarrelInventory container)
    {
        if (inputItem.isEmpty() || !inputItem.get().test(container.getStackInSlot(BarrelBlockEntity.SLOT_ITEM)))
        {
            return false;
        }
        final FluidStack fluid = container.getFluidInTank(0);
        if (!fluid.isEmpty() && !FluidStack.isSameFluidSameComponents(outputFluid, fluid))
        {
            return false;
        }
        return fluid.getAmount() + outputFluid.getAmount() <= TFCConfig.SERVER.barrelCapacity.get();
    }

    @Override
    public void assembleOutputs(BarrelInventory inventory)
    {
        inventory.whileMutable(() -> {
            if (inputItem.isEmpty())
            {
                return;
            }
            final ItemStack stack = Helpers.removeStack(inventory, BarrelBlockEntity.SLOT_ITEM);
            final FluidStack fluid = inventory.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE);
            final int capacity = TFCConfig.SERVER.barrelCapacity.get();
            final int existingFluid = FluidStack.isSameFluidSameComponents(outputFluid, fluid) ? fluid.getAmount() : 0;
            int multiplier = stack.getCount() / inputItem.get().count();
            if (!outputFluid.isEmpty())
            {
                multiplier = Math.min(multiplier, (capacity - existingFluid) / outputFluid.getAmount());
            }

            final ItemStack output = outputItem.getSingleStack(stack);
            if (!output.isEmpty())
            {
                Helpers.consumeInStackSizeIncrements(output, multiplier * output.getCount(), inventory::insertItemWithOverflow);
            }
            final int remaining = stack.getCount() - multiplier * inputItem.get().count();
            if (remaining > 0)
            {
                final ItemStack remainder = stack.copy();
                remainder.setCount(remaining);
                inventory.insertItemWithOverflow(remainder);
            }

            final FluidStack outputFluid = this.outputFluid.copy();
            if (outputFluid.isEmpty())
            {
                if (!fluid.isEmpty())
                {
                    inventory.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
                }
            }
            else
            {
                outputFluid.setAmount(Math.min(capacity, outputFluid.getAmount() * multiplier + existingFluid));
                inventory.fill(outputFluid, IFluidHandler.FluidAction.EXECUTE);
            }
        });
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return FLRecipeSerializers.ITEM_ONLY_BARREL.get();
    }

    private static final class Base extends BarrelRecipe
    {
        private Base(Optional<SizedIngredient> inputItem, SizedFluidIngredient inputFluid, ItemStackProvider outputItem, FluidStack outputFluid, Holder<SoundEvent> sound)
        {
            super(inputItem, inputFluid, outputItem, outputFluid, sound);
        }
    }
}
