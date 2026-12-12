# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

**Wildcrest Companion** (`wildcrest_companion`), the Wildcrest modpack's own mod (ADR-001): the code the pack needs that no resource pack, datapack or config can give, such as CobbleTracker's spawn announcements in each player's language (ADR-003), languages mixed by family of texts (ADR-004) and Starter Kit's kit chooser in each player's language (ADR-006). Minecraft 1.21.1, Fabric, Java 21. License: LGPL-3.0-only, public repository. A tag releases it to its CurseForge project and as a GitHub Release (ADR-005); the pack it is made for is the author's CurseForge instance `Medieval MC [FABRIC] MMC3`.

Read first, in order: `docs/STATUS.md` (where the project stands), `docs/ROADMAP.md` (all the planned work, in order), `docs/adr/README.md` (the index of the ADRs, binding; open the ones the work touches), the plan of the subject in progress in `docs/plans/`.

## Commands

```powershell
uv run tools/check.py                    # the check: file sizes, ADR numbers, white space, roadmap, Python analysis, Java analysis and unit tests (before each commit; CI runs it)
uv run tools/check.py --fix-whitespace   # repair what the white space step reports
uv run tools/check.py --update-baseline  # after a file listed in ratchet-baseline.txt shrank
.\gradlew.bat build --no-daemon          # the jar: fabric\build\libs\wildcrest_companion-1.21.1-<version>.jar
.\gradlew.bat test --no-daemon           # unit tests only
$env:WILDCREST_MODS_DIR = "<instance>\mods"; .\gradlew.bat test --no-daemon   # also holds the patches' contracts against the pack's jars
git tag v<version>; git push origin v<version>   # a release (ADR-005): public and final, only on the user's word; <version> is gradle.properties' version
```

Python 3 goes through **uv** (`uv run <script>`).

## Test levels

| Level | Command | Runs in CI |
|-------|---------|------------|
| unit | `.\gradlew.bat test` (JUnit 5): the logic that needs no game (tokens, keys, the rebuilt message; the family rules, the choices, the mix, and `LanguageMixResourcesTest`, which runs the mix over resource packs held in memory, good and hostile), `ClientLanguageShapeTest`, which holds the language mixin's target against the game the build compiles with, `MixinsAreListedTest`, `StarterKitTextsTest` and `ChooserShapeTest` (the chooser's keys and its shape check), and `StoreRelationsTest`, which holds what the release's publisher reads from `fabric.mod.json`. With `WILDCREST_MODS_DIR` naming the pack's mods folder, `AnnouncementShapeTest` also holds `CobbleTrackerContract` against CobbleTracker's jar, and `ChooserJarShapeTest` `StarterKitContract` against Starter Kit's; skipped without it | yes, through the check (without the jars) |
| integration | absent: no dev run loads CobbleTracker, which is closed and not on a Maven repository. The end-to-end run stands in: the mod logs `patched CobbleTracker <version>` at launch, and the mixin's six calls are required, so a launch proves the patch applied. For the language mix, no dev run has the pack's resource packs: the required mixin and the `language mix` log line of each load stand in. For Starter Kit's chooser, no dev run loads Starter Kit, which is closed: the plugin's `patched Starter Kit <version>` line at launch stands in, with `ChooserJarShapeTest` | no |
| end-to-end | Wildcrest's bench with the built jar in the instance's `mods` folder: `python -I tools/bench/session.py start --change "options.txt:lang=fr_fr"` in the instance, a spawn announced, the chat line read in `.bench/run/logs/latest.log`. For the language mix: `--change "options.txt:resourcePacks=[...]"` with a choice pack in the list, the `language mix over <language>: ...` line, then keys of two families shown with `tellraw`. For the kit chooser: `--change "config/starterkit.json5:randomizeMultipleKitsToggle=false"`, a new world (`world <name> create <seed>`), the chooser captured in an English and a French game | no: it needs a window, a GPU and the modpack |

