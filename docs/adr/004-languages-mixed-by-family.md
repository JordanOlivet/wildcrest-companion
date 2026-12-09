# ADR-004: Languages mixed by family of texts

Date: 2026-12-09. Status: active.

## Context

Wildcrest ships in English, with everything a French player needs to play in French. Some players want neither: an English game with the Pokémon names and the dialogues in French, or a French game with the biomes in English, as the pack's author plays. Minecraft shows one language at a time; a text exists in one language or the other.

A resource pack can put French text under the English keys, as `cobblemon-french` does for Cobblemon. Measured on the pack (2026-12-09): it reaches only the text a pack may copy. The game's own French (3,400 interface keys, 3,000 item and block keys) and the French of mods under a closed licence (Mega Showdown, Aether, Biomes O' Plenty, JourneyMap and others) cannot be redistributed, so 9 % of the Pokémon texts that have a French version would stay English, 13 % of the dialogues, 22 % of the places, 27 % of the items and blocks, 32 % of the interface. Such packs are also copies: every mod update makes them stale, and none covers the reverse case, a French game with one family in English.

Read from Minecraft 1.21.1: `ClientLanguage.loadFrom(ResourceManager, List<String>, boolean)` is the one place the client builds its table of texts. It reads `lang/<code>.json` of every namespace for each language of the list, the shown language last, into one map, then freezes it with a single `ImmutableMap.copyOf`. Language Reload 1.7.6, which the pack ships, rebuilds the list (its fallback languages, and an empty list while no language is set) and observes the files as they are read; it keeps this method and its map.

## Decision

- The mod mixes languages on the client: after the game has loaded its table and before it freezes it, the texts of each chosen family are replaced by those of the family's language. The other language is read the way the game reads one, from the same resource manager: every enabled pack and every mod's own translation counts, the game's included, and nothing is copied. A text the chosen language lacks keeps the game's.
- A family is given by rules, an ordered list in `assets/wildcrest_companion/language_mix/families.json`, read from the pack that wins that path. Each rule names a family and, optionally, patterns for the namespace of the language file (the whole namespace must fit) and for the key (found anywhere); the first rule that fits a text gives its family, a rule with no pattern takes every text left, and a text no rule fits is never mixed. The rules are the modpack's data, not the mod's: they name its mods.
- A choice is a small resource pack that ships `assets/wildcrest_companion/language_mix/choices.json`, an object of families and language codes (`{"pokemon": "fr_fr"}`). The player enables it in the game's resource pack screen like any pack, and the game's reload applies it. Several packs add up; a pack above another wins a family both name. A family chosen in the shown language costs nothing: its language is not read again.
- The mixin is one `@ModifyArg` on the `ImmutableMap.copyOf` call of `loadFrom`, required, listed for the client only. `ClientLanguageShapeTest` holds what it relies on against the game the build compiles with.
- Every file comes from a resource pack, which a player or a server can supply. One that cannot be used never stops the game, and is never silent: a choice file that is not valid, a family the rules do not define, a chosen language with no text, a language file the game's reader fails on, rules that cannot be read each log what is ignored and why, with the pack's name.
- A rule's pattern is a regular expression, and one can take exponential time or nest a call per character. The rules may spend 100,000 character reads on one text, where Wildcrest's rules spend 120 on average and 308 at most (measured over its 83,376 keys); a pattern that passes that, or ends the stack, stops the mix with an error that names the rule. The table changes only once every language was read, so a mix that stops changes nothing.
- Each load logs one line saying which families were mixed and how many texts each took.

## Rejected

- Resource packs that copy the French into `en_us`, one per family: the first plan, dropped on the measure above.
- A config file of the mod with one language per family: same mechanism and coverage, but a player edits a file instead of ticking a pack, and the choice does not follow the pack list a modpack already ships.
- A server-side option, such as sending announcements with English biome names: one setting for every player of a server, and it reaches only the texts the server builds.
- Rules compiled into the mod: tuning a family would need a mod release, and the rules name the pack's mods.
- Rules without regular expressions (key prefixes, namespace globs), which cannot run away: the pack's rules need an exclusion ("an advancement, unless the key is a command's") and alternatives on the first part of a key, which such forms say only with more rules and more order to get right. The read limit keeps the expressions and bounds them.

## Consequences

- The families are only as good as the rules: keys are sorted by their namespace and their spelling, which mods choose freely. A text sorted into the wrong family is fixed in the pack's `families.json`.
- Text that is not a translation key is out of reach, as for any resource pack: FTB Quests picks its quest file by the game's language code, and text a server sends as plain strings has no key.
- Language Reload keeps, for its multilingual item search, its own copy of each language as read: that copy does not see the mix.
- A Minecraft update that changes `ClientLanguage.loadFrom` fails `ClientLanguageShapeTest` at build time, and the required mixin at launch.
- The mix reads one more language at each resource reload when a family is chosen, about as many files as the game reads for a language.
