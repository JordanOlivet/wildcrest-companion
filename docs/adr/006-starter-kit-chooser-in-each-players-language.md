# ADR-006: Starter Kit's kit chooser in each player's language, a patch that applies where it fits

Date: 2026-12-12. Status: active.

## Context

Wildcrest's first join opens Starter Kit's kit chooser (the pack's R-6.3). Its kit names and descriptions are files of the server, its sentence above the chooser a line of the client's config, its button a fixed English text: one language for every player. The user asked for the pack to be released with them in French too (2026-12-12).

Read from Starter Kit 8.0 (closed source, "All Rights Reserved"), the version Wildcrest ships: the chooser, `StarterKitInventoryScreen`, draws all four on the client. In `renderLabels` it reads `ConfigHandler.chooseKitText` once, turns the kit's file name into the name shown through `Util.formatKitName` once, and reads the description from the map the server sent, by lowered kit name, through one `HashMap.get`; in `setupButtons` the button's text is the constant `"Choose Starter Kit"`. The name and the description are drawn in `0x404040`, the game's label grey, which the pack's dark interface textures hide.

Starter Kit is updated often: the bench's log of 2026-12-12 announced 9.1 while the pack ships 8.0.

## Decision

- Each text has a translation key a modpack's resource packs fill: `wildcrest_companion.starter_kit.<kit>.name` and `.description`, the kit being its file name lowered with any character outside `a-z 0-9 _ . -` made an underscore, and `wildcrest_companion.starter_kit.choose` (its `%s` the player's name) and `.button`. A text whose key the player's language lacks stays as the server's files or the config write it.
- One client mixin, `StarterKitChooserMixin`, changes those four places, each required once. It has its own mixin configuration, whose plugin, `StarterKitMixinPlugin`, reads the chooser's bytecode before the mixin applies and applies it only when Starter Kit is loaded and each of the four places is there once (`ChooserShape`), whatever Starter Kit's version: the rule of Heatsink's ADR-007. A chooser that changed leaves the patch out with a warning naming Starter Kit's version and what changed, and the texts stay as the server writes them; a patch that applies writes `patched Starter Kit <version>: ...`. The user chose this over a `breaks` bound as CobbleTracker has (2026-12-12): a text of the interface does not stop the game.
- The colour stays the pack's choice: a translated text may start with a formatting code (`§f`), which the chooser honours. The mod draws nothing itself.
- `fabric.mod.json` lists Starter Kit as an optional dependency for the store (ADR-005), under its CurseForge name, `starterkit(optional){curseforge:starter-kit}`: its mod id is not its project's slug.
- The targets are named as strings, the jar's own descriptors, and the mixin is not remapped. `ChooserJarShapeTest` holds the contract against the jar in `WILDCREST_MODS_DIR`.

## Rejected

- A `breaks` bound on Starter Kit, as for CobbleTracker (ADR-003): every Starter Kit update would stop the pack at launch until a Companion release, for a text of the interface.
- A colour setting in the mod: the colour depends on the pack's interface textures, which the pack's texts already know.
- The screen's own title, made from the kit name in the screen's constructor before its super call: it is read by the narrator only, and a wrap there needs a static handler before `super()`.

## Consequences

- The kit chooser's narration, and Starter Kit's command messages, stay in Starter Kit's English.
- A kit's key follows its file name: renaming a kit file asks for its keys to be renamed in the pack's texts.
- Starter Kit's announcement of a player's kit choice on a dedicated server is server text: Wildcrest turns it off.
