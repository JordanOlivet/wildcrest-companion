package io.lakio.wildcrest.companion.mountmodels;

import java.util.Set;

/**
 * What the repair of Cobblemon Journey Mounts' models relies on, read from Cobblemon Journey Mounts 1.7.2,
 * Cobblemon 1.8.4 and Mega Showdown 1.8.4 (ADR-010). {@code MountModelsJarTest} holds {@link #OUTDATED}
 * and the seats against the jars; the names Cobblemon's code asks for, behind {@link #MISNAMED}, were read by hand.
 */
public final class MountModelsContract {

    /** Cobblemon Journey Mounts, as a mod and as the resource pack its files come from. */
    public static final String MOD_ID = "mr_cobblemon_journeymounts";

    /** Cobblemon's loader of models, a client class. */
    public static final String MODEL_LOADER = "com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository";

    /** Lists the model files, then builds a model from each. */
    public static final String REGISTER_MODELS = "registerModels(Lnet/minecraft/class_3300;)V";

    /** The list of the model files in {@link #REGISTER_MODELS}: the game's {@code ResourceManager.listResources}. */
    public static final String LIST_MODELS =
            "Lnet/minecraft/class_3300;method_14488(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;";

    /** The folder of every model below. */
    public static final String FOLDER = "bedrock/pokemon/models/";

    /** Models whose first bone lacks the name Cobblemon's code asks for: the client leaves the world. */
    public static final Set<String> MISNAMED = Set.of(
            "0053_persian/persian_alolan.geo.json",
            "0157_typhlosion/typhlosion_hisuian.geo.json",
            "0571_zoroark/zoroark_hisuian.geo.json");

    /**
     * Models Cobblemon or Mega Showdown has redrawn since the mod copied them: the skin of today lands in the wrong
     * places, and two of them (Talonflame, Mega Pidgeot) also lack bones their poses ask for.
     */
    public static final Set<String> OUTDATED = Set.of(
            "0018_pidgeot/pidgeot.geo.json",
            "0018_pidgeot/pidgeot_mega.geo.json",
            "0024_arbok/arbok.geo.json",
            "0034_nidoking/nidoking.geo.json",
            "0042_golbat/golbat_female.geo.json",
            "0042_golbat/golbat_male.geo.json",
            "0045_vileplume/vileplume_female.geo.json",
            "0045_vileplume/vileplume_male.geo.json",
            "0080_slowbro/slowbro_mega.geo.json",
            "0094_gengar/gengar_mega.geo.json",
            "0099_kingler/kingler.geo.json",
            "0115_kangaskhan/kangaskhan_mega.geo.json",
            "0143_snorlax/snorlax.geo.json",
            "0164_noctowl/noctowl.geo.json",
            "0169_crobat/crobat.geo.json",
            "0222_corsola/corsola.geo.json",
            "0227_skarmory/skarmory.geo.json",
            "0233_porygon2/porygon2.geo.json",
            "0248_tyranitar/tyranitar.geo.json",
            "0254_sceptile/sceptile_mega.geo.json",
            "0257_blaziken/blaziken_mega.geo.json",
            "0260_swampert/swampert_mega.geo.json",
            "0306_aggron/aggron_mega.geo.json",
            "0310_manectric/manectric_mega.geo.json",
            "0334_altaria/altaria_mega.geo.json",
            "0359_absol/absol.geo.json",
            "0359_absol/absol_mega.geo.json",
            "0405_luxray/luxray_female.geo.json",
            "0405_luxray/luxray_male.geo.json",
            "0428_lopunny/lopunny.geo.json",
            "0448_lucario/lucario_mega.geo.json",
            "0476_probopass/probopass.geo.json",
            "0503_samurott/samurott_hisuian.geo.json",
            "0563_cofagrigus/cofagrigus.geo.json",
            "0586_sawsbuck/sawsbuck_autumn.geo.json",
            "0586_sawsbuck/sawsbuck_spring.geo.json",
            "0586_sawsbuck/sawsbuck_summer.geo.json",
            "0586_sawsbuck/sawsbuck_winter.geo.json",
            "0598_ferrothorn/ferrothorn.geo.json",
            "0652_chesnaught/chesnaught.geo.json",
            "0655_delphox/delphox.geo.json",
            "0658_greninja/greninja.geo.json",
            "0663_talonflame/talonflame.geo.json",
            "0689_barbaracle/barbaracle.geo.json",
            "0706_goodra/goodra.geo.json",
            "0706_goodra/goodra_hisuian.geo.json",
            "0730_primarina/primarina.geo.json",
            "0776_turtonator/turtonator.geo.json",
            "0836_boltund/boltund.geo.json",
            "0842_appletun/appletun.geo.json",
            "0934_garganacl/garganacl.geo.json",
            "0950_klawf/klawf.geo.json",
            "1018_archaludon/archaludon.geo.json");

    /** Outdated models whose original comes with seats of its own, placed for the riding data the game uses for them. */
    public static final Set<String> KEEPS_ITS_SEATS = Set.of(
            "0260_swampert/swampert_mega.geo.json",
            "0334_altaria/altaria_mega.geo.json",
            "0706_goodra/goodra_hisuian.geo.json");

    private MountModelsContract() {
    }

    /** Whether the mod's model at this path, within Cobblemon's namespace, is one to repair. */
    static boolean isFaulty(String path) {
        if (!path.startsWith(FOLDER)) {
            return false;
        }
        String file = path.substring(FOLDER.length());
        return MISNAMED.contains(file) || OUTDATED.contains(file);
    }

    static boolean keepsItsSeats(String path) {
        return KEEPS_ITS_SEATS.contains(path.substring(FOLDER.length()));
    }
}
