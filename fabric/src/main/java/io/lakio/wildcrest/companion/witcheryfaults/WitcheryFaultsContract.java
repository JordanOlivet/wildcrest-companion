package io.lakio.wildcrest.companion.witcheryfaults;

/**
 * What the patches of Witchery's faults rely on, read from Witchery 0.3.7 for Fabric (ADR-017). The names and
 * descriptors are the jar's, intermediary names included: the mixins do not remap them. {@link WitcheryFaultsShape}
 * checks them before a mixin applies, and {@code WitcheryFaultsJarTest} holds them against the jar.
 */
public final class WitcheryFaultsContract {

    public static final String MOD_ID = "witchery";

    public static final String MANDRAKE = "dev.sterner.witchery.block.MandrakeCropBlock";

    /** The crop's {@code randomTick}. */
    public static final String RANDOM_TICK =
            "method_9514(Lnet/minecraft/class_2680;Lnet/minecraft/class_3218;Lnet/minecraft/class_2338;Lnet/minecraft/class_5819;)V";

    /** {@code getDayTime}: the ticks since the world began, not the hour. */
    public static final String GET_DAY_TIME = "Lnet/minecraft/class_3218;method_8532()J";

    /** Once for the day, once for the night. */
    public static final int DAY_TIME_READS = 2;

    public static final String BROOM = "dev.sterner.witchery.entity.BroomEntity";

    /** Witchery's own rule that keeps a crouching rider on the broom: nothing in the Fabric jar calls it. */
    public static final String RIDER_LOGIC = "dev.sterner.witchery.mixin_logic.PlayerMixinLogic";

    public static final String WANTS_STOP_RIDING = "wantsStopRiding(ZLnet/minecraft/class_1657;)Z";

    public static final String KEYS = "dev.sterner.witchery.registry.WitcheryKeyMappings";

    public static final String DISMOUNT_KEY = "getBROOM_DISMOUNT_KEYMAPPING()Lnet/minecraft/class_304;";

    /** The one instance of a Kotlin object. */
    public static final String INSTANCE = "INSTANCE";

    public static final String POPPETS = "dev.sterner.witchery.handler.poppet.PoppetHandler";

    /** Finds a player's poppet of a kind and wears it down; null when there is none, and nothing is saved. */
    public static final String WEAR_POPPET = "findAndHurtPoppet(Lnet/minecraft/class_1309;"
            + "Ldev/sterner/witchery/handler/poppet/PoppetType;Lnet/minecraft/class_1282;I)Lnet/minecraft/class_1799;";

    public static final String ACCESSORIES = "dev.sterner.witchery.handler.AccessoryHandler";

    /** Finds a worn poppet, takes it off the player and gives a copy, which the caller wears down or only looks at. */
    public static final String CHECK_POPPET = "checkPoppet(Lnet/minecraft/class_1309;Lnet/minecraft/class_1792;)Lkotlin/Pair;";

    /** {@code ItemStack.copy}. */
    public static final String COPY = "Lnet/minecraft/class_1799;method_7972()Lnet/minecraft/class_1799;";

    /** {@code ItemStack.shrink}. */
    public static final String SHRINK = "Lnet/minecraft/class_1799;method_7934(I)V";

    public static final String ARMOR_POPPET = "dev.sterner.witchery.poppet.ArmorProtectionPoppet";

    /** What a cursed armor poppet does on a save: it damages one of its owner's items, drawn among those equipped. */
    public static final String CORRUPTED_SAVE = "onCorruptedActivate(Lnet/minecraft/class_1309;Lnet/minecraft/class_1282;)Z";

    /** {@code ItemStack.isEmpty}, asked of each slot to leave it out of the draw. */
    public static final String IS_EMPTY = "Lnet/minecraft/class_1799;method_7960()Z";

    /** {@code ItemStack.getDescriptionId}, for the message to the player, asked once the item is damaged: a broken one is air. */
    public static final String ITEM_NAME = "Lnet/minecraft/class_1799;method_7922()Ljava/lang/String;";

    /** {@code ItemStack.hurtAndBreak} for an equipped item: the game stops when it breaks in no slot. */
    public static final String HURT_EQUIPPED = "Lnet/minecraft/class_1799;method_7970(ILnet/minecraft/class_1309;Lnet/minecraft/class_1304;)V";

    public static final String VAMPIRIC_POPPET = "dev.sterner.witchery.poppet.VampiricPoppet";

    /** Hurts who the poppet is bound to, then wears the poppet down: it is found again for that second blow. */
    public static final String SHARE_DAMAGE = "handleDamage(Lnet/minecraft/class_1309;Lnet/minecraft/class_1282;F)F";

    public static final String VAMPIRE_LEVELS = "dev.sterner.witchery.handler.vampire.VampireLeveling";

    public static final String REQUIREMENT = "dev.sterner.witchery.handler.vampire.VampireLeveling$Requirement";

    public static final String NEW_REQUIREMENT = "<init>(Lnet/minecraft/class_2960;Ljava/lang/Integer;Ljava/lang/Integer;"
            + "Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;)V";

    public static final String STATIC_INITIALIZER = "<clinit>()V";

    /** Makes the table of what each level asks for, its only call in the class's initializer. */
    public static final String MAP_OF = "Lkotlin/collections/MapsKt;mapOf([Lkotlin/Pair;)Ljava/util/Map;";

    /** The level the table forgets: a vampire there has no quest, so its villagers are never counted. */
    public static final int FORGOTTEN_LEVEL = 2;

    /** The torn page of the forgotten level: each other level N asks for page N - 1. */
    public static final String FORGOTTEN_PAGE = "vampire/1";

    private WitcheryFaultsContract() {
    }
}
