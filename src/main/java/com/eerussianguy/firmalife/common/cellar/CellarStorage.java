package com.eerussianguy.firmalife.common.cellar;

import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;

/**
 * Implemented by block entities which store food and should receive the cellar food trait while inside a valid cellar.
 */
public interface CellarStorage
{
    boolean isCellarValid();

    /**
     * Marks this storage as inside (or outside) a valid cellar and updates the traits of all stored food.
     */
    void setCellarValid(boolean valid);

    /**
     * Passes every stored stack (including overflow storage) to {@code consumer}. The stacks are live instances.
     */
    void forEachCellarStack(Consumer<ItemStack> consumer);
}
