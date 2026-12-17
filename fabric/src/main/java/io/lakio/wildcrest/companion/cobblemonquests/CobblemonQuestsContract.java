package io.lakio.wildcrest.companion.cobblemonquests;

import java.util.List;
import java.util.Map;

/**
 * What the patch of Cobblemon Quests relies on, read from Cobblemon Quests 1.2.0 and Cobblemon 1.8.4 (ADR-009).
 * Cobblemon Quests 1.2.0 was built against Cobblemon 1.7, whose Pokédex progress states Cobblemon 1.8 renamed:
 * its reads of the old names stop the server at the first Pokédex change. The mixins name these values,
 * {@link DexShape} checks them before the mixins apply, and {@code DexJarShapeTest} holds them against the jars.
 */
public final class CobblemonQuestsContract {

    public static final String MOD_ID = "cobblemon_quests";

    /** Cobblemon's Pokédex progress states, an enum, as the bytecode names its class. */
    public static final String PROGRESS = "com/cobblemon/mod/common/api/pokedex/PokedexEntryProgress";

    /** Each state Cobblemon Quests reads, under its Cobblemon 1.7 name, and its Cobblemon 1.8 name. */
    public static final Map<String, String> RENAMED = Map.of("CAUGHT", "OWNED", "ENCOUNTERED", "SEEN");

    /** Cobblemon 1.7's caught state, as a mixin's target names the field read. */
    public static final String CAUGHT = "L" + PROGRESS + ";CAUGHT:L" + PROGRESS + ";";

    /** Cobblemon 1.7's encountered state, as a mixin's target names the field read. */
    public static final String ENCOUNTERED = "L" + PROGRESS + ";ENCOUNTERED:L" + PROGRESS + ";";

    /** Cobblemon Quests' listener on Cobblemon's events. */
    public static final String EVENT_HANDLER = "winterwolfsv.cobblemon_quests.events.CobblemonQuestsEventHandler";

    /** Turns a Pokédex change into quest progress: reads the caught state once and the encountered state twice. */
    public static final String DEX_CHANGED = "pokeDexChanged(Lcom/cobblemon/mod/common/api/events/pokemon/PokedexDataChangedEvent;)V";

    /** A quest task of Cobblemon Quests. */
    public static final String TASK = "winterwolfsv.cobblemon_quests.tasks.CobblemonTask";

    /** Counts the species a player registered as caught: reads the caught state once. */
    public static final String REGISTERED = "increaseHaveRegistered(Ldev/ftb/mods/ftbquests/quest/TeamData;Lcom/cobblemon/mod/common/api/pokedex/PokedexManager;)V";

    /** One method the patch changes: its class, its selector, and how many reads of each old state it holds. */
    public record Site(String owner, String method, Map<String, Integer> reads) {
    }

    public static final List<Site> SITES = List.of(
            new Site(EVENT_HANDLER, DEX_CHANGED, Map.of("CAUGHT", 1, "ENCOUNTERED", 2)),
            new Site(TASK, REGISTERED, Map.of("CAUGHT", 1)));

    private CobblemonQuestsContract() {
    }
}
