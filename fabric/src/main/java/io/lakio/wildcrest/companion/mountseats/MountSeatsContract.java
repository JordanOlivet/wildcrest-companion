package io.lakio.wildcrest.companion.mountseats;

/**
 * What the patch of Cobblemon's riding seats relies on, read from Cobblemon 1.8.4 (ADR-011). Its
 * {@code RidingProperties} names a seat without a locator {@code seat_<rank>} in its constructor, but Gson, which
 * reads the species files, sets the fields without it: such a seat keeps an empty name, no model has a locator of
 * that name, and the rider stays at the mount's feet. {@link MountSeatsShape} checks these values before the mixin
 * applies, and {@code MountSeatsJarTest} holds them against the jar.
 */
public final class MountSeatsContract {

    public static final String MOD_ID = "cobblemon";

    public static final String RIDING_PROPERTIES = "com.cobblemon.mod.common.api.riding.RidingProperties";

    public static final String SEAT = "com.cobblemon.mod.common.api.riding.Seat";

    /** Reads a seat's name. */
    public static final String GET_LOCATOR = "getLocator()Ljava/lang/String;";

    public static final String CONSTRUCTOR = "<init>(Ljava/util/List;Ljava/util/List;Ljava/util/Map;)V";

    public static final String GET_SEATS = "getSeats()Ljava/util/List;";

    /** What the constructor names an unnamed seat with, before the seat's rank, counted from 1. */
    public static final String NAME_PREFIX = "seat_";

    private MountSeatsContract() {
    }
}
