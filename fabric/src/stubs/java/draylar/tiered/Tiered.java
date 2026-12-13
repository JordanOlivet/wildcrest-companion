package draylar.tiered;

import draylar.tiered.api.TierComponent;
import draylar.tiered.data.AttributeDataLoader;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Stub of TieredZ 1.3.7's main class (ADR-007): only the members Wildcrest Companion reads, with their exact
 * signatures. It never reaches the jar: at run time TieredZ's own class answers.
 */
public final class Tiered {

    public static final AttributeDataLoader ATTRIBUTE_DATA_LOADER = null;
    public static final DataComponentType<TierComponent> TIER = null;

    private Tiered() {
    }

    public static boolean isPreferredEquipmentSlot(ItemStack stack, EquipmentSlot slot) {
        throw new UnsupportedOperationException("stub");
    }
}
