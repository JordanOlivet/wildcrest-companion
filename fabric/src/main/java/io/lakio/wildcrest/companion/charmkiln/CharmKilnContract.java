package io.lakio.wildcrest.companion.charmkiln;

import java.util.List;

/**
 * What the patches of Charm's kiln rely on, read from Charm 7.0.42-forked (ADR-013). Charm adds {@code KILN} to the
 * game's recipe book types from a list its features fill as they start, and the game reads that list once, when the
 * enum loads. A mod that starts before Charm and names the enum (Aether does) loads it while the list is empty.
 * {@link CharmKilnShape} checks the members named here before a mixin applies, and
 * {@code CharmKilnJarTest} holds them and the two names against the jar. Nothing checks the names' order nor the result
 * slot: read them again when Charm changes.
 */
public final class CharmKilnContract {

    public static final String MOD_ID = "charm";

    public static final String REGISTRY = "svenhjol.charm.charmony.common.CommonRegistry";

    /** The list Charm's mixin on the enum adds its values from. */
    public static final String TYPE_NAMES = "recipeBookTypeEnums()Ljava/util/List;";

    public static final String MENU = "svenhjol.charm.feature.kilns.common.Menu";

    public static final String FEATURE_FIELD = "KILNS";

    public static final String FEATURE_DESCRIPTOR = "Lsvenhjol/charm/feature/kilns/Kilns;";

    /** The menu's {@code clicked}, by its intermediary name. */
    public static final String CLICKED = "method_7593(IILnet/minecraft/class_1713;Lnet/minecraft/class_1657;)V";

    public static final String FEATURE = "svenhjol/charm/feature/kilns/Kilns";

    /** The feature's field the patch reads. */
    public static final String ADVANCEMENTS_FIELD = "advancements";

    public static final String ADVANCEMENTS = "svenhjol/charm/feature/kilns/common/Advancements";

    /** Gives {@code charm:kilns/fired_item}. */
    public static final String FIRED_ITEM = "firedItem(Lnet/minecraft/class_1657;)V";

    /** The value the kiln's menu asks the enum for. */
    public static final String TYPE = "KILN";

    /**
     * The names Charm writes in the list when it starts first, in its order, whatever its configuration turns off; its
     * mixin on the enum upper-cases them. The order counts: the game sends each type's settings in the enum's order.
     */
    public static final List<String> TYPE_NAMES_IN_ORDER = List.of("woodcutter", "kiln");

    /** The kiln's slot of fired items. */
    public static final int RESULT_SLOT = 2;

    private CharmKilnContract() {
    }
}
