# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

**Wildcrest Companion** (`wildcrest_companion`), the Wildcrest modpack's own mod (ADR-001): the code the pack needs that no resource pack, datapack or config can give, such as CobbleTracker's spawn announcements in each player's language (ADR-003), languages mixed by family of texts (ADR-004), Starter Kit's kit chooser in each player's language (ADR-006), and the attribute modifiers Mekanism Fabricated cancels, given back (ADR-007). Minecraft 1.21.1, Fabric, Java 21. License: LGPL-3.0-only, public repository. A tag releases it to its CurseForge project and as a GitHub Release (ADR-005); the pack it is made for is the author's CurseForge instance `Medieval MC [FABRIC] MMC3`, and Witchery's trees in the world (ADR-008).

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
| unit | `.\gradlew.bat test` (JUnit 5): the logic that needs no game (`WitcheryTreesTest`, the Witchery placements against their rules and the shipped files; tokens, keys, the rebuilt message; the family rules, the choices, the mix, and `LanguageMixResourcesTest`, which runs the mix over resource packs held in memory, good and hostile), `ClientLanguageShapeTest`, which holds the language mixin's target against the game the build compiles with, `MixinsAreListedTest`, `StarterKitTextsTest` and `ChooserShapeTest` (the chooser's keys and its shape check), `StoreRelationsTest`, which holds what the release's publisher reads from `fabric.mod.json`, and `TierSlotsTest`, `RestoredModifiersTest`, `GuardedListenerTest` and `MekanismShapeTest` (TieredZ's slot rule, the sources and their guard, the listener's guard, Mekanism's shape check). `SeatGraftTest`, `MountModelsTest` and `ModelLoaderShapeTest` hold the mount models' repair, over models and packs held in memory. With `WILDCREST_MODS_DIR` naming the pack's mods folder, `MountModelsJarTest` holds the list of the repaired models against Cobblemon's, Mega Showdown's and Cobblemon Journey Mounts' jars, `AnnouncementShapeTest` also holds `CobbleTrackerContract` against CobbleTracker's jar, `ChooserJarShapeTest` `StarterKitContract` against Starter Kit's, and `MekanismJarShapeTest` the shape check against Mekanism Fabricated's; skipped without it | yes, through the check (without the jars) |
| integration | absent: no dev run loads CobbleTracker, which is closed and not on a Maven repository. The end-to-end run stands in: the mod logs `patched CobbleTracker <version>` at launch, and the mixin's six calls are required, so a launch proves the patch applied. For the language mix, no dev run has the pack's resource packs: the required mixin and the `language mix` log line of each load stand in. For Starter Kit's chooser, no dev run loads Starter Kit, which is closed: the plugin's `patched Starter Kit <version>` line at launch stands in, with `ChooserJarShapeTest`. For the attribute modifiers, no dev run loads Mekanism Fabricated, TieredZ, Thermoo and Eternal Starlight together: the `restoring the attribute modifiers that Mekanism Fabricated <version> cancels: <sources>` line at launch stands in, with `MekanismJarShapeTest` | no For Witchery's trees, `WitcheryJarShapeTest` holds what the placements draw against the pack's Witchery jar (`WILDCREST_MODS_DIR`), and the bench stands in for the rest. For the mount models, the `repaired 56 models of Cobblemon Journey Mounts` line of each load stands in. |
| end-to-end | Wildcrest's bench with the built jar in the instance's `mods` folder: `python -I tools/bench/session.py start --change "options.txt:lang=fr_fr"` in the instance, a spawn announced, the chat line read in `.bench/run/logs/latest.log`. For the language mix: `--change "options.txt:resourcePacks=[...]"` with a choice pack in the list, the `language mix over <language>: ...` line, then keys of two families shown with `tellraw`. For the kit chooser: `--change "config/starterkit.json5:randomizeMultipleKitsToggle=false"`, a new world (`world <name> create <seed>`), the chooser captured in an English and a French game. For the attribute modifiers: the built jar swapped for the pack's in the bench's copy (`launch.prepare` with `without_mods=["wildcrest_companion-"]` and the built jar as an added mod), then `attribute @s <attribute> get` with a plain and a tiered sword in hand and with leather armour worn, read in `latest.log` (`docs/journal/2026-12-13-mekanism-attribute-modifiers.md`) | no: it needs a window, a GPU and the modpack For Witchery's trees: the log line `Witchery's trees and witch circles registered for 5 biome tags`, `/place feature wildcrest_companion:witchery/rowan`, and new chunks of a forest searched for rowan logs. For the mount models: `/pokespawnat <x> <y> <z> persian alolan` and the others ADR-010 names, seen and ridden. |

## Hot paths

One: the listener on Mekanism's `ItemAttributeModifierEvent` (ADR-007), run each time an item's attribute modifiers are gathered while Mekanism cancels them, on each equipment change and each frame a tooltip shows; it does the work the three mods would do themselves without Mekanism. Its measure: the Wildcrest bench's play bench, the built jar against the pack's, on the same machine, back to back.

The rest has none: Witchery's trees are registered once at launch and generated with the chunks, as any tree; an announcement is built a few times an hour, when a notable Pokémon spawns; the language mix runs once per resource reload, where the game itself reads every language file; the mount models are repaired once per resource reload, 56 files; the kit chooser builds four keys and looks them up each frame it is open, a few string operations against the game's own drawing of the screen.

## Architecture

- `fabric/src/main/java/io/lakio/wildcrest/companion/`: `WildcrestCompanion`, the entry point; one package per feature. `cobbletracker/` holds the framework-light logic (`TranslationToken` and `SpawnNames`, plain Java; `TranslatedAnnouncement`, Minecraft's text components only) and `CobbleTrackerContract`, the targeted names; `languagemix/` holds the mix (ADR-004): `FamilyRules`, `LanguageChoices` and `LanguageMix`, plain Java and Gson, and `LanguageMixResources`, which reads them from the game's resource manager; `mixin/` holds the mixins, thin, each calling its feature's logic.
- `fabric/src/stubs/java/`: stubs of the targeted mods' classes the code names, with their exact signatures (ADR-003). On the main compile classpath, never in the jar.
- `fabric/src/main/resources/`: `fabric.mod.json` and `wildcrest_companion.mixins.json` (`required`, `defaultRequire: 1`); the values in `${...}` come from `gradle.properties` at `processResources`.
- `.github/workflows/`: `ci.yml`, which runs the check, and `release.yml`, which publishes a pushed tag `v<version>` to CurseForge and a GitHub Release (ADR-005) and needs the repository variable `CURSEFORGE_ID` and the repository secret `CURSEFORGE_TOKEN`. Both call the shared workflows of `JordanOlivet/ci-workflows`.
- `docs/listing/`: the texts of the mod's CurseForge page and the rules they follow (its `README.md`). A change of what the released mod does changes them in the same pull request.
- `starterkit/` holds the kit chooser's patch (ADR-006): `StarterKitTexts`, plain Java; `GameTexts`, the game's table of texts; `StarterKitContract`; `ChooserShape`, read with ASM; and `StarterKitMixinPlugin`, which applies the mixin only where the chooser fits. Its mixin has its own configuration, `wildcrest_companion.starterkit.mixins.json`, which names the plugin.
- `attributes/` holds the modifiers given back under Mekanism Fabricated (ADR-007): `TierSlots`, plain Java; `MekanismContract` and `MekanismShape`, read with ASM; `RestoredModifiers`, which runs the sources and drops one that no longer links; `GuardedListener`, which stops the listener when Mekanism's event no longer links; one `ModifierSource` per mod (`TieredSource`, `ThermooSource`, `EternalStarlightSource`), each loaded only when its mod is; and `AttributeRestoration`, which checks the shape at launch and registers the listener.
- `witchery/` places Witchery's trees and witch circles (ADR-008): `WitcheryTrees`, plain Java, the table and the rules of a placement; `WitcheryWorldgen`, the call to Fabric API's `BiomeModifications`, run only when Witchery is loaded. Its three placed features are in `fabric/src/main/resources/data/wildcrest_companion/worldgen/placed_feature/witchery/`; Fabric API's biome module is compiled against, not bundled (`fabric_api_version`).
- `cobblemonquests/` makes Cobblemon Quests 1.2.0 read Cobblemon 1.8's Pokédex states (ADR-009): `CobblemonQuestsContract`, the methods and the reads each holds; `DexShape`, read with ASM; `CobblemonQuestsMixinPlugin`, which applies the two mixins only where they fit. Its mixins have their own configuration, `wildcrest_companion.cobblemonquests.mixins.json`.
- `mountmodels/` repairs the models of Cobblemon Journey Mounts that no longer fit (ADR-010): `MountModelsContract`, the list of them; `SeatGraft`, plain JSON; `MountModels`, which picks the files from the game's resource manager; `ModelLoaderShape`, read with ASM; and `MountModelsMixinPlugin`. Its client mixin has its own configuration, `wildcrest_companion.mountmodels.mixins.json`.
- The mod ships no text and no pack data, but for the three placed features of Witchery's trees, which its code cannot run without (ADR-008): the translation keys a feature uses are written in the pack's resource packs (English in `Wildcrest Assets`, French in `Wildcrest-FR.zip`), and so are the language mix's family rules (`Wildcrest Assets`) and its choice packs (`resourcepacks/Wildcrest FR - *` and `Wildcrest EN - *`).

## Departures from the global rules

- Static analysis of the Java code is Error Prone with seven rules as errors and its warnings off (ADR-002), as on Heatsink, Farfield and Krios.
- The bootstrap commits went straight to `main` (the user, 2026-12-09); every change after them goes through a branch and a pull request.

## Gotchas

- The language mix reads files a server's resource pack can supply: a new read of them catches what the game's reader really throws (it throws a null pointer on an empty language file), and a new pattern match goes through `FamilyRules`, which bounds it.
- A mod added under `breaks` or `conflicts` of `fabric.mod.json` also goes in its `custom.mc-publish.dependencies` as `<id>(optional)`: the release's publisher would list it as incompatible on the store otherwise (ADR-005). `StoreRelationsTest` fails on one left out. The id is sent as the CurseForge project's slug: when they differ, write `<id>(optional){curseforge:<slug>}`, since a slug the store does not know is dropped without an error and no test can see it.
- A mixin class is listed in `wildcrest_companion.mixins.json` under `mixins`, or under `client` when its target exists on the client only (`ClientLanguageMixin`): `MixinsAreListedTest` fails on one left out.
- A mixin into a closed mod names its call by the jar's own descriptor, intermediary names included (`net/minecraft/class_5250`), with `remap = false`: Loom does not rewrite it.
- The Write tool turns a `\uXXXX` escape typed in Java source into the raw character: write such constants through a script, then grep for the escape.
