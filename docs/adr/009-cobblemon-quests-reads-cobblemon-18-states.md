# ADR-009: Cobblemon Quests 1.2.0 reads Cobblemon 1.8's Pokédex states, a patch that applies where it fits

Date: 2026-12-17. Status: active.

## Context

Wildcrest ships Cobblemon 1.8.4 and Cobblemon Quests 1.2.0, the quest tasks of its Cobblemon chapter (catch, defeat, evolve and the others). Cobblemon Quests 1.2.0 is built against Cobblemon 1.7.1; it is its latest release on CurseForge and on Modrinth, and its repository has no work for Cobblemon 1.8 (2026-12-17).

Cobblemon 1.8 renamed two of its Pokédex progress states: `PokedexEntryProgress` holds `UNREGISTERED`, `SEEN` and `OWNED` in 1.8.4, where 1.7 had `ENCOUNTERED` and `CAUGHT`. Cobblemon Quests reads the old names in two methods: its Pokédex listener, `CobblemonQuestsEventHandler.pokeDexChanged`, reads `CAUGHT` once and `ENCOUNTERED` twice, and a task's `CobblemonTask.increaseHaveRegistered` reads `CAUGHT` once. The read of a missing field throws `NoSuchFieldError` on the server thread: in Wildcrest's bench of 2026-12-17, the server stopped as the player chose a starter, the first Pokédex change of a game.

A scan of every Cobblemon member Cobblemon Quests 1.2.0 names (110) against the Cobblemon 1.8.4 jar found these two fields and nothing else missing; a scan of the FTB Quests, FTB Library and FTB Teams members it names (40) against the pack's jars found none missing.

## Decision

- Two mixins, `CobblemonQuestsDexEventMixin` and `CobblemonQuestsTaskMixin`, redirect each read of an old state to its new name: `CAUGHT` to `OWNED`, `ENCOUNTERED` to `SEEN`. Each redirect names the exact number of reads it replaces (`require` and `allow`).
- Their mixin configuration has its own plugin, `CobblemonQuestsMixinPlugin`, which applies a mixin only when Cobblemon Quests is loaded, Cobblemon's progress states carry the 1.8 names and not the 1.7 ones, and the patched method reads each old state as many times as the mixin replaces (`DexShape`), as ADR-006 does for Starter Kit. A Cobblemon 1.7 leaves the patch out, since Cobblemon Quests works there as it ships; a Cobblemon Quests that changed leaves it out with a warning. A mixin that applies writes `patched Cobblemon Quests <version>: <class> reads Cobblemon 1.8's Pokédex states` to the log.
- The code names Cobblemon's states through a stub of `PokedexEntryProgress` with the 1.8.4 names (ADR-003); the targets are the jars' own descriptors, not remapped. `DexJarShapeTest` holds the contract against the Cobblemon and Cobblemon Quests jars in `WILDCREST_MODS_DIR`.
- `fabric.mod.json` lists Cobblemon Quests as an optional dependency for the store (ADR-005), `cobblemon_quests(optional){curseforge:cobblemon-quests}`.

## Rejected

- Disabling Cobblemon Quests in the pack: the Cobblemon chapter's 27 quests would lose their catch, battle and evolution tasks.
- Waiting for a release of Cobblemon Quests for Cobblemon 1.8: none is announced, and the pack's starter stops the game until then.

## Consequences

- A release of Cobblemon Quests for Cobblemon 1.8 no longer reads the old names: the plugin then leaves the patch out with a warning, and the patch can be removed.
- The scan proves the names link, not that Cobblemon 1.8 still sends the same events in the same cases: a quest's progress is seen in play, not in the tests.
