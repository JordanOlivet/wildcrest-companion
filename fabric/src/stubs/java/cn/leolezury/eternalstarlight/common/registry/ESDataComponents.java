package cn.leolezury.eternalstarlight.common.registry;

import cn.leolezury.eternalstarlight.common.item.component.Accessory;
import cn.leolezury.eternalstarlight.common.platform.registry.RegistryObject;
import net.minecraft.core.component.DataComponentType;

/**
 * Stub of Eternal Starlight 0.7.0's item components (ADR-007): only the two Wildcrest Companion reads. It never
 * reaches the jar: at run time Eternal Starlight's own class answers. The accessories' component holds a list of
 * item stacks, read as a {@link java.util.List}, as Eternal Starlight's own code reads it.
 */
public final class ESDataComponents {

    public static final RegistryObject<DataComponentType<?>, DataComponentType<Accessory>> ACCESSORY = null;
    public static final RegistryObject<DataComponentType<?>, DataComponentType<?>> ACCESSORIES = null;

    private ESDataComponents() {
    }
}
