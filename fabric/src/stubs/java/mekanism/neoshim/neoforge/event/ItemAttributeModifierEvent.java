package mekanism.neoshim.neoforge.event;

import mekanism.neoshim.bus.api.Event;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

/**
 * Stub of Mekanism Fabricated 10.7.19's event, posted each time an item's attribute modifiers are gathered
 * (ADR-007): only the calls Wildcrest Companion makes, with their exact signatures. It never reaches the jar: at
 * run time Mekanism's own class answers.
 */
public class ItemAttributeModifierEvent extends Event {

    public ItemStack getItemStack() {
        throw new UnsupportedOperationException("stub");
    }

    public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slots) {
        throw new UnsupportedOperationException("stub");
    }
}
