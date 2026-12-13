package draylar.tiered.api;

import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * Stub of TieredZ 1.3.7's attribute of a tier (ADR-007): only the calls Wildcrest Companion makes, with their
 * exact signatures. It never reaches the jar: at run time TieredZ's own class answers.
 */
public class AttributeTemplate {

    public EquipmentSlot[] getRequiredEquipmentSlots() {
        throw new UnsupportedOperationException("stub");
    }

    public EquipmentSlot[] getOptionalEquipmentSlots() {
        throw new UnsupportedOperationException("stub");
    }

    public void applyModifiers(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        throw new UnsupportedOperationException("stub");
    }
}
