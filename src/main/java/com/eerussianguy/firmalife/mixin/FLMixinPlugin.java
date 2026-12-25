package com.eerussianguy.firmalife.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import com.google.common.collect.ImmutableMap;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Conditionally applies compatibility mixins only when the target mod is present.
 */
public class FLMixinPlugin implements IMixinConfigPlugin
{
    public static final Supplier<Boolean> TRUE = () -> true;

    public static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
        "com.eerussianguy.firmalife.mixin.ItemBarrelBlockEntityMixin", () -> LoadingModList.get().getModFileById("tfc_wooden_item_barrels") != null
    );

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        return CONDITIONS.getOrDefault(mixinClassName, TRUE).get();
    }

    // No-ops
    @Override
    public void onLoad(String mixinPackage)
    {
    }

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
    {
    }

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {
    }
}
