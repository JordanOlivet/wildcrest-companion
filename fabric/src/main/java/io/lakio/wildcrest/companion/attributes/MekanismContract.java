package io.lakio.wildcrest.companion.attributes;

import java.util.List;

/**
 * The names in Mekanism Fabricated 10.7.19 this feature reads (ADR-007), as its jar spells them: intermediary
 * names, since the shape is read from the jar's bytecode.
 */
public final class MekanismContract {

    public static final String MOD_ID = "mekanism_fabric";
    public static final String MIXIN_CONFIG = "mekanism_fabric.mixins.json";
    /** The mixin's name as its configuration lists it, and its class file. */
    public static final String MIXIN_NAME = "ItemStackAttributesMixin";
    public static final String MIXIN_CLASS = "mekanism/fabric/mixin/ItemStackAttributesMixin";

    static final String CALLBACK_INFO = "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
    static final String INJECT = "Lorg/spongepowered/asm/mixin/injection/Inject;";
    static final String EVENT = "mekanism/neoshim/neoforge/event/ItemAttributeModifierEvent";
    static final String EVENT_BUS = "mekanism/neoshim/bus/api/IEventBus";

    /** The two handlers, one per vanilla method that gathers an item's modifiers: by slot group, by slot. */
    static final List<String> HANDLER_DESCRIPTORS = List.of(
            "(Lnet/minecraft/class_9274;Ljava/util/function/BiConsumer;L" + CALLBACK_INFO + ";)V",
            "(Lnet/minecraft/class_1304;Ljava/util/function/BiConsumer;L" + CALLBACK_INFO + ";)V");

    private MekanismContract() {
    }
}
