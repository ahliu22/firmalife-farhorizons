package com.eerussianguy.firmalife.common.items;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.client.overworld.SolarCalculator;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.AxeLoggingHelper;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.Month;

public class MalletItem extends Item
{
    public static final float SUCCESS_CHANCE = 0.3f;
    public static final int FAIL_COOLDOWN_TICKS = 20;
    public static final int SUCCESS_COOLDOWN_TICKS = 70;
    public static final String NOT_RIPE_KEY = "item.firmalife.mallet.not_ripe";
    public static final String FAIL_SLIP_KEY = "item.firmalife.mallet.fail.slip";
    public static final String FAIL_NOT_VALID_KEY = "item.firmalife.mallet.fail.notvalid";

    private final Tier tier;

    public MalletItem(Tier tier, Properties properties)
    {
        super(properties);
        this.tier = tier;
    }

    public Tier getTier()
    {
        return tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        final Player player = context.getPlayer();
        if (player == null)
        {
            return InteractionResult.PASS;
        }
        final Level level = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final BlockState state = level.getBlockState(pos);
        final ItemStack drop = getDrop(state);
        if ((drop.isEmpty() && !isTreePart(state)) || player.getCooldowns().isOnCooldown(this))
        {
            return InteractionResult.PASS;
        }
        if (level.isClientSide)
        {
            return InteractionResult.SUCCESS;
        }
        // Match TFC's tree-felling check: only naturally generated or grown logs have a non-NONE branch direction.
        if (drop.isEmpty() || !AxeLoggingHelper.isLoggingBlock(state))
        {
            player.displayClientMessage(Component.translatable(FAIL_NOT_VALID_KEY), true);
            return InteractionResult.FAIL;
        }
        if (!isHarvestSeason(level, pos))
        {
            player.displayClientMessage(Component.translatable(NOT_RIPE_KEY), true);
            return InteractionResult.FAIL;
        }

        final ItemCooldowns cooldowns = player.getCooldowns();
        final boolean success = level.random.nextFloat() < SUCCESS_CHANCE;
        Helpers.damageItem(context.getItemInHand(), player, context.getHand());
        if (success)
        {
            cooldowns.addCooldown(this, SUCCESS_COOLDOWN_TICKS);
            Helpers.spawnItem(level, pos, drop, 0.5);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
        else
        {
            cooldowns.addCooldown(this, FAIL_COOLDOWN_TICKS);
            level.playSound(null, pos, state.getSoundType(level, pos, player).getHitSound(), SoundSource.PLAYERS, 1.0f, 0.8f);
            player.displayClientMessage(Component.translatable(FAIL_SLIP_KEY), true);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isHarvestSeason(Level level, BlockPos pos)
    {
        final Month month = Calendars.SERVER.getHemispheralCalendarMonthOfYear(SolarCalculator.getInNorthernHemisphere(pos, level));
        return month == Month.SEPTEMBER || month == Month.OCTOBER || month == Month.NOVEMBER;
    }

    private static ItemStack getDrop(BlockState state)
    {
        if (isLog(state, Wood.OAK))
        {
            return new ItemStack(FLItems.FOODS.get(FLFood.ACORNS).asItem());
        }
        if (isLog(state, Wood.CHESTNUT))
        {
            return new ItemStack(FLItems.FOODS.get(FLFood.CHESTNUTS).asItem());
        }
        if (isLog(state, Wood.HICKORY))
        {
            return new ItemStack(FLItems.FOODS.get(FLFood.PECANS).asItem());
        }
        if (isLog(state, Wood.PINE))
        {
            return new ItemStack(FLItems.FOODS.get(FLFood.PINE_NUTS).asItem());
        }
        if (isLog(state, Wood.PALM))
        {
            return new ItemStack(FLItems.COCONUT.asItem());
        }
        return ItemStack.EMPTY;
    }

    private static boolean isTreePart(BlockState state)
    {
        return state.is(BlockTags.LEAVES) || state.is(TFCTags.Blocks.LOGS_THAT_LOG);
    }

    private static boolean isLog(BlockState state, Wood wood)
    {
        return state.is(block(wood, Wood.BlockType.LOG))
            || state.is(block(wood, Wood.BlockType.STRIPPED_LOG))
            || state.is(block(wood, Wood.BlockType.WOOD))
            || state.is(block(wood, Wood.BlockType.STRIPPED_WOOD));
    }

    private static Block block(Wood wood, Wood.BlockType type)
    {
        return TFCBlocks.WOODS.get(wood).get(type).get();
    }
}
