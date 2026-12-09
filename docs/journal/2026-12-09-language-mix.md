# R-2: languages mixed by family of texts

## Plan (the approach chosen by the user, 2026-12-09: "Mod + mini-packs")

- Goal: a player keeps the game in one language and reads chosen families of text in another. The pack's author plays in English with the Pokémon and the dialogues in French, and reads the biomes in English; he asked for a setting, and for the French resource pack to be split by what it translates, each player enabling what they want.
- Approach: the mod mixes languages on the client when the game loads its texts (ADR-004). The pack ships the rules that sort texts into families, and one small resource pack per choice, enabled in the resource pack screen.
- Test levels: unit tests for the rules, the choices and the mix; a shape test of the game's loader against the game the build compiles with; the end-to-end run in Wildcrest's bench, an English game with two families in French, then a French game with one family in English.
- Risks: a mixin into the game's language loader, which Language Reload also touches; rules that sort keys by their spelling, which mods choose freely.

## What was tried first, and why it was dropped

The plan the user had validated the day before was resource packs only: five packs, one per family, each putting French under the English keys. Before generating them, the pack's keys were sorted and counted (a script in the session's scratchpad, over the pack's mod jars with their nested jars, the game's own files and `Wildcrest-FR.zip`): for each English key, its family and where a French text exists.

| Family | English keys | French exists | In the pack's own zip | In a mod, licence allows a copy | In a mod, closed or unknown licence | The game's own |
|--------|--------------|---------------|-----------------------|---------------------------------|-------------------------------------|----------------|
| places | 1,555 | 1,201 | 818 | 114 | 205 | 64 |
| dialogues | 5,854 | 5,674 | 4,406 | 551 | 430 | 287 |
| pokemon | 14,704 | 14,391 | 2,994 | 10,132 | 1,265 | 0 |
| content | 26,204 | 24,361 | 14,041 | 3,687 | 3,601 | 3,032 |
| interface | 35,059 | 25,014 | 10,788 | 6,111 | 4,714 | 3,401 |

(Counted with the first draft of the rules; the final ones move about a thousand keys between content and interface.)

A pack may copy the first two sources only. The share of existing French that would stay English: Pokémon 9 %, dialogues 13 %, places 22 %, content 27 %, interface 32 %. The closed sources are Mega Showdown, Aether, Biomes O' Plenty, Nature's Spirit, Supplementaries, JourneyMap, FancyMenu and others, and the game itself. The user was shown these figures and three ways on (the mod with choice packs, the mod with a config file, the packs as planned) and chose the first.

Also found: `cobblemon-french-1.7.3.zip`, which the pack ships, is Cobblemon's own `fr_fr` copied under `en_us`, all 9,214 values identical to the jar's. With the mix it adds nothing.

## The contract

