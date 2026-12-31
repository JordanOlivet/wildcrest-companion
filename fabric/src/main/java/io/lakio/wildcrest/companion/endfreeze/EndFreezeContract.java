package io.lakio.wildcrest.companion.endfreeze;

import java.util.List;

/**
 * What the patches of the End's freezes rely on, read from Better End 21.0.11 and Cobbleloots 2.5.0-alpha.2 (ADR-014).
 * {@link EndFreezeShape} checks the members named here before a mixin applies, and {@code EndFreezeJarTest} holds them
 * against the jars.
 */
public final class EndFreezeContract {

    public static final String BETTER_END = "betterend";

    public static final String WALL_FEATURE = "org.betterx.betterend.world.features.WallScatterFeature";

    public static final String INVERTED_FEATURE = "org.betterx.betterend.world.features.InvertedScatterFeature";

    public static final String BUILDING_FEATURE = "org.betterx.betterend.world.features.NBTFeature";

    public static final String ISLAND_FEATURE = "org.betterx.betterend.world.features.BiomeIslandFeature";

    public static final String ORE_LAYER_FEATURE = "org.betterx.betterend.world.features.terrain.OreLayerFeature";

    public static final String GLOWSHROOM_FEATURE = "org.betterx.betterend.world.features.trees.MossyGlowshroomFeature";

    /** The features, or their bases, that keep what they place in a field or in shared objects, and that no lock guards. */
    public static final List<String> UNGUARDED_FEATURES = List.of(WALL_FEATURE, INVERTED_FEATURE, BUILDING_FEATURE, ISLAND_FEATURE,
            ORE_LAYER_FEATURE, GLOWSHROOM_FEATURE);

    /** The game's {@code Feature.place}, by its intermediary name. */
    public static final String PLACE = "method_13151(Lnet/minecraft/class_5821;)Z";

    public static final String MOUNTAIN_PIECE = "org.betterx.betterend.world.structures.piece.MountainPiece";

    public static final String LAKE_PIECE = "org.betterx.betterend.world.structures.piece.LakePiece";

    /** The structure pieces, or their bases, that fill a map of heights while several threads place them. */
    public static final List<String> PIECES_WITH_HEIGHTS = List.of(MOUNTAIN_PIECE, LAKE_PIECE);

    public static final String HEIGHTS = "heightmap";

    public static final String COBBLELOOTS = "cobbleloots";

    public static final String FILTERS = "dev.ripio.cobbleloots.data.CobblelootsFilterEvaluator";

    /** Tests the block of a loot ball's spot and the one under it. */
    public static final String BLOCK_FILTER = "checkBlockFilter(Lnet/minecraft/class_3218;Lnet/minecraft/class_2818;Lnet/minecraft/class_2338;"
            + "Ldev/ripio/cobbleloots/data/custom/filter/CobblelootsBlockFilter;)Z";

    /** The game's {@code ServerLevel.getBlockState}, by its intermediary name. */
    public static final String READ_BLOCK = "Lnet/minecraft/class_3218;method_8320(Lnet/minecraft/class_2338;)Lnet/minecraft/class_2680;";

    /** The filter reads the level twice when it has a chunk, once a block, and twice when it has none. */
    public static final int BLOCK_READS = 4;

    private EndFreezeContract() {
    }
}
