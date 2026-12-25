package com.eerussianguy.firmalife.recipes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.eerussianguy.firmalife.common.FLTags;
import com.eerussianguy.firmalife.common.items.FLFood;
import com.eerussianguy.firmalife.common.recipes.FallbackSandwichRecipe;
import com.eerussianguy.firmalife.common.recipes.OvenRecipe;
import com.eerussianguy.firmalife.common.util.ExtraFluid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.component.food.FoodData;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.QuernRecipe;
import net.dries007.tfc.common.recipes.ingredients.FluidContentIngredient;
import net.dries007.tfc.common.recipes.outputs.DamageCraftingRemainderModifier;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.common.recipes.outputs.MealModifier;
import net.dries007.tfc.util.DataGenerationHelpers;

public interface BakeryRecipes extends Recipes
{
    default void bakeryRecipes()
    {
        quern("chestnut_flour_from_roasted_chestnuts", notRotten(itemOf(FLFood.ROASTED_CHESTNUTS)), copyFood(itemOf(FLFood.CHESTNUT_FLOUR)));

        recipe()
            .input(notRotten(itemOf(FLFood.CHESTNUT_FLOUR)))
            .input(FluidContentIngredient.of(Fluids.WATER, 100))
            .shapeless(itemOf(FLFood.CHESTNUT_FLATBREAD_DOUGH));

        recipe()
            .input(notRotten(itemOf(FLFood.CHESTNUT_FLOUR)))
            .input(FluidContentIngredient.of(fluidOf(ExtraFluid.YEAST_STARTER), 100))
            .input(notRotten(TFCTags.Items.SWEETENERS))
            .shapeless(new ItemStack(itemOf(FLFood.CHESTNUT_DOUGH), 4));

        recipe()
            .input(notRotten(FLTags.Items.FERMENTED_DOUGHS))
            .input(notRotten(TFCTags.Items.FRUITS))
            .shapeless(itemOf(FLFood.FRUIT_BREAD_DOUGH));

        cook(notRotten(itemOf(FLFood.CHESTNUT_DOUGH)), itemOf(FLFood.CHESTNUT_BREAD), 200, 1000);
        cook(notRotten(itemOf(FLFood.FRUIT_BREAD_DOUGH)), itemOf(FLFood.FRUIT_BREAD), 200, 1000);
        cook(notRotten(TFCItems.CROP_SEEDS.get(Crop.MELON)), itemOf(FLFood.ROASTED_MELON_SEEDS), 400, 1000);
        cook(notRotten(itemOf(FLFood.SUNFLOWER_SEEDS)), itemOf(FLFood.ROASTED_SUNFLOWER_SEEDS), 400, 1000);

        sliceBread(FLFood.CHESTNUT_BREAD, FLFood.CHESTNUT_SLICE);
        sliceBread(FLFood.FRUIT_BREAD, FLFood.FRUIT_BREAD_SLICE);

        chestnutSandwiches();
        genericSandwich();
    }

    private void genericSandwich()
    {
        final var meal = new MealModifier(
            FoodData.ofFood(4, 1, 0.5f, 4.5f),
            List.of(
                new MealModifier.MealPortion(
                    Optional.of(Ingredient.of(FLTags.Items.SANDWICH_BREADS)),
                    0.675f,
                    0.5f,
                    0.5f
                ),
                new MealModifier.MealPortion(
                    Optional.empty(),
                    0.8f,
                    0.8f,
                    0.8f
                )
            )
        );
        final Map<String, Ingredient> jamVariants = new LinkedHashMap<>();
        jamVariants.put("jar", notRotten(TFCTags.Items.PRESERVES));
        jamVariants.put("jam", notRotten(TFCTags.Items.JAM));

        for (var jam : jamVariants.entrySet())
        {
            final Map<Character, Ingredient> jamKeys = new LinkedHashMap<>();
            jamKeys.put('K', Ingredient.of(TFCTags.Items.TOOLS_KNIFE));
            jamKeys.put('B', notRotten(FLTags.Items.SANDWICH_BREADS));
            jamKeys.put('J', jam.getValue());
            jamKeys.put('S', notRotten(TFCTags.Items.USABLE_IN_JAM_SANDWICH));
            for (String pattern : List.of("JSS", "SJS", "SSJ", "JS ", "SJ ", " JS", " SJ", "S J", "J S"))
            {
                fallbackSandwich("sandwich_jam_" + jam.getKey() + "_" + pattern.replace(" ", "x").toLowerCase(), pattern, jamKeys, meal);
            }
            final Map<Character, Ingredient> jamOnlyKeys = new LinkedHashMap<>(jamKeys);
            jamOnlyKeys.remove('S');
            for (String pattern : List.of(" J ", "J  ", "  J"))
            {
                fallbackSandwich("sandwich_jam_" + jam.getKey() + "_" + pattern.replace(" ", "x").toLowerCase(), pattern, jamOnlyKeys, meal);
            }
        }
        final Map<Character, Ingredient> normalKeys = new LinkedHashMap<>();
        normalKeys.put('K', Ingredient.of(TFCTags.Items.TOOLS_KNIFE));
        normalKeys.put('B', notRotten(FLTags.Items.SANDWICH_BREADS));
        normalKeys.put('S', notRotten(TFCTags.Items.USABLE_IN_SANDWICH));
        for (String pattern : List.of("SSS", "SS ", " SS", "S S", "S  ", " S ", "  S"))
        {
            fallbackSandwich("sandwich_" + pattern.replace(" ", "x").toLowerCase(), pattern, normalKeys, meal);
        }
    }

