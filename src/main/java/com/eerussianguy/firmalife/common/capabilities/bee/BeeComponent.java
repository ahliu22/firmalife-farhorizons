package com.eerussianguy.firmalife.common.capabilities.bee;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.world.Codecs;

public record BeeComponent(
    Map<BeeAbility, Integer> abilities,
    boolean hasQueen,
    BeeSpecies species,
    int age
)
{
    // Decodes abilities by name so that old saves containing removed abilities still load.
    private static final Codec<Map<BeeAbility, Integer>> ABILITY_MAP_CODEC = Codecs.mapListCodec(Codecs.recordPairCodec(Codec.STRING, "ability", Codec.INT, "value"))
        .xmap(BeeComponent::decodeAbilities, BeeComponent::encodeAbilities);

    public static final Codec<BeeComponent> CODEC = RecordCodecBuilder.create(i -> i.group(
        ABILITY_MAP_CODEC.fieldOf("abilities").forGetter(c -> c.abilities),
        Codec.BOOL.fieldOf("has_queen").forGetter(c -> c.hasQueen),
        BeeSpecies.CODEC.fieldOf("species").forGetter(c -> c.species),
        Codec.INT.fieldOf("age").forGetter(c -> c.age)
    ).apply(i, BeeComponent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BeeComponent> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.map(HashMap::new, BeeAbility.STREAM_CODEC, ByteBufCodecs.VAR_INT), c -> c.abilities,
        ByteBufCodecs.BOOL, c -> c.hasQueen,
        BeeSpecies.STREAM_CODEC, c -> c.species,
        ByteBufCodecs.INT, c -> c.age,
        BeeComponent::new
    );

    public static final BeeComponent DEFAULT = new BeeComponent(Map.of(), false, BeeSpecies.WESTERN, 0);
    public static final BeeComponent DEFAULT_QUEEN = new BeeComponent(Map.of(), true, BeeSpecies.WESTERN, 0);

    public static BeeComponent getWildBee(Level level, BlockPos pos)
    {
        final BeeSpecies species = BeeSpecies.choose(Climate.getAverageTemperature(level, pos), Climate.getAverageGroundwater(level, pos), pos, level.random);
        return new BeeComponent(new HashMap<>(species.getDefaults()), true, species, 0).mutate(level.random);
    }

    private static Map<BeeAbility, Integer> decodeAbilities(Map<String, Integer> map)
    {
        final Map<BeeAbility, Integer> abilities = new HashMap<>();
        map.forEach((name, value) -> {
            for (BeeAbility ability : BeeAbility.VALUES)
            {
                if (ability.getSerializedName().equals(name))
                {
                    abilities.put(ability, value);
                    break;
                }
            }
        });
        return abilities;
    }

    private static Map<String, Integer> encodeAbilities(Map<BeeAbility, Integer> map)
    {
        final Map<String, Integer> encoded = new HashMap<>();
        map.forEach((ability, value) -> encoded.put(ability.getSerializedName(), value));
        return encoded;
    }

    public BeeComponent getOlder()
    {
        return withAge(age + 1);
    }

    public BeeComponent withAge(int age)
    {
        return new BeeComponent(Map.copyOf(abilities), hasQueen, species, age);
    }

    public BeeComponent mutate(RandomSource random)
    {
        if (!hasQueen)
            return BeeComponent.DEFAULT;
        final Map<BeeAbility, Integer> map = new HashMap<>();
        final int mutant = getAbility(BeeAbility.MUTANT);
        final float variation = mutant / 2.5f + 2f;
        abilities.forEach((ability, strength) -> {
            final int value = strength + Mth.ceil(Helpers.uniform(random, -variation + 1, variation));
            map.put(ability, Mth.clamp(value, 1, 10));
        });
        return new BeeComponent(map, true, species, 0);
    }

    public BeeComponent withTrait(BeeAbility ability, int value)
    {
        if (!hasQueen)
            return this;
        final Map<BeeAbility, Integer> map = new HashMap<>(abilities);
        map.put(ability, value);
        return new BeeComponent(map, true, species, age);
    }

    public int getAbility(BeeAbility ability)
    {
        return abilities.getOrDefault(ability, 0);
    }

    public void addTooltipInfo(Consumer<Component> tooltip)
    {
        if (hasQueen())
        {
            tooltip.accept(Component.translatable("firmalife.bee.species." + species.getSerializedName()).withStyle(ChatFormatting.BLUE));
            tooltip.accept(Component.translatable("firmalife.bee.abilities").withStyle(ChatFormatting.WHITE));
            for (BeeAbility ability : BeeAbility.VALUES)
            {
                final int amount = getAbility(ability);
                if (amount > 0)
                {
                    tooltip.accept(Component.translatable("firmalife.bee.ability." + ability.getSerializedName(), String.valueOf(amount)).withStyle(ChatFormatting.GRAY));
                }
            }
            tooltip.accept(Component.translatable("firmalife.bee.age", Mth.floor(age / 8f)));
        }
        else
        {
            tooltip.accept(Component.translatable("firmalife.bee.dead").withStyle(ChatFormatting.RED));
        }
    }
}
