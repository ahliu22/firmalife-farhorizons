package com.eerussianguy.firmalife.recipes;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.eerussianguy.firmalife.common.FLHelpers;
import com.eerussianguy.firmalife.common.FLTags;
import com.eerussianguy.firmalife.common.items.FLFood;
import com.eerussianguy.firmalife.common.items.FLItems;
import com.eerussianguy.firmalife.common.recipes.ItemOnlyBarrelRecipe;
import com.eerussianguy.firmalife.common.recipes.OvenRecipe;
import com.eerussianguy.firmalife.common.util.ExtraFluid;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import net.dries007.tfc.client.TFCSounds;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.CastingRecipe;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.recipes.KnappingRecipe;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.util.DataGenerationHelpers;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.data.KnappingPattern;
import net.dries007.tfc.util.data.KnappingType;

public interface NutRecipes extends Recipes
{
    float POTTERY_HEAT = 1399f;
    int NUT_ROAST_TEMPERATURE = 400;
    int NUT_ROAST_TIME = 1000;
    int COCONUT_WATER_AMOUNT = 100;
    int TRAIL_MIX_COUNT = 2;
    int SUNFLOWER_SEED_COUNT = 3;
    int SHREDDED_COCONUT_COUNT = 1;

    default void nutRecipes()
    {
        fakeClayKnappingType();
        malletMold();
        malletHeads();
        mallets();
        roastedNuts();
        sunflowerSeeds();
        coconut();
        trailMix();
    }

    private void malletMold()
    {
        add(nameOf(FLItems.UNFIRED_MALLET_MOLD), new KnappingRecipe(
            KnappingType.MANAGER.getCheckedReference(Helpers.identifier("clay")),
            KnappingPattern.from(false, "XXXXX", "X   X", "X   X", "XX XX", "XXXXX"),
            Optional.empty(),
            new ItemStack(FLItems.UNFIRED_MALLET_MOLD.get())
        ));
        new DataGenerationHelpers.Builder((name, r) -> add(nameOf(FLItems.UNFIRED_MALLET_MOLD) + "_to_clay", r))
            .input(FLItems.UNFIRED_MALLET_MOLD)
            .shapeless(Items.CLAY_BALL, 5);
        add(nameOf(FLItems.MALLET_MOLD), new HeatingRecipe(
            Ingredient.of(FLItems.UNFIRED_MALLET_MOLD),
            ItemStackProvider.of(FLItems.MALLET_MOLD),
            FluidStack.EMPTY,
            POTTERY_HEAT,
            false
        ));
    }

    private void malletHeads()
    {
        for (Metal metal : Metal.values())
        {
            if (metal.tier() > 0)
            {
                add(metal.getSerializedName() + "_mallet_head", new AnvilRecipe(
                    Ingredient.of(commonTagOf(Registries.ITEM, "ingots/" + metal.getSerializedName())),
                    metal.tier(),
                    List.of(ForgeRule.PUNCH_LAST, ForgeRule.SHRINK_NOT_LAST),
                    true,
                    ItemStackProvider.of(FLItems.MALLET_HEADS.get(metal))
                ));
            }
        }
        for (Metal metal : List.of(Metal.COPPER, Metal.BRONZE, Metal.BISMUTH_BRONZE, Metal.BLACK_BRONZE))
        {
            add(metal.getSerializedName() + "_mallet_head", new CastingRecipe(
                Ingredient.of(FLItems.MALLET_MOLD),
                SizedFluidIngredient.of(fluidOf(metal), 100),
                ItemStackProvider.of(FLItems.MALLET_HEADS.get(metal)),
                1f
            ));
        }
    }

    private void mallets()
    {
        for (Metal metal : Metal.values())
        {
            if (metal.tier() > 0)
            {
                recipe()
                    .input('S', Tags.Items.RODS_WOODEN)
                    .input('X', FLItems.MALLET_HEADS.get(metal))
                    .pattern("X", "S")
                    .copyForging()
                    .source(0, 0)
                    .shaped(FLItems.MALLETS.get(metal));
            }
        }
    }

    private void roastedNuts()
    {
        cook(FLFood.ACORNS, FLFood.ROASTED_ACORNS);
        cook(FLFood.CHESTNUTS, FLFood.ROASTED_CHESTNUTS);
        cook(FLFood.PECANS, FLFood.ROASTED_PECANS);
        cook(FLFood.PINE_NUTS, FLFood.ROASTED_PINE_NUTS);
    }

    private void sunflowerSeeds()
    {
        recipe()
            .input(TFCBlocks.PLANTS.get(Plant.SUNFLOWER).asItem())
            .shapeless(itemOf(FLFood.SUNFLOWER_SEEDS), SUNFLOWER_SEED_COUNT);
    }

    private void coconut()
    {
        recipe()
            .inputIsPrimary(TFCTags.Items.TOOLS_CHISEL)
            .input(notRotten(FLItems.COCONUT))
            .damageInputs()
            .copyOldestFood()
            .roundCreationDate()
            .shapeless(FLItems.CRACKED_COCONUT);
        add(nameOf(FLItems.CRACKED_COCONUT_EMPTY), new ItemOnlyBarrelRecipe(
            sized(notRotten(FLItems.CRACKED_COCONUT)),
            copyFood(FLItems.CRACKED_COCONUT_EMPTY),
            new FluidStack(fluidOf(ExtraFluid.COCONUT_WATER), COCONUT_WATER_AMOUNT),
            Holder.direct(SoundEvents.BREWING_STAND_BREW)
        ));
        recipe()
            .inputIsPrimary(TFCTags.Items.TOOLS_CHISEL)
            .input(notRotten(FLItems.CRACKED_COCONUT_EMPTY))
            .damageInputs()
            .copyOldestFood()
            .roundCreationDate()
            .shapeless(itemOf(FLFood.SHREDDED_COCONUT), SHREDDED_COCONUT_COUNT);
    }

    private void trailMix()
    {
        recipe()
            .input(notRotten(FLTags.Items.ROASTED_NUTS))
            .input(notRotten(FLTags.Items.ROASTED_NUTS))
            .input(notRotten(TFCTags.Items.FRUITS))
            .input(notRotten(TFCTags.Items.FRUITS))
            .shapeless(itemOf(FLFood.TRAIL_MIX), TRAIL_MIX_COUNT);
    }

    private void cook(FLFood input, FLFood output)
    {
        add(nameOf(itemOf(output)), new OvenRecipe(
            notRotten(itemOf(input)),
            ItemStackProvider.of(itemOf(output)),
            NUT_ROAST_TEMPERATURE,
            NUT_ROAST_TIME
        ));
    }

    private void fakeClayKnappingType()
    {
        FLHelpers.fakeDataManager(KnappingType.MANAGER, Map.of("clay", new KnappingType(
            new SizedIngredient(Ingredient.of(TFCTags.Items.CLAY_KNAPPING), 5),
            5,
            TFCSounds.KNAP_CLAY.holder(),
            true,
            true,
            false,
            new ItemStack(Items.CLAY_BALL)
        )));
    }

    private DataGenerationHelpers.Builder recipe()
    {
        return new DataGenerationHelpers.Builder((name, r) -> {
            if (name != null) add(name, r);
            else add(r);
        });
    }
}
