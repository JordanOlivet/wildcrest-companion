package io.lakio.wildcrest.companion.rarestay;

/**
 * What the patch of Cobblemon's despawn rule relies on, read from Cobblemon 1.8.4 (ADR-015).
 * {@link RareStayShape} checks these values before the mixin applies, and {@code RareStayJarTest} holds them
 * against the jar.
 */
public final class RareStayContract {

    public static final String MOD_ID = "cobblemon";

    /** Cobblemon's one despawn rule: by the creature's age and its distance to the nearest player. */
    public static final String DESPAWNER = "com.cobblemon.mod.common.entity.pokemon.CobblemonAgingDespawner";

    /** The descriptor is the one in the jar, intermediary name included: the mixin does not remap it. */
    public static final String SHOULD_DESPAWN = "shouldDespawn(Lnet/minecraft/class_1297;)Z";

    public static final String POKEMON_ENTITY = "com.cobblemon.mod.common.entity.pokemon.PokemonEntity";

    public static final String GET_POKEMON = "getPokemon()Lcom/cobblemon/mod/common/pokemon/Pokemon;";

    /** The age the despawn rule reads. Cobblemon does not save it: it starts again when the creature is loaded. */
    public static final String GET_TICKS_LIVED = "getTicksLived()I";

    public static final String POKEMON = "com.cobblemon.mod.common.pokemon.Pokemon";

    public static final String IS_WILD = "isWild()Z";

    public static final String GET_SHINY = "getShiny()Z";

    /** Whether the Pokémon has every label given, not one of them. */
    public static final String HAS_LABELS = "hasLabels([Ljava/lang/String;)Z";

    private RareStayContract() {
    }
}
