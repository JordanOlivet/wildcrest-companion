package draylar.tiered.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Stub of TieredZ 1.3.7's item helpers (ADR-007): only the call Wildcrest Companion makes, with its exact
 * signature. It never reaches the jar: at run time TieredZ's own class answers.
 */
public final class ModifierUtils {

    private ModifierUtils() {
    }

    public static ResourceLocation getAttributeId(ItemStack stack) {
        throw new UnsupportedOperationException("stub");
    }
}
