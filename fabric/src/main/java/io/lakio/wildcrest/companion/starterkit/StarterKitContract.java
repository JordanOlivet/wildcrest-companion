package io.lakio.wildcrest.companion.starterkit;

/**
 * What the patch of Starter Kit's kit chooser relies on, read from Starter Kit 8.0 (ADR-006). The mixin names
 * these values, {@link ChooserShape} checks them before the mixin applies, and {@code ChooserJarShapeTest}
 * holds them against the mod's jar. The descriptors are the jar's own, intermediary names included: the
 * mixin does not remap them.
 */
public final class StarterKitContract {

    public static final String MOD_ID = "starterkit";

    /** The kit chooser, drawn on the client from what the server sent. */
    public static final String CHOOSER = "com.natamus.starterkit_common_fabric.inventory.StarterKitInventoryScreen";

    /** Draws the sentence above the chooser, the kit's name and its description. */
    public static final String RENDER_LABELS = "renderLabels(Lnet/minecraft/class_332;II)V";

    /** Makes the arrows and the button that takes the kit. */
    public static final String SETUP_BUTTONS = "setupButtons()V";

    /** The sentence above the chooser, read from the client's config of Starter Kit. */
    public static final String CHOOSE_TEXT = "Lcom/natamus/starterkit_common_fabric/config/ConfigHandler;chooseKitText:Ljava/lang/String;";

    /** Turns the kit's file name, which the server sent, into the name shown. */
    public static final String FORMAT_KIT_NAME = "Lcom/natamus/starterkit_common_fabric/util/Util;formatKitName(Ljava/lang/String;)Ljava/lang/String;";

    /** Reads the kit's description, which the server sent, from the map of descriptions by lowered kit name. */
    public static final String DESCRIPTION_LOOKUP = "Ljava/util/HashMap;get(Ljava/lang/Object;)Ljava/lang/Object;";

    /** The button's text, a constant of the jar. */
    public static final String BUTTON_TEXT = "Choose Starter Kit";

    private StarterKitContract() {
    }
}
