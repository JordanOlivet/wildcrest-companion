# 2026-12-12 — R-5: Starter Kit's kit chooser in each player's language

## Plan (validated by the user, 2026-12-12: "D.1 ok, D.2 ok, D.3 ok, D.4 oui on peut mais rien ne presse, Go")

- Goal: in Starter Kit's kit chooser, the sentence above it, the kit's name, its description and the button show in the player's language, readable on the Wildcrest's dark panel.
- Approach: a client mixin on the chooser, translation keys filled by the pack's resource packs (ADR-006).
- Test level: unit (keys, fallback, the shape check), the contract test against the pack's Starter Kit jar, then the Wildcrest bench in an English and a French game.
- Decisions: D.1 a patch that applies where it fits, with a warning otherwise, not a `breaks` bound; D.2 the colour in the pack's texts as formatting codes; D.3 the kit choice announcement turned off in the pack; D.4 a release when the pack needs it, not now.

## Found

- Starter Kit 8.0 draws the four texts on the client: the config line `chooseKitText`, the kit name through `Util.formatKitName`, the description from the map the server sent, and the constant `"Choose Starter Kit"`. The name and the description are drawn in `0x404040`.
- The screen's title is the kit name too, made in the constructor before its super call: it is read by the narrator only, and left out (ADR-006).
- Heatsink's ADR-007 already applies a patch only where the targeted code fits, through a mixin plugin that reads the class before the mixin applies: the same rule here, with four places in one class.
- The first planted runs named the wrong tests: the script read a failure under the first test case before it, since a passing case closes itself. Fixed in the script; the counts below come from the fixed reading.

## Done

- `starterkit/`: `StarterKitTexts` (keys and fallback, plain Java), `GameTexts` (the game's table of texts), `StarterKitContract` (the names read from 8.0), `ChooserShape` (the four places, once each, read with ASM), `StarterKitMixinPlugin`.
- `mixin/StarterKitChooserMixin`, listed for the client in its own configuration, `wildcrest_companion.starterkit.mixins.json`, which names the plugin.
- Tests: `StarterKitTextsTest` (3), `ChooserShapeTest` (4), `ChooserJarShapeTest` (1, with `WILDCREST_MODS_DIR`), and `MixinsAreListedTest` reads both configurations and holds the new one's client listing and plugin (1 new test).
- Version 0.3.0; ADR-006.
- The store page's description (`docs/listing/description.md`) gains the chooser: to paste on CurseForge at the 0.3.0 release.

## Verified

- `WILDCREST_MODS_DIR=<instance>\mods .\gradlew.bat test`: every test passes, `ChooserJarShapeTest` against `starterkit-1.21.1-8.0.jar`.
- Eight plants, each run with the old reports deleted, each caught: the key not lowered and a character kept in a key (`aKitsKeysComeFromItsFileName`), no fallback (`aTextWithoutTranslationStaysAsTheServerOrTheConfigWritesIt`), the button reading the sentence's key (`aTranslatedTextReplacesTheServersOne`), a doubled place accepted (`aSiteTheMethodMakesTwiceDoesNotFit`), a place never matched and the button's text mistyped (`theChooserAsReadFits`, `eachMissingSiteIsNamed`, `aMissingMethodDoesNotFit`, `theChooserOfThePacksStarterKitFits`), the plugin left out of the configuration (`theStarterKitMixinIsForTheClientOnlyAndGoesThroughItsPlugin`).
- The Wildcrest bench with the built jar and the pack's texts (`en_us` in Wildcrest Assets, `fr_fr` in Wildcrest-FR.zip, the name `§f`, the description `§7`): the log says `patched Starter Kit 8.0: its kit chooser shows each player's language`. In an English game, a new world's chooser shows "Choose your path, Bench.", "Artisan" in white, its description in light grey, and "Take this kit". In a French game, "Choisis ta voie, Bench.", "Herboriste", "Une houe, des graines et un mortier. Cultures, potions et remèdes commencent ici." and "Prendre ce kit".

## Review

By an agent without this session's context, deep, against the jar's bytecode and Heatsink's precedent. It found no crash and no wrong text in the pack's setup: the four targets match Starter Kit 8.0 once each. Fixed, each with a test seen failing first:

- Starter Kit was missing from the store relations ADR-005 asks for: `starterkit(optional){curseforge:starter-kit}`, and `everyPatchedModIsPublishedAsAnOptionalDependency` failed before it.
- Starter Kit lowers the description's kit name in the player's locale: in Turkish a kit file `Iron` gave `_ron` for the description's key and `iron` for the name's. The key reads the dotless i as an i (`aNameLoweredInTurkishGivesTheSameKey` failed before).
- The shape check counted a write of the sentence's field where the injector needs a read: a chooser that only wrote it would pass the check and fail the required injection (`aWriteOfTheSentenceIsNotItsRead` failed before).
- A failure other than a missing class or an I/O error while reading the chooser could have stopped the game: the plugin leaves the patch out for any.
- Nothing tied the mixin's injectors to what the shape check counts: `StarterKitMixinMatchesShapeTest` reads them from the compiled mixin, seen failing with the field's opcode changed to a write.
- The store page's texts, the README's key rule, the hot paths and the test table of `CLAUDE.md` followed.

## Not verified

- The warning branch in a game: a Starter Kit whose chooser changed. `ChooserShapeTest` covers the check; the plugin's branch is the same as Heatsink's.
- Starter Kit 9.1, which the bench's log announced.
- A dedicated server: the texts are drawn on the client, from what the server sends.
- The game without Starter Kit, where the plugin should log `Starter Kit is not loaded` and apply nothing.
