# Wildcrest Companion

The Wildcrest modpack's own mod, for Minecraft 1.21.1 on Fabric.

## What it does

- **CobbleTracker announcements in each player's language.** CobbleTracker writes its spawn announcements on the server, in the text of its config. With this mod, a template of `config/cobbletracker/announcements.yml` can hold a translation token instead of fixed text, and each player reads the announcement in their own language, the Pokémon's and the biome's names included:

  ```yaml
  chat: "<#E040FB><tr:wildcrest.cobbletracker.galarian.chat:white:green></#E040FB>"
  ```

  The key's translation takes the species as `%1$s` and the biome as `%2$s`; the two colors after the key, optional, style them. Templates without a token are shown as CobbleTracker writes them. Read from CobbleTracker 1.2.1; any later version stops the game at launch until the patch is checked against it.

- **Starter Kit's kit chooser in each player's language.** Starter Kit shows the kit names and descriptions the server's files hold, the sentence of the client's config and an English button. With this mod, a resource pack can give each of them in any language: `wildcrest_companion.starter_kit.<kit>.name` and `.description` (the kit being its file name in lower case, any character other than a letter, a digit, `_`, `.` or `-` made an underscore), `wildcrest_companion.starter_kit.choose` (its `%s` is the player's name) and `wildcrest_companion.starter_kit.button`. A text without a translation stays as Starter Kit shows it. A text may start with a formatting code such as `§f` for its colour. The patch applies only while Starter Kit's chooser keeps the shape it was written against, whatever its version; otherwise the log warns and the chooser is left as it is.

- **The attribute modifiers Mekanism Fabricated cancels, given back.** Mekanism Fabricated 10.7.19 cancels vanilla's gathering of an item's attribute modifiers after rebuilding the base ones, so TieredZ's tiers, the frost and heat resistance Frostiful and Scorchful give armour through Thermoo, and Eternal Starlight's accessories act no more. This mod adds them back through the event Mekanism posts before it cancels, only while Mekanism's mixin keeps that shape (ADR-007).

- **Witchery's trees in the world.** Witchery's Fabric port defines its rowan, alder and hawthorn trees and places none, nor its witch circles. With Witchery installed, this mod adds a rare grove of rowans to forests and taigas, of alders to swamps, of hawthorns to plains (one chunk in 8), and Witchery's witch circles to the biomes Witchery names for them. Only new chunks get them.

- **Cobblemon Quests with Cobblemon 1.8.** Cobblemon Quests 1.2.0 reads two Pokédex states Cobblemon 1.8 renamed, and the server stops at the first Pokédex change, a starter chosen included. With this mod, it reads their new names. The patch applies only while both mods keep the shape it was written against.

- **Riders on the back of their Cobblemon mount.** Cobblemon 1.8.4 leaves a riding seat without a name when the species file gives none, and the rider then stays at the mount's feet: the case of every mount of Cobblemon Journey Mounts 1.7.2. With this mod, such a seat gets the name Cobblemon's own code means it to have (ADR-011).

- **Charm's kiln opens.** Charm 7.0.42-forked's kiln opens no screen when another mod, such as Aether, starts before Charm and uses the game's recipe book types. With this mod it opens whatever the order, and a fired item taken with a shift-click gives Charm's advancement as a plain click does (ADR-013).
- **The End does not freeze.** Under C2ME, Better End 21.0.11's wall and hanging plants, its mountains and its lakes can fail a chunk, and Cobbleloots with Lithium can make the server wait for the chunk it is finishing: the server freezes for good. With this mod, those plants place one at a time, the mountains and lakes keep their heights in a map made for several threads, and Cobbleloots reads no block outside the world (ADR-014).

- **Rare Pokémon stay ten minutes.** Cobblemon removes a wild Pokémon within three minutes when no player is within 32 blocks, a legendary just announced included. With this mod, a wild Pokémon that is shiny, legendary, mythical, an ultra beast or a paradox stays ten minutes first (ADR-015).

- **Legendary Monuments in each player's language.** Legendary Monuments 8.2 writes part of its texts in English in its code and data: messages, dialogues, the Arc Phone's screens, advancements. With this mod nearly all of them have a translation key, `wildcrest_companion.legendarymonuments.<the English text>`, where a number or the player's name is `%s` and what follows a label has its own key. A text without a translation stays in English, as do its settings screen, its commands and a few names and messages (ADR-016).
- **Witchery's faults.** With Witchery 0.3.7 for Fabric, a mandrake wakes on any day instead of the world's first one, crouching brings the broom down and its rider stays on until it is down (in flight, Witchery's own key gets off, X by default, and the line shown on mounting now names it), a worn poppet wears down instead of vanishing at its first use (four saves for the armor and the hunger poppets), a cursed armor poppet damages another item than the one it saves and no longer stops the server when that item breaks, and a vampire of level 2 reaches level 3 by Witchery's own conditions (ADR-017).

- **`/reload` works with BetterEnd.** WorldWeaver 21.0.13, BetterEnd's library, makes every `/reload` fail, and the game keeps its former datapacks until the world is opened again or the server restarted. With this mod, the reload goes through (ADR-018).

- **Languages mixed by family of texts.** The game stays in one language, and chosen families of text (Pokémon, dialogues, places...) are read in another. A modpack ships the rules that sort texts into families, `assets/wildcrest_companion/language_mix/families.json`, an ordered list where the first rule that fits a text gives its family:

  ```json
  {"rules": [
    {"family": "places", "keys": ["^(biome|structure|dimension)\\."]},
    {"family": "pokemon", "namespaces": [".*cobble.*"]},
    {"family": "interface"}
  ]}
  ```

  A namespace pattern must fit the whole namespace of the language file, a key pattern is found anywhere in the key, and a rule with neither takes every text left. A choice is a resource pack that ships `assets/wildcrest_companion/language_mix/choices.json`, such as `{"pokemon": "fr_fr"}`: a player enables it in the resource pack screen. Every translation the game can load counts, the game's own and each mod's included; a text the chosen language lacks keeps the game's. Each load logs `language mix over <language>: ...` with the texts each family took.

## License

LGPL-3.0-only: see `LICENSE` and `COPYING`.
