# Bootstrap and R-1: CobbleTracker announcements per player

## Plan (validated by the user, 2026-12-09: "go mixin, premiers commits directement sur main")

- Goal: the Wildcrest pack ships in English and gives a French player everything to play in French. CobbleTracker's spawn announcements are server text no resource pack reaches, and their species and biome names are English strings. The user chose a mod of the pack's own over asking CobbleTracker's author or living with the limit, in a new repository, private, LGPL-3.0, not published on a store for now.
- Approach: a translation token in CobbleTracker's templates and a mixin on the call that parses them (ADR-003). The patch fails loudly at launch, never in silence; the user accepted that over the English fallback first proposed, which tokens in the templates make impossible.
- Test levels: unit tests for the token, the keys and the rebuilt message; a contract test against CobbleTracker's jar when `WILDCREST_MODS_DIR` names it; the end-to-end run in Wildcrest's bench, in English then in French.
- Risks: the mixin depends on CobbleTracker 1.2.1's internal code (closed source); an update can move it. Covered by `breaks` on 1.3.0 and the required injections.

## The contract, read from CobbleTracker 1.2.1 (`cobbletracker-fabric-1.2.1.jar`, the pack's)

- `AnnouncementService.announce(GeneralSettings, NotificationConfig, SpawnRecord, List<ServerPlayer>)` fills the title, subtitle and action bar templates with `sub(String, SpawnRecord, int, int, int)` and parses each with `Msg.parseAny(String)`: three calls. It sends the same parsed components to each recipient.
- `AnnouncementService.buildChat(GeneralSettings, NotificationConfig, SpawnRecord, int, int, int)` parses the chat template the same way, whole or as the two parts around `%waypoint%`: three calls. The `[CobbleTracker]` prefix goes through `Msg.parse`, not wrapped.
- `sub` puts `buildSpeciesName(record, template)` in `%species%`: `record.species()`, Cobblemon's English name, with trait words (Shiny, Boss, Galarian...) in front unless the template already says them; and `pretty(record.biome())` in `%biome%`: the id's path, underscores as spaces, first letter upper case ("Field").
- `SpawnRecord` is a record; `speciesId()` holds `cobblemon:meowth` (from `Species.getResourceIdentifier()`), `biome()` the biome key's id.
- `MiniMsg` parses colors, decorations and gradients into one literal component per run of text (one per character in a gradient), under an empty root.
- Cobblemon 1.8.4 names a species `cobblemon.species.<path>.name` (`cobblemon.species.meowth.name` is "Miaouss" in its `fr_fr`).

## Done

- The repository, on Heatsink's model: Gradle build with a `fabric` subproject, Loom 1.8, Mojang mappings and Parchment, Error Prone, `tools/check.py`, CI on the shared workflow, the ADRs 001 to 003.
- `TranslationToken` (finds `<tr:key[:color][:color]>`), `SpawnNames` (keys and CobbleTracker's biome name), `TranslatedAnnouncement` (parses with a private-use character in the token's place, then puts the translated sentence there with that place's style), `CobbleTrackerAnnouncementMixin` (`@WrapOperation` on the six calls, `require = 6`), `WildcrestCompanion` (loads `AnnouncementService` at launch and logs `patched CobbleTracker <version>`).
- A stub of `SpawnRecord` in the `stubs` source set, on the main compile classpath only.

## Verified

- `.\gradlew.bat test`: 17 tests, 16 passed and `AnnouncementShapeTest` skipped without `WILDCREST_MODS_DIR`; with it set to the pack's mods folder, all of them passed (14 at the first run, before the review's tests).
- Each test seen failing once, by planting a bug and restoring the file (a script in the session's scratchpad): the biome color dropped from the token pattern, the species key without `.name`, the biome fallback not capitalised, the sentence without its place's style, a two-character marker (the gradient test), a wrong color kept, a blank species id still translated, a dropped marker not parsed again, the token not replaced, upper-case keys accepted, a wrong biome key prefix, a template without token copied, and the contract's call count set to 5 (the shape test, against the jar). After the review: the text after the marker dropped, every token replaced instead of the first, the handler renamed (`MixinMatchesContractTest`), the species color copied to the biome (`colorsAreOptional`, not seen failing before).
- The built jar holds no stub class; its classes name Minecraft by intermediary names (`class_5250`, `class_8828`), and the mixin's target keeps the jar's descriptor.

- `uv run tools/check.py`: 6 steps passed; with a 601-line file, two ADRs numbered 003 and a trailing space planted, it failed those three steps.
- In the game (Wildcrest's bench, `--source working` so the new templates and lang files are read, the jar by `--add-mod`): the log says `patched CobbleTracker 1.2.1: its announcements are shown in each player's language`, the launch check included. In French, `/pokespawn meowth galarian` gave `[CobbleTracker] ⚡ Un Miaouss de Galar est apparu dans le biome Champ.`, the sentence purple, the species white, the biome green, the period gray (capture `fr_galar`); `/cobbletracker fakehit` gave `✨ Un Pikachu chromatique est apparu!`. In English: `⚡ A Galarian Miaouss appeared in the Field.` and `✨ A Shiny Pikachu spawned!`. The French species name in the English game comes from `cobblemon-french-1.7.3.zip`, active in the working copy, which puts French into Cobblemon's `en_us`: the pack ships it disabled from now on, the user's decision.

## Review

A reviewer without this session's context read the staged diff, the rules and the CobbleTracker jar. No blocking bug. Fixed:

- `breaks` was `>=1.3.0`, which let 1.2.2 or a 1.3.0 pre-release load unchecked: now `>1.2.1`.
- The launch log came after loading the class, which proves nothing if the mixin is left out of the configuration: the mod now looks for the merged handler (`CobbleTrackerContract.HANDLER`) and stops the game when it is missing; `MixinMatchesContractTest` ties the name to the mixin.
- The fallback when the marker is lost sends the raw token, not an untranslated message: the warning says so.
- A `<tr:` the pattern refuses, or a second token, reached the players raw with no warning; a blank species id or biome fell back silently: each now logs a warning.
- `ruff.toml` cited a missing ADR-004; CLAUDE.md kept a gotcha that does not apply here; ADR-003's consequences now name the English `[CobbleTracker]` prefix and location text, the key without fallback, and the one-token limit.
- Two tests added: text after the marker and the marker node's children keep their place; a second token is left to CobbleTracker.

Left as they are: CI calls the shared workflow at `@main` (as Heatsink does); CLAUDE.md names the pack's CurseForge instance, which is no personal detail.

## Not verified

- The French text with its no-break space before `!` (`✨ Un Pikachu chromatique est apparu !`): written after the French session, not seen in the game.
- A legendary, mythical, ancient, Ultra Beast, boss or starter announcement, and the titles and subtitles (`show-title` is off in the pack): only the Galarian and Shiny chat lines were seen.