## Hot paths

None: an announcement is built a few times an hour, when a notable Pokémon spawns; the language mix runs once per resource reload, where the game itself reads every language file; the kit chooser builds four keys and looks them up each frame it is open, a few string operations against the game's own drawing of the screen.

## Architecture

- `fabric/src/main/java/io/lakio/wildcrest/companion/`: `WildcrestCompanion`, the entry point; one package per feature. `cobbletracker/` holds the framework-light logic (`TranslationToken` and `SpawnNames`, plain Java; `TranslatedAnnouncement`, Minecraft's text components only) and `CobbleTrackerContract`, the targeted names; `languagemix/` holds the mix (ADR-004): `FamilyRules`, `LanguageChoices` and `LanguageMix`, plain Java and Gson, and `LanguageMixResources`, which reads them from the game's resource manager; `mixin/` holds the mixins, thin, each calling its feature's logic.
- `fabric/src/stubs/java/`: stubs of the targeted mods' classes the code names, with their exact signatures (ADR-003). On the main compile classpath, never in the jar.
- `fabric/src/main/resources/`: `fabric.mod.json` and `wildcrest_companion.mixins.json` (`required`, `defaultRequire: 1`); the values in `${...}` come from `gradle.properties` at `processResources`.
- `.github/workflows/`: `ci.yml`, which runs the check, and `release.yml`, which publishes a pushed tag `v<version>` to CurseForge and a GitHub Release (ADR-005) and needs the repository variable `CURSEFORGE_ID` and the repository secret `CURSEFORGE_TOKEN`. Both call the shared workflows of `JordanOlivet/ci-workflows`.
- `docs/listing/`: the texts of the mod's CurseForge page and the rules they follow (its `README.md`). A change of what the released mod does changes them in the same pull request.
- `starterkit/` holds the kit chooser's patch (ADR-006): `StarterKitTexts`, plain Java; `GameTexts`, the game's table of texts; `StarterKitContract`; `ChooserShape`, read with ASM; and `StarterKitMixinPlugin`, which applies the mixin only where the chooser fits. Its mixin has its own configuration, `wildcrest_companion.starterkit.mixins.json`, which names the plugin.
- The mod ships no text and no pack data: the translation keys a feature uses are written in the pack's resource packs (English in `Wildcrest Assets`, French in `Wildcrest-FR.zip`), and so are the language mix's family rules (`Wildcrest Assets`) and its choice packs (`resourcepacks/Wildcrest FR - *` and `Wildcrest EN - *`).

## Departures from the global rules

- Static analysis of the Java code is Error Prone with seven rules as errors and its warnings off (ADR-002), as on Heatsink, Farfield and Krios.
- The bootstrap commits went straight to `main` (the user, 2026-12-09); every change after them goes through a branch and a pull request.

## Gotchas

- The language mix reads files a server's resource pack can supply: a new read of them catches what the game's reader really throws (it throws a null pointer on an empty language file), and a new pattern match goes through `FamilyRules`, which bounds it.
- A mod added under `breaks` or `conflicts` of `fabric.mod.json` also goes in its `custom.mc-publish.dependencies` as `<id>(optional)`: the release's publisher would list it as incompatible on the store otherwise (ADR-005). `StoreRelationsTest` fails on one left out. The id is sent as the CurseForge project's slug: when they differ, write `<id>(optional){curseforge:<slug>}`, since a slug the store does not know is dropped without an error and no test can see it.
- A mixin class is listed in `wildcrest_companion.mixins.json` under `mixins`, or under `client` when its target exists on the client only (`ClientLanguageMixin`): `MixinsAreListedTest` fails on one left out.
- A mixin into a closed mod names its call by the jar's own descriptor, intermediary names included (`net/minecraft/class_5250`), with `remap = false`: Loom does not rewrite it.
- The Write tool turns a `\uXXXX` escape typed in Java source into the raw character: write such constants through a script, then grep for the escape.
