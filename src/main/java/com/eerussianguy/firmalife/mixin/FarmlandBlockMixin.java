package com.eerussianguy.firmalife.mixin;

import com.eerussianguy.firmalife.common.util.GreenhouseClimate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.dries007.tfc.common.blocks.soil.FarmlandBlock;
import net.dries007.tfc.util.climate.ClimateRange;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin
{
    @ModifyVariable(
        method = "getInstantTemperatureTooltip(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/dries007/tfc/util/climate/ClimateRange;FZLjava/lang/String;)Lnet/minecraft/network/chat/Component;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private static ClimateRange inject$greenhouseRange(ClimateRange validRange, Level level, BlockPos pos, ClimateRange ignoredRange, float temperature, boolean allowWiggle, String translationKey)
    {
        return GreenhouseClimate.widenForTooltip(level, pos, validRange);
    }
}
