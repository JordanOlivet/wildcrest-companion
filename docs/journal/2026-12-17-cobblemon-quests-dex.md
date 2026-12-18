# R-8: Cobblemon Quests 1.2.0 with Cobblemon 1.8

## Plan

- Goal: the server no longer stops at the first Pokédex change when Cobblemon Quests 1.2.0 runs with Cobblemon 1.8.4, and Cobblemon Quests' tasks count again (Wildcrest's "Ten new friends").
- Approach: a patch that applies where it fits, as ADR-006 does: two mixins redirect each read of a renamed state to its new name, behind a plugin that checks Cobblemon's states and the patched methods' reads first (ADR-009).
- Test level: unit (the shape check on built classes, the compiled mixins against the contract, the contract against the pack's jars); end-to-end in Wildcrest's bench (a Pokémon given and one caught, the quest's progress read from the save).
- Risk: a mixin into another mod's internals; the user chose it over disabling Cobblemon Quests ("go companion", 2026-12-17).

## Found

- In Wildcrest's bench of 2026-12-17, the user chose a starter and the integrated server stopped: `java.lang.NoSuchFieldError: Class com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress does not have member field '... CAUGHT'`, at `CobblemonQuestsEventHandler.pokeDexChanged`, reached from `CobblemonStarterHandler.chooseStarter` through `PokedexManager.obtain`.
- `javap` of Cobblemon 1.8.4's `PokedexEntryProgress`: `UNREGISTERED`, `SEEN`, `OWNED`. Cobblemon Quests 1.2.0's `gradle.properties` (branch `1.2.1-(1.21.1)` of its repository too) builds against Cobblemon 1.7.1, whose states were `ENCOUNTERED` and `CAUGHT`.
- No newer Cobblemon Quests: 1.2.0 (2025-11-24) is the latest on CurseForge and on Modrinth; its repository's last commit, on the unreleased `1.2.1-(1.21.1)` branch (2025-12-07), still names Cobblemon 1.7.1.
- A scan of every member Cobblemon Quests 1.2.0 names in Cobblemon (110) against the 1.8.4 jar: only `CAUGHT` and `ENCOUNTERED` are missing (the scan's other lines were members it did not follow up the hierarchy: inherited from Java or Minecraft classes, or default methods of Cobblemon's own `Observable` interface; the review's scan of every class named found them all). In FTB Quests 2101.1.39, FTB Library 2101.1.40 and FTB Teams 2101.1.9 (40 members): none missing (three static icon methods the scan's parser missed exist with the same descriptors, checked with `javap`).
- The reads: `CobblemonQuestsEventHandler.pokeDexChanged` reads `CAUGHT` once and `ENCOUNTERED` twice; `CobblemonTask.increaseHaveRegistered` reads `CAUGHT` once. No other class names either state, as a field or a string.
- Wildcrest's bench gives a random kit: its copy sets Starter Kit's `randomizeMultipleKitsToggle` (the pack's `tools/bench/launch.py`), which is why the user got no kit chooser in that run.

## Done

- `cobblemonquests/`: `CobblemonQuestsContract` (the two methods and their reads, the renames), `DexShape` (Cobblemon's states carry the 1.8 names and not the 1.7 ones; each method reads each old state as many times as the mixin replaces), `CobblemonQuestsMixinPlugin` (applies each mixin only where both fit, warns otherwise, logs `patched Cobblemon Quests <version>: <class> reads Cobblemon 1.8's Pokédex states`).
- `CobblemonQuestsDexEventMixin` and `CobblemonQuestsTaskMixin`: a `@Redirect` per renamed read, `require` and `allow` set to the count. A stub of `PokedexEntryProgress` with the 1.8.4 names.
- `fabric.mod.json`: the new mixin configuration, and Cobblemon Quests as an optional store relation. Version 0.3.1. ADR-009.

## Verified

- Unit: `WILDCREST_MODS_DIR=<instance>\mods .\gradlew.bat test`, 107 tests, 0 failures, 0 skipped (`DexJarShapeTest` ran against Cobblemon 1.8.4 and Cobblemon Quests 1.2.0). `uv run tools/check.py`: 6 steps passed.
- Each new test seen failing, one planted bug at a time (11 plants, then 3 more after the review, the files restored and the suite green each time): a write counted as a read (`aWriteIsNotARead`); too many reads accepted (`eachCountThatDiffersIsNamed`); any static field taken for a state (`aStaticFieldThatIsNotAStateDoesNotCount`); the 1.7 names not checked (`cobblemon17StatesDoNotFit`); a missing method accepted (`aMissingMethodDoesNotFit`); the listener's count wrong in the contract (`thePacksCobblemonQuestsFits`, `theListenerAsReadFits`, `theRedirectsReplaceEveryReadTheContractCounts`); a new name wrong (`thePacksCobblemonHasThe18States`, `cobblemon18StatesFit`, `eachRedirectGivesTheNewNameOfTheStateItReplaces`); a redirect giving the wrong state; a redirect replacing one read of two; the store relation left out (`StoreRelationsTest`); a mixin left out of its configuration (`MixinsAreListedTest`); after the review, a static handler, a redirect on a write and a mixin left to remapping (`eachRedirectReplacesAStaticReadInAnUnmappedInstanceMethod`).
- Wildcrest's bench, 2026-12-17, the pack's committed state with the 0.3.1 jar in place of 0.3.0: the log says `patched Cobblemon Quests 1.2.0: CobblemonQuestsEventHandler reads Cobblemon 1.8's Pokédex states` and the same for `CobblemonTask`. `/pokegive Bench bulbasaur`, the starter's path that stopped the server: `[CHAT] Gave Bulbasaur to Bench`, the game goes on. A Pidgey caught with a master ball: `[CHAT] You've discovered a new Pokémon: Pidgey`, `[CHAT] Bench has made the advancement [A New Friend!]`, and after the game closed the team's save holds `7EE6D66D05167625: 1L`, the task of "Ten new friends". No crash report after the one of 00:53.

## Not verified

- A starter chosen through Cobblemon's own screen: the bench gave a Pokémon by command, which reaches the same `PokedexManager.obtain` the crash went through.
- The other Cobblemon Quests actions (battles, evolutions, scans): the pack's quests use only `catch`, and the patched reads are all in the Pokédex paths.
- A dedicated server.
- The info line a Cobblemon before 1.8 gets: the plugin needs Fabric Loader and Mixin's service, which no unit test has, and the pack runs Cobblemon 1.8.4.

## Review

An agent without this session's context reviewed the diff (deep: a mixin into another mod). No blocking defect; it checked the four reads against the jar, the mixin semantics, and that the plugin's read of Cobblemon's enum defines no class. Fixed: the listing's environment and dependency fields named neither Cobblemon Quests nor Starter Kit; a Cobblemon 1.7 now gets an info line instead of a warning that blamed Cobblemon Quests; the mixin test also holds each redirect's opcode, the handler's instance form and `remap = false`; this journal's account of the scan; `STATUS.md` says 0.3.1 is not released. Left: the listing's CobbleTracker project id predates this change and is another mod's public id.

## Release

- The user played the branch's jar in Wildcrest's bench before the merge: a starter chosen through Cobblemon's own screen, no crash, and "Ten new friends" counted a catch once its two quests before were done (2026-12-18). That closes the starter screen of "Not verified".
- Merged by the user as PR 10 (2026-12-18). The user's word for the release: "c'est merge, fais la release 0.3.1". The changelog the workflow builds from the commits since `v0.3.0` lists two fixes, both of code new in 0.3.1.
- Tag `v0.3.1` on `a93cf91`, pushed at 01:25. The release run 50192189259: settings (`CURSEFORGE_ID and CURSEFORGE_TOKEN are set`), build, `Publish Fabric` (`Successfully published the assets to CurseForge`) and `GitHub Release` (`prerelease: false`) all succeeded; the release holds `wildcrest_companion-1.21.1-0.3.1.jar`.
