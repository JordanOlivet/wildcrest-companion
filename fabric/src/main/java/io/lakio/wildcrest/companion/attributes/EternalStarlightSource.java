package io.lakio.wildcrest.companion.attributes;

import cn.leolezury.eternalstarlight.common.item.component.Accessory;
import cn.leolezury.eternalstarlight.common.registry.ESDataComponents;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Eternal Starlight's accessories (ADR-007): the modifiers of each accessory stack attached to the item, as Eternal
 * Starlight's own mixin adds them. Loaded only when Eternal Starlight is.
 */
public final class EternalStarlightSource implements ModifierSource {

    @Override
    public String name() {
        return "Eternal Starlight";
    }

    @Override
    public void addTo(ItemStack stack, ModifierSink sink) {
        if (!(stack.get(ESDataComponents.ACCESSORIES.get()) instanceof List<?> accessories)) {
            return;
        }
        DataComponentType<Accessory> accessoryType = ESDataComponents.ACCESSORY.get();
        for (Object attached : accessories) {
            if (!(attached instanceof ItemStack accessoryStack)) {
                continue;
            }
            Accessory accessory = accessoryStack.get(accessoryType);
            if (accessory == null) {
                continue;
            }
            for (ItemAttributeModifiers.Entry entry : accessory.attributeModifiers().modifiers()) {
                sink.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
    }
}
