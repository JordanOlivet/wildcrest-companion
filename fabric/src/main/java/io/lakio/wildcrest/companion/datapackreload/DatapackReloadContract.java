package io.lakio.wildcrest.companion.datapackreload;

/**
 * What the patch of WorldWeaver's biome tags relies on, read from WorldWeaver 21.0.13 (ADR-018).
 * {@link DatapackReloadShape} checks these values before the mixin applies, and {@code DatapackReloadJarTest} holds
 * them against the jar.
 */
public final class DatapackReloadContract {

    /** WorldWeaver's own id, which the store knows; the class patched is in its module {@code wover-biome}. */
    public static final String MOD_ID = "wover";

    public static final String BIOME_MANAGER = "org.betterx.wover.biome.impl.BiomeManagerImpl";

    /** Puts WorldWeaver's biomes in their tags, each time the game loads the biome tags. */
    public static final String ON_BOOTSTRAP_TAGS = "onBootstrapTags(Lorg/betterx/wover/tag/api/event/context/TagBootstrapContext;)V";

    static final String BOOTSTRAP_CONTEXT = "org/betterx/wover/core/api/registry/CustomBootstrapContext";

    static final String INVALIDATE = "invalidateContext(Lnet/minecraft/class_5321;)V";

    /** Forgets the biomes' context. The descriptor is the one in the jar, intermediary name included: the mixin does not remap it. */
    public static final String INVALIDATE_CONTEXT = "L" + BOOTSTRAP_CONTEXT + ";" + INVALIDATE;

    private DatapackReloadContract() {
    }
}
