package io.lakio.wildcrest.companion.attributes;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** Where a source puts the modifiers it gives back: Mekanism's event in the game, a list in the tests. */
@FunctionalInterface
public interface ModifierSink {

    void add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slots);
}
