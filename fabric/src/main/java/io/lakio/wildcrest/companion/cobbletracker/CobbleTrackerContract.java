package io.lakio.wildcrest.companion.cobbletracker;

/**
 * What the patch of CobbleTracker relies on, read from CobbleTracker 1.2.1 (ADR-003). The mixin names these
 * values, and {@code AnnouncementShapeTest} holds them against the mod's jar.
 */
public final class CobbleTrackerContract {

    public static final String MOD_ID = "cobbletracker";

    /** The class that builds every spawn announcement: its chat line, title, subtitle and action bar. */
    public static final String ANNOUNCEMENTS = "com.cobbletracker.mod.announce.AnnouncementService";

    /** The methods that turn a template, its placeholders already filled, into a styled message. */
    public static final String ANNOUNCE = "announce";
    public static final String BUILD_CHAT = "buildChat";

    /**
     * The call that parses the filled template. The descriptor is the one in the mod's jar, intermediary
     * names included: the mixin does not remap it.
     */
    public static final String PARSE_ANY = "Lcom/cobbletracker/mod/text/Msg;parseAny(Ljava/lang/String;)Lnet/minecraft/class_5250;";

    /** Title, subtitle and action bar in {@code announce}; the chat line, whole or around its waypoint, in {@code buildChat}. */
    public static final int PARSE_CALLS = 6;

    /** The mixin's handler name: Mixin keeps it in the name of the method it merges into the patched class. */
    public static final String HANDLER = "wildcrest$translated";

    /** The spawn record both methods take, whose accessors give the species and the biome. */
    public static final String SPAWN_RECORD = "com/cobbletracker/common/tracker/SpawnRecord";

    private CobbleTrackerContract() {
    }
}
