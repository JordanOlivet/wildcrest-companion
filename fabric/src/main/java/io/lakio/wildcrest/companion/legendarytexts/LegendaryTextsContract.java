package io.lakio.wildcrest.companion.legendarytexts;

/**
 * What the patch of Legendary Monuments' texts relies on, read from Legendary Monuments 8.2 and Cobblemon 1.8.4
 * (ADR-016). The names are those of the jars, intermediary ones included: the mixins do not remap them.
 */
public final class LegendaryTextsContract {

    public static final String MOD_ID = "legendarymonuments";

    private static final String COMPONENT = "Lnet/minecraft/class_2561;";

    public static final String LITERAL = COMPONENT + "method_43470(Ljava/lang/String;)Lnet/minecraft/class_5250;";

    public static final String TRANSLATABLE = COMPONENT + "method_43469(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/class_5250;";

    private static final String GRAPHICS = "Lnet/minecraft/class_332;";

    public static final String DRAW = GRAPHICS + "method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I";

    public static final String DRAW_CENTERED = GRAPHICS + "method_25300(Lnet/minecraft/class_327;Ljava/lang/String;III)V";

    private static final String FONT = "Lnet/minecraft/class_327;";

    public static final String WIDTH = FONT + "method_1727(Ljava/lang/String;)I";

    public static final String CUT_TO_WIDTH = FONT + "method_27523(Ljava/lang/String;I)Ljava/lang/String;";

    /** Cobblemon's text of a dialogue line computed by a script: Legendary Monuments' trainers speak through it. */
    public static final String DIALOGUE_TEXT = "com.cobblemon.mod.common.api.dialogue.ExpressionLikeDialogueText";

    public static final String DIALOGUE_LINE = "invoke(Lcom/cobblemon/mod/common/api/dialogue/ActiveDialogue;)Lnet/minecraft/class_5250;";

    private LegendaryTextsContract() {
    }
}
