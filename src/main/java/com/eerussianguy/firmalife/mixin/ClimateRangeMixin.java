package com.eerussianguy.firmalife.mixin;

import com.eerussianguy.firmalife.common.util.GreenhouseClimate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.dries007.tfc.util.climate.ClimateRange;

@Mixin(ClimateRange.class)
public abstract class ClimateRangeMixin
{
    @Shadow
    public abstract float minTemperature();

    @Shadow
    public abstract float maxTemperature();

    @Shadow
    public abstract float temperatureWiggleRange();

    @Shadow
    public abstract ClimateRange.Result checkHydration(int hydration, boolean allowWiggle);

    @Inject(method = "checkTemperature(FZ)Lnet/dries007/tfc/util/climate/ClimateRange$Result;", at = @At("HEAD"), cancellable = true)
    private void inject$greenhouseCheckTemperature(float temperature, boolean allowWiggle, CallbackInfoReturnable<ClimateRange.Result> cir)
    {
        final int boost = GreenhouseClimate.consumeQueryBoost();
        if (boost > 0)
        {
            cir.setReturnValue(greenhouseCheckTemperature(temperature, allowWiggle, boost));
        }
    }

    @Inject(method = "checkBoth(IFZ)Z", at = @At("HEAD"), cancellable = true)
    private void inject$greenhouseCheckBoth(int hydration, float temperature, boolean allowWiggle, CallbackInfoReturnable<Boolean> cir)
    {
        // Kept until the next temperature query: CropHelpers runs multiple checks (growing + healthy) after two queries
        final int boost = GreenhouseClimate.getQueryBoost();
        if (boost > 0)
        {
            cir.setReturnValue(checkHydration(hydration, allowWiggle) == ClimateRange.Result.VALID && greenhouseCheckTemperature(temperature, allowWiggle, boost) == ClimateRange.Result.VALID);
        }
    }

    @Unique
    private ClimateRange.Result greenhouseCheckTemperature(float temperature, boolean allowWiggle, int boost)
    {
        final float wiggle = allowWiggle ? temperatureWiggleRange() : 0.0F;
        final float min = minTemperature() - boost - wiggle;
        final float max = maxTemperature() + boost + wiggle;
        if (temperature < min)
        {
            return ClimateRange.Result.LOW;
        }
        return temperature > max ? ClimateRange.Result.HIGH : ClimateRange.Result.VALID;
    }
}
