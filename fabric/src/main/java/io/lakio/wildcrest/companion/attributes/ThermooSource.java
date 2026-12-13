package io.lakio.wildcrest.companion.attributes;

import com.github.thedeathlycow.thermoo.impl.item.ModifyItemAttributeModifiersImpl;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Thermoo's item attribute callback (ADR-007), through which Frostiful and Scorchful give armour its frost and
 * heat resistance. Run as Thermoo's own mixin runs it: only on an item whose attribute modifiers are not set on
 * the stack itself. Started from no modifier, so only what the callback adds comes back. Loaded only when Thermoo is.
 */
public final class ThermooSource implements ModifierSource {

    @Override
    public String name() {
        return "Thermoo";
    }

    @Override
    public void addTo(ItemStack stack, ModifierSink sink) {
        if (stack.getComponentsPatch().get(DataComponents.ATTRIBUTE_MODIFIERS) != null) {
            return;
        }
        ItemAttributeModifiers added = ModifyItemAttributeModifiersImpl.invoke(stack, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : added.modifiers()) {
            sink.add(entry.attribute(), entry.modifier(), entry.slot());
        }
    }
}
