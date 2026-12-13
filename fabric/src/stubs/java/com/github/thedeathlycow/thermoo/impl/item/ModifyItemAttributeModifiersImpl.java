package com.github.thedeathlycow.thermoo.impl.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Stub of Thermoo 4.8.0's runner of its item attribute callback (ADR-007): the call Thermoo's own mixin makes,
 * with its exact signature. It never reaches the jar: at run time Thermoo's own class answers.
 */
public final class ModifyItemAttributeModifiersImpl {

    private ModifyItemAttributeModifiersImpl() {
    }

    public static ItemAttributeModifiers invoke(ItemStack stack, ItemAttributeModifiers base) {
        throw new UnsupportedOperationException("stub");
    }
}
