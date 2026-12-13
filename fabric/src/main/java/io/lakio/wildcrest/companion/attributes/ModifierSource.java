package io.lakio.wildcrest.companion.attributes;

import net.minecraft.world.item.ItemStack;

/** One mod whose attribute modifiers Mekanism Fabricated's cancel skips, and that this mod gives back (ADR-007). */
public interface ModifierSource {

    /** The mod's name, for the log. */
    String name();

    void addTo(ItemStack stack, ModifierSink sink);
}
