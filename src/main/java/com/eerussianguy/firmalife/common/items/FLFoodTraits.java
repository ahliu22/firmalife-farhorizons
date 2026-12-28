package com.eerussianguy.firmalife.common.items;

import java.util.Locale;
import java.util.Set;
import com.eerussianguy.firmalife.config.FLConfig;
import com.google.common.collect.ImmutableSet;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.component.food.FoodTrait;
import net.dries007.tfc.common.component.food.FoodTraits;

import static com.eerussianguy.firmalife.FirmaLife.*;

public class FLFoodTraits
{
    public enum Default
    {
        DRIED(0.5f),
        FRESH(1.1f),
        AGED(0.9f),
        VINTAGE(0.6f),
        OVEN_BAKED(0.9f),
        SMOKED(0.7f),
        RANCID_SMOKED(2.0f),
        CELLAR(0.5f),
        SHELVED(0.4f),
        HUNG(0.4f),
        FERMENTED(0.25f),
        BEE_POLLINATED(0.8f),
        ;

        private final float mod;
        private final String name;

        Default(float mod)
        {
            this.mod = mod;
            this.name = name().toLowerCase(Locale.ROOT);
        }

        public String getName()
        {
            return name;
        }

        public String getCapitalizedName()
        {
            return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
        }

        public float getMod()
        {
            return mod;
        }
    }

    // Need to use our own DR to have the correct namespace on traits
    public static final DeferredRegister<FoodTrait> TRAITS = DeferredRegister.create(FoodTraits.KEY, MOD_ID);

    public static final DeferredHolder<FoodTrait, FoodTrait> DRIED = register(Default.DRIED);
    public static final DeferredHolder<FoodTrait, FoodTrait> FRESH = register(Default.FRESH);
    public static final DeferredHolder<FoodTrait, FoodTrait> AGED = register(Default.AGED);
    public static final DeferredHolder<FoodTrait, FoodTrait> VINTAGE = register(Default.VINTAGE);
    public static final DeferredHolder<FoodTrait, FoodTrait> OVEN_BAKED = register(Default.OVEN_BAKED);
    public static final DeferredHolder<FoodTrait, FoodTrait> SMOKED = register(Default.SMOKED);
    public static final DeferredHolder<FoodTrait, FoodTrait> RANCID_SMOKED = register(Default.RANCID_SMOKED);
    public static final DeferredHolder<FoodTrait, FoodTrait> CELLAR = register(Default.CELLAR);
    public static final DeferredHolder<FoodTrait, FoodTrait> SHELVED = register(Default.SHELVED);
    public static final DeferredHolder<FoodTrait, FoodTrait> SHELVED_2 = register("shelved_2", Default.SHELVED);
    public static final DeferredHolder<FoodTrait, FoodTrait> SHELVED_3 = register("shelved_3", Default.SHELVED);
    public static final DeferredHolder<FoodTrait, FoodTrait> HUNG = register(Default.HUNG);
    public static final DeferredHolder<FoodTrait, FoodTrait> HUNG_2 = register("hung_2", Default.HUNG);
    public static final DeferredHolder<FoodTrait, FoodTrait> HUNG_3 = register("hung_3", Default.HUNG);
    public static final DeferredHolder<FoodTrait, FoodTrait> FERMENTED = register(Default.FERMENTED);
    public static final DeferredHolder<FoodTrait, FoodTrait> BEE_POLLINATED = register(Default.BEE_POLLINATED);
    public static final DeferredHolder<FoodTrait, FoodTrait> DIRT_GROWN = register("dirt_grown", 0.9);
    public static final DeferredHolder<FoodTrait, FoodTrait> GRAVEL_GROWN = register("gravel_grown", 0.8);
    public static final DeferredHolder<FoodTrait, FoodTrait> SLOPE_GROWN = register("slope_grown", 0.8);

    private static DeferredHolder<FoodTrait, FoodTrait> register(FLFoodTraits.Default trait)
    {
        return register(trait.name.toLowerCase(Locale.ROOT), trait);
    }

    private static DeferredHolder<FoodTrait, FoodTrait> register(String name, FLFoodTraits.Default configTrait)
    {
        return TRAITS.register(name, () -> new FoodTrait(FLConfig.SERVER.foodTraits.get(configTrait), MOD_ID + ".tooltip.food_trait." + name));
    }

    private static DeferredHolder<FoodTrait, FoodTrait> register(String name, double decayModifier)
    {
        return TRAITS.register(name, () -> new FoodTrait(() -> decayModifier, MOD_ID + ".tooltip.food_trait." + name));
    }

}
