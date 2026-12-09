package io.lakio.wildcrest.companion.cobbletracker;

/**
 * The translation keys of a spawn's species and biome, from the ids CobbleTracker records, and the name it
 * shows for a biome, kept as the fallback when a key has no translation.
 */
public final class SpawnNames {

    private SpawnNames() {
    }

    /** {@code cobblemon:meowth} gives {@code cobblemon.species.meowth.name}, Cobblemon's key for the species' name. */
    public static String speciesKey(String speciesId) {
        return namespace(speciesId) + ".species." + path(speciesId) + ".name";
    }

    /** {@code minecraft:plains} gives {@code biome.minecraft.plains}, the game's key for the biome's name. */
    public static String biomeKey(String biomeId) {
        return "biome." + namespace(biomeId) + "." + path(biomeId);
    }

    /** The biome's name as CobbleTracker 1.2.1 writes it: the id's path, underscores as spaces, its first letter upper case. */
    public static String biomeFallback(String biomeId) {
        String name = path(biomeId).replace('_', ' ');
        return name.isEmpty() ? "" : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static String namespace(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "minecraft" : id.substring(0, colon);
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
