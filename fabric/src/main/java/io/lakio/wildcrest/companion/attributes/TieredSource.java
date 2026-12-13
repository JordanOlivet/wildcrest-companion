package io.lakio.wildcrest.companion.attributes;

import draylar.tiered.Tiered;
import draylar.tiered.api.AttributeTemplate;
import draylar.tiered.api.ModifierUtils;
import draylar.tiered.api.PotentialAttribute;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ItemStack;

/**
 * TieredZ's tier modifiers (ADR-007): the tier named by the item's component, each of its attributes in each slot
 * {@link TierSlots} gives, the modifier made by TieredZ itself, so its id and amount stay TieredZ's. Loaded only
 * when TieredZ is.
 */
public final class TieredSource implements ModifierSource {

    @Override
    public String name() {
        return "TieredZ";
    }

    @Override
    public void addTo(ItemStack stack, ModifierSink sink) {
        if (stack.get(Tiered.TIER) == null) {
            return;
        }
        PotentialAttribute tier = Tiered.ATTRIBUTE_DATA_LOADER.getItemAttributes().get(ModifierUtils.getAttributeId(stack));
        if (tier == null) {
            return;
        }
        for (AttributeTemplate attribute : tier.getAttributes()) {
            for (EquipmentSlot slot : TierSlots.acting(attribute.getRequiredEquipmentSlots(), attribute.getOptionalEquipmentSlots(),
                    candidate -> Tiered.isPreferredEquipmentSlot(stack, candidate))) {
                attribute.applyModifiers(slot, (type, modifier) -> sink.add(type, modifier, EquipmentSlotGroup.bySlot(slot)));
            }
        }
    }
}