- Minecraft 1.21.1, `net.minecraft.client.resources.language.ClientLanguage` (read with `javap` from Loom's Mojang-named jar): `public static ClientLanguage loadFrom(ResourceManager, List<String>, boolean)` makes a `HashMap`, and for each language of the list, for each namespace of `ResourceManager.getNamespaces()`, calls the private `appendFrom` with `getResourceStack(<namespace>:lang/<language>.json)`, inside a `try` that logs `Skipped language file` on any exception. It ends with `new ClientLanguage(ImmutableMap.copyOf(map), rightToLeft)`: one `copyOf` call. `appendFrom` reads each resource of the stack with the public `Language.loadFromJson(InputStream, BiConsumer)` and catches `IOException` only. A later language of the list overwrites an earlier one's keys, so the last one is the shown language.
- Language Reload 1.7.6 (`language-reload-1.7.6+1.21.1.jar`, the pack's, MIT): `TranslationStorageMixin` injects at the head of that method and redirects the `loadFromJson` call inside `appendFrom`, to keep a copy of each language for its multilingual search; `LanguageManagerMixin` rebuilds the list: its fallback languages, and an empty list while no language is set (found by the review). Neither replaces the method or its map.

## Done

- `FamilyRules` (the ordered rules, parsed from JSON, with a reason for every refusal), `LanguageChoices` (a pack's choices), `LanguageMix` (replaces the chosen families' texts once every language was read, counts them per family, reads each language once and never the shown one), `LanguageMixResources` (reads the rules, the stack of choices and a language from the resource manager, logs what it ignores and what it mixed, and contains what a pack's file can throw), `ClientLanguageMixin` (`@ModifyArg` on the `copyOf` call, required, client only).
- Version 0.2.0.
- In the Wildcrest pack: `families.json` in `Wildcrest Assets`, six choice packs (`Wildcrest FR - Pokemon`, `- Dialogues`, `- Biomes`, `- Objets`, `- Interface`, and `Wildcrest EN - Biomes`), none enabled by default.

## Verified

- `.\gradlew.bat test`: 54 tests, 53 passed and `AnnouncementShapeTest` skipped without `WILDCREST_MODS_DIR`; 37 of them are new (`FamilyRulesTest` 9, `LanguageChoicesTest` 3, `LanguageMixTest` 7, `LanguageMixResourcesTest` 15, `ClientLanguageShapeTest` 1, `MixinsAreListedTest` 2).
- Each new test seen failing once. The 17 written before the review, by planting a bug and restoring the file (a script in the session's scratchpad, 18 plants, each caught): the rules read last to first, a rule fitting on namespaces or keys, a namespace pattern found anywhere, a key pattern that must fit the whole key, a rule without namespaces fitting none, `defines` always true, an empty pattern list accepted; choices sorted instead of in the file's order, an empty choice file refused, any text accepted as a language code; every family of the read language replaced, a text the language lacks removed, the shown language read too, a language read once per family, a family with no text left out of the count; the shape test with a wrong method name; the client mixin left out of the configuration, then listed for both sides.
- The 20 written after the review. Seven failed on the code as reviewed, before its fix: the empty language file (`NullPointerException` out of the game's reader), the runaway pattern (stopped by the test's 10 s limit) and the deep one (`StackOverflowError`), each in `FamilyRulesTest` and in `LanguageMixResourcesTest`, a text read twice counted twice, and a failed read leaving the table half mixed. The others by a second round of 17 plants, each caught: the choices read from the highest pack down, from the top pack only, from another file name; an undefined family stopping the mix; an invalid choice file not caught; a family chosen by default; default rules in place of missing ones, then of invalid ones; a broken language file not caught; a language's files read from the highest pack down; the shown language taken as the first of the list; an empty list not handled; the rules' failure not caught; a limit of 1,000 reads; reads not counted; a deep nesting not caught; the shape test expecting a non-static method.
- `uv run tools/check.py`: 6 steps passed.
- The read limit against the real pack (a probe in the session's scratchpad, the same counting as `FamilyRules`, Wildcrest's `families.json` over its 83,376 keys): 120 reads per key on average, 308 at most, against a limit of 100,000.
- The built jar (`wildcrest_companion-1.21.1-0.2.0.jar`) lists `ClientLanguageMixin` under `client`, and its refmap maps `loadFrom` to `Lnet/minecraft/class_1078;method_4675(Lnet/minecraft/class_3300;Ljava/util/List;Z)Lnet/minecraft/class_1078;`.
- In the game, with the jar built after the review's fixes (Wildcrest's bench, `--source working`, the jar in the instance's `mods`, `cobblemon-french` taken out of the list so French can only come from the mix), an English game with `Wildcrest FR - Pokemon` and `Wildcrest FR - Dialogues` enabled. The log: `language mix over en_us: pokemon in fr_fr (14428 texts), dialogues in fr_fr (5676 texts)`. Keys shown with `tellraw`:
  - Pokémon, in French: `cobblemon.species.meowth.name` "Miaouss" (Cobblemon's own French), `item.cobblemon.poke_ball` "Poké Ball", `item.mega_showdown.griseous_orb` "Orbe Platiné" (Mega Showdown's own French, which no pack could copy).
  - Dialogues, in French: `dialogs.rctmod.default.on_battle_won.4` "Je n'ai même pas transpiré.", `advancements.adventure.root.title` "Aventure" (the game's own French), `lore.item.aether.blue_moa_egg` "Un œuf pondu par un moa bleu. …" (Aether's own).
  - Not chosen, in English: `biome.minecraft.plains` "Plains", `biome.cobblenav.is_river` "River" (a biome in a Pokémon mod's file is a place), `item.minecraft.stick` "Stick", `menu.singleplayer` "Singleplayer".
  - A real announcement, `/pokespawn meowth galarian`: `[CobbleTracker] ⚡ Un Miaouss de Galar est apparu dans le biome Field.`, the sentence and the species in French, the biome in English: the mix the user asked for.
- A second session, a French game (`lang=fr_fr`) with `Wildcrest EN - Biomes` enabled. The log: `language mix over fr_fr: places in en_us (2018 texts)`. In English: `biome.minecraft.plains` "Plains", `biome.biomesoplenty.mediterranean_forest` "Mediterranean Forest", `structure.cobblenav.ruin` "Ruin". Still in French: `cobblemon.species.meowth.name` "Miaouss", `item.minecraft.stick` "Bâton", `dialogs.rctmod.default.on_battle_won.4` "Je n'ai même pas transpiré.", `menu.singleplayer` "Solo". The announcement: `[CobbleTracker] ⚡ Un Miaouss de Galar est apparu dans le biome Field.`
- Each session logged three warnings for language files the mix could not read, naming the pack: in the English game, the `fr_fr` files Horseshoes, Entity Texture Features and Moonlight ship broken; in the French game, two `en_us` files of The Rename Compat Project and one of Dark Window Bar. The game skips the same files in the language it shows.
- Language Reload 1.7.6 was loaded in both sessions.
- The same two sessions had run before the review, on the first build, with the same texts; that build counted a text once per pack that held it (15,169, 5,868 and 2,456).

## Review

A reviewer without this session's context read the diff, the rules, the game's classes and Language Reload's two mixins. Two defects and a gap in the tests, all fixed, each with a test that failed first:

- An empty language file made the game's reader throw a `NullPointerException`, which left the mix and failed the resource reload; the game itself catches every exception at that place. A language file is now read whole inside a catch of what the reader throws, then sorted.
- A rule's pattern from a resource pack could freeze the game (`(.*a){12}$`: 21 s on one 33-character key) or end the stack (`(a|b)*c` on a long key). The rules now have a limit of character reads per text, and the mix stops with an error and an untouched table (ADR-004).
- The layer that reads the resource manager had no test: the precedence between packs, a family no rule defines and the catches were proven nowhere. `LanguageMixResourcesTest` now runs the mix over packs held in memory.
- Also fixed: a text was counted once per pack that held it; the log said "every chosen family is already in that language" when no chosen family was defined; the empty language list Language Reload can pass had no comment, and the contract above did not mention it; `CLAUDE.md` named the French choice packs only; the shape test did not hold `loadFrom` static; the mixin repeated the configuration's `require`.
- Left as it is: the rules stay regular expressions; the reviewer's other way, forms that cannot run away, is in ADR-004's rejected list with its reason.

## Not verified

- A pack enabled by hand in the resource pack screen, and Language Reload's quick language switch: the bench wrote the pack list and the language in `options.txt` before the launch. Both go through the same `loadFrom`.
- The three other choice packs of Wildcrest (`FR - Biomes`, `FR - Objets`, `FR - Interface`): same file, another family name.
- A dedicated server with this jar: the mixin is listed for the client only, and the feature's classes name no client class; the integrated server of the sessions ran.
- How well the rules sort: the largest groups of keys of each family were read, not every key.
- A hostile rules file in the game: the unit tests run it through the same code, over packs held in memory.
