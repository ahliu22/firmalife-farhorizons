package com.eerussianguy.firmalife.common.recipes;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.eerussianguy.firmalife.common.FLTags;
import com.eerussianguy.firmalife.common.items.FLFood;
import com.eerussianguy.firmalife.common.items.FLItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import net.dries007.tfc.common.items.Food;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.AdvancedShapedRecipe;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;

/**
 * A shaped sandwich recipe that acts as a fallback: it only matches when the breads are either
 * different items or are not used by a dedicated TFC/Firmalife sandwich recipe.
 */
public class FallbackSandwichRecipe extends AdvancedShapedRecipe
{
    public static final MapCodec<FallbackSandwichRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ShapedRecipePattern.MAP_CODEC.forGetter(c -> c.pattern),
        Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(c -> c.showNotification),
        ItemStackProvider.CODEC.fieldOf("result").forGetter(c -> c.result),
        ItemStackProvider.CODEC.optionalFieldOf("remainder").forGetter(c -> c.remainder),
        Codec.INT.optionalFieldOf("input_row", 0).forGetter(c -> c.inputRow),
        Codec.INT.optionalFieldOf("input_column", 0).forGetter(c -> c.inputColumn)
    ).apply(i, FallbackSandwichRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FallbackSandwichRecipe> STREAM_CODEC = StreamCodec.composite(
        ShapedRecipePattern.STREAM_CODEC, c -> c.pattern,
        ByteBufCodecs.BOOL, c -> c.showNotification,
        ItemStackProvider.STREAM_CODEC, c -> c.result,
        ByteBufCodecs.optional(ItemStackProvider.STREAM_CODEC), c -> c.remainder,
        ByteBufCodecs.VAR_INT, c -> c.inputRow,
        ByteBufCodecs.VAR_INT, c -> c.inputColumn,
        FallbackSandwichRecipe::new
    );

    private static volatile Set<Item> specificBreads;

    private final ShapedRecipePattern pattern;
    private final boolean showNotification;
    private final ItemStackProvider result;
    private final Optional<ItemStackProvider> remainder;
    private final int inputRow;
    private final int inputColumn;

    public FallbackSandwichRecipe(ShapedRecipePattern pattern, boolean showNotification, ItemStackProvider result, Optional<ItemStackProvider> remainder, int inputRow, int inputColumn)
    {
        super(pattern, showNotification, result, remainder, inputRow, inputColumn);
        this.pattern = pattern;
        this.showNotification = showNotification;
        this.result = result;
        this.remainder = remainder;
        this.inputRow = inputRow;
        this.inputColumn = inputColumn;
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        if (!super.matches(input, level))
        {
            return false;
        }
        Item bread = null;
        for (int i = 0; i < input.size(); i++)
        {
            final ItemStack stack = input.getItem(i);
            if (stack.is(FLTags.Items.SANDWICH_BREADS))
            {
                if (bread == null)
                {
                    bread = stack.getItem();
                }
                else if (bread != stack.getItem())
                {
                    return true;
                }
            }
        }
        return bread == null || !specificBreads().contains(bread);
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return FLRecipeSerializers.FALLBACK_SANDWICH.get();
    }

    private static Set<Item> specificBreads()
    {
        Set<Item> breads = specificBreads;
        if (breads == null)
        {
            breads = Set.copyOf(List.of(
                TFCItems.FOOD.get(Food.WHEAT_BREAD).get(),
                TFCItems.FOOD.get(Food.RYE_BREAD).get(),
                TFCItems.FOOD.get(Food.BARLEY_BREAD).get(),
                TFCItems.FOOD.get(Food.RICE_BREAD).get(),
                TFCItems.FOOD.get(Food.MAIZE_BREAD).get(),
                TFCItems.FOOD.get(Food.OAT_BREAD).get(),
                FLItems.FOODS.get(FLFood.WHEAT_SLICE).get(),
                FLItems.FOODS.get(FLFood.RYE_SLICE).get(),
                FLItems.FOODS.get(FLFood.BARLEY_SLICE).get(),
                FLItems.FOODS.get(FLFood.RICE_SLICE).get(),
                FLItems.FOODS.get(FLFood.MAIZE_SLICE).get(),
                FLItems.FOODS.get(FLFood.OAT_SLICE).get(),
                FLItems.FOODS.get(FLFood.WHEAT_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.RYE_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.BARLEY_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.RICE_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.MAIZE_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.OAT_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.CHESTNUT_BREAD).get(),
                FLItems.FOODS.get(FLFood.CHESTNUT_FLATBREAD).get(),
                FLItems.FOODS.get(FLFood.CHESTNUT_SLICE).get()
            ));
            specificBreads = breads;
        }
        return breads;
    }
}
