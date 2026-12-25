package com.eerussianguy.firmalife.mixin;

import com.eerussianguy.firmalife.common.util.GreenhouseClimate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.climate.Climate;

@Mixin(Climate.class)
public abstract class ClimateMixin
{
    @Inject(method = "getInstantTemperature(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;JI)F", at = @At("HEAD"))
    private static void inject$greenhouseInstantTemperatureLong(Level level, BlockPos pos, long calendarTick, int daysInMonth, CallbackInfoReturnable<Float> cir)
    {
        GreenhouseClimate.onTemperatureQuery(level, pos);
    }

    @Inject(method = "getInstantTemperature(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/dries007/tfc/util/calendar/ICalendar;J)F", at = @At("HEAD"))
    private static void inject$greenhouseInstantTemperatureCalendar(Level level, BlockPos pos, ICalendar calendar, long calendarTick, CallbackInfoReturnable<Float> cir)
    {
        GreenhouseClimate.onTemperatureQuery(level, pos);
    }

    @Inject(method = "getInstantTemperature(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/dries007/tfc/util/calendar/ICalendar;)F", at = @At("HEAD"))
    private static void inject$greenhouseInstantTemperatureInstant(Level level, BlockPos pos, ICalendar calendar, CallbackInfoReturnable<Float> cir)
    {
        GreenhouseClimate.onTemperatureQuery(level, pos);
    }

    @Inject(method = "getAverageTemperature(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)F", at = @At("HEAD"))
    private static void inject$greenhouseAverageTemperature(Level level, BlockPos pos, CallbackInfoReturnable<Float> cir)
    {
        GreenhouseClimate.onTemperatureQuery(level, pos);
    }
}