    private void fallbackSandwich(String name, String middlePattern, Map<Character, Ingredient> keys, MealModifier meal)
    {
        final ShapedRecipePattern pattern = ShapedRecipePattern.of(keys, List.of("KB ", middlePattern, " B "));
        final ItemStackProvider result = ItemStackProvider.of(new ItemStack(itemOf(FLFood.SANDWICH), 1), List.of(meal));
        final ItemStackProvider remainder = ItemStackProvider.of(ItemStack.EMPTY, List.of(DamageCraftingRemainderModifier.INSTANCE));
        add(name, new FallbackSandwichRecipe(pattern, true, result, Optional.of(remainder), 0, 0));
    }

    private void chestnutSandwiches()
    {
        var meal = new MealModifier(
            FoodData.ofFood(4, 1, 0.5f, 4.5f),
            List.of(
                new MealModifier.MealPortion(
                    Optional.of(Ingredient.of(itemOf(FLFood.CHESTNUT_SLICE), itemOf(FLFood.CHESTNUT_FLATBREAD), itemOf(FLFood.CHESTNUT_BREAD))),
                    0.675f,
                    0.5f,
                    0.5f
                ),
                new MealModifier.MealPortion(
                    Optional.empty(),
                    0.8f,
                    0.8f,
                    0.8f
                )
            )
        );
        Map<String, ItemLike> breadVariants = new LinkedHashMap<>();
        breadVariants.put("flatbread", itemOf(FLFood.CHESTNUT_FLATBREAD));
        breadVariants.put("bread", itemOf(FLFood.CHESTNUT_BREAD));
        breadVariants.put("slice", itemOf(FLFood.CHESTNUT_SLICE));

        Map<String, Ingredient> jamVariants = new LinkedHashMap<>();
        jamVariants.put("jar", notRotten(TFCTags.Items.PRESERVES));
        jamVariants.put("jam", notRotten(TFCTags.Items.JAM));

        for (var bread : breadVariants.entrySet())
        {
            for (String pattern : List.of("JSS", "SJS", "SSJ", "JS ", "SJ ", " JS", " SJ", "S J", "J S"))
            {
                for (var jam : jamVariants.entrySet())
                {
                    jamSandwich(bread.getValue(), jam.getKey(), jam.getValue(), pattern, meal);
                }
            }
            for (String pattern : List.of(" J ", "J  ", "  J"))
            {
                for (var jam : jamVariants.entrySet())
                {
                    jamOnlySandwich(bread.getValue(), jam.getKey(), jam.getValue(), pattern, meal);
                }
            }
            for (String pattern : List.of("SSS", "SS ", " SS", "S S", "S  ", " S ", "  S"))
            {
                recipe(nameOf(itemOf(FLFood.CHESTNUT_SANDWICH)) + "_" + nameOf(bread.getValue()) + "_" + pattern.replace(" ", "x").toLowerCase())
                    .input('K', TFCTags.Items.TOOLS_KNIFE)
                    .input('B', notRotten(bread.getValue()))
                    .input('S', notRotten(TFCTags.Items.USABLE_IN_SANDWICH))
                    .pattern("KB ", pattern, " B ")
                    .damageInputs()
                    .addOutputModifier(meal)
                .shaped(itemOf(FLFood.CHESTNUT_SANDWICH), 1);
            }
        }
    }

    private void jamSandwich(ItemLike bread, String jamName, Ingredient jam, String pattern, MealModifier meal)
    {
        recipe(nameOf(itemOf(FLFood.CHESTNUT_JAM_SANDWICH)) + "_" + nameOf(bread) + "_" + jamName + "_" + pattern.replace(" ", "x").toLowerCase())
            .input('K', TFCTags.Items.TOOLS_KNIFE)
            .input('B', notRotten(bread))
            .input('J', jam)
            .input('S', notRotten(TFCTags.Items.USABLE_IN_JAM_SANDWICH))
            .pattern("KB ", pattern, " B ")
            .damageInputs()
            .addOutputModifier(meal)
                .shaped(itemOf(FLFood.CHESTNUT_JAM_SANDWICH), 1);
    }

    private void jamOnlySandwich(ItemLike bread, String jamName, Ingredient jam, String pattern, MealModifier meal)
    {
        recipe(nameOf(itemOf(FLFood.CHESTNUT_JAM_SANDWICH)) + "_" + nameOf(bread) + "_" + jamName + "_" + pattern.replace(" ", "x").toLowerCase())
            .input('K', TFCTags.Items.TOOLS_KNIFE)
            .input('B', notRotten(bread))
            .input('J', jam)
            .pattern("KB ", pattern, " B ")
            .damageInputs()
            .addOutputModifier(meal)
                .shaped(itemOf(FLFood.CHESTNUT_JAM_SANDWICH), 1);
    }

    private void sliceBread(FLFood bread, FLFood slicedBread)
    {
        recipe()
            .inputIsPrimary(TFCTags.Items.TOOLS_KNIFE)
            .input(notRotten(itemOf(bread)))
            .damageInputs()
            .shapeless(new ItemStack(itemOf(slicedBread), 2));
    }

    private void quern(String name, Ingredient input, ItemStackProvider output)
    {
        add(name, new QuernRecipe(input, output));
    }

    private void cook(Ingredient input, ItemLike output, int temperature, int time)
    {
        add(nameOf(output), new OvenRecipe(input, ItemStackProvider.of(output), temperature, time));
    }

    private DataGenerationHelpers.Builder recipe(String recipeName)
    {
        return new DataGenerationHelpers.Builder((name, r) -> {
            if (name != null) add(name + "_" + recipeName, r);
            else if (recipeName != null) add(recipeName, r);
            else add(r);
        });
    }

    private DataGenerationHelpers.Builder recipe()
    {
        return new DataGenerationHelpers.Builder((name, r) -> {
            if (name != null) add(name, r);
            else add(r);
        });
    }
}
