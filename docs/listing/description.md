**Wildcrest Companion** is the Wildcrest modpack's own mod: what the pack needs and no resource pack, datapack or config can give. Its features are about language, and about mods that get in each other's way.

Fabric · Minecraft 1.21.1 · client and server

It is made for Wildcrest, which ships everything the mod needs. The mod itself holds no text and no rules: installed alone, it changes nothing. Another modpack can use it by shipping its own, as "For modpack authors" explains.

## What it does

### Languages mixed by family of texts

Minecraft shows one language at a time. With this mod the game stays in one language and chosen families of text are read in another: an English game with the Pokémon names and the dialogues in French, or a French game with the biomes in English.

- A player switches a family by enabling one of the modpack's small resource packs in the game's resource pack screen, like any other pack. No config file to edit.
- Every translation the game can load counts: the game's own, each mod's, each enabled resource pack's. Nothing is copied, so nothing goes stale when a mod updates.
- A text the chosen language lacks keeps the game's language.
- Each load of the resources writes one line to the log, such as `language mix over en_us: pokemon in fr_fr (14428 texts), dialogues in fr_fr (5676 texts)`.

### CobbleTracker's spawn announcements in each player's language

CobbleTracker announces notable spawns with the text of its server config: one language for every player, the Pokémon's and the biome's names in English. With this mod, a `chat`, `title`, `subtitle` or `actionbar` template of `config/cobbletracker/announcements.yml` can hold a translation token instead of fixed text:

```yaml
chat: "<#E040FB><tr:mypack.cobbletracker.galarian.chat:white:green></#E040FB>"
```

Each player then reads the announcement in their own language, the Pokémon's and the biome's names included.

- The key's translation takes the Pokémon's name as `%1$s` and the biome's as `%2$s`. The two colors after the key, optional, style them.
- The colors CobbleTracker reads around the token apply as before.
- A template without a token is shown as CobbleTracker writes it.

### Starter Kit's kit chooser in each player's language

Starter Kit's chooser shows the kit names and descriptions of the server's files, the sentence of its config and an English button: one language for every player. With this mod, each of them can come from a translation the modpack ships, so each player reads the chooser in their own language.

- A text without a translation stays as Starter Kit shows it.
- The patch applies only while Starter Kit's chooser keeps the shape it was written against, whatever Starter Kit's version. Otherwise the log warns and the chooser stays as it is: the game is never stopped for it.

### Item bonuses that Mekanism Fabricated hides

With Mekanism Fabricated installed, the bonuses some mods put on items do not act: TieredZ's item tiers (a legendary sword hits as hard as a plain one), the frost and heat resistance Frostiful and Scorchful give armour, and the bonuses of Eternal Starlight's accessories. This mod gives them back, on the player's stats and in the tooltips.

- In Wildcrest's bench, a legendary iron sword went from 6 to 7.2 attack damage and from 0 to +2 luck, and leather armour from 0 to -2 heat resistance.
- It acts only while Mekanism Fabricated keeps hiding them, and writes `restoring the attribute modifiers that Mekanism Fabricated <version> cancels: ...` to the log at launch. Once Mekanism Fabricated no longer hides them, the log warns and the mod adds nothing, so no bonus is counted twice.
- Without Mekanism Fabricated, or without the three other mods, that part does nothing.

### Witchery's trees in the world

Witchery's Fabric port defines its rowan, alder and hawthorn trees and never places them, nor its witch circles: a rowan only comes from Mutandis.

- With Witchery installed, rare groves grow in new chunks: rowans in forests and taigas, alders in swamps, hawthorns in plains, about one chunk in 8.
- Witch circles appear in the swamps and dark forests Witchery names for them.
- Without Witchery, that part does nothing.

### Cobblemon Quests with Cobblemon 1.8

Cobblemon Quests 1.2.0 was made for Cobblemon 1.7. With Cobblemon 1.8, the game stops as soon as a Pokémon joins a player's Pokédex: choosing a starter is enough.

- With both mods installed, this mod makes Cobblemon Quests read the Pokédex as Cobblemon 1.8 writes it, and writes `patched Cobblemon Quests <version>: ...` to the log at launch.
- With Cobblemon 1.7, or a Cobblemon Quests that changed, that part does nothing, and the log says why.
- Without Cobblemon Quests, that part does nothing.

### Cobblemon Journey Mounts with Cobblemon 1.8

Cobblemon Journey Mounts 1.7.2 replaces Pokémon models to add a seat, and 56 of them no longer fit Cobblemon 1.8 or Mega Showdown. An Alolan Persian, a Hisuian Typhlosion or a Hisuian Zoroark in sight sends the player out of the world, a Mega Pidgeot crashes the game, and a Talonflame is invisible; the others wear a skin made for another model.

- With both mods installed, each of them becomes the current model with the mod's seat on it; Mega Swampert, Mega Altaria and the Hisuian Goodra keep the seats their current model comes with. The log says `repaired 56 models of Cobblemon Journey Mounts` (fewer without Mega Showdown).
- A resource pack that changes one of these models still wins.
- Without Cobblemon Journey Mounts, that part does nothing.

### Riders on the back of their mount

With Cobblemon 1.8.4, a mount whose data does not name its seats carries its rider at its feet instead of on its back. All the mounts of Cobblemon Journey Mounts 1.7.2 are in that case.

- With this mod, such a seat gets the name Cobblemon means it to have, and the rider sits on it, as long as the model has that seat (the second one of Cobblemon Journey Mounts' Cloyster is missing). It holds for any mod or datapack that adds mounts this way.
- It applies only while Cobblemon keeps the shape it was written against, and writes `patched Cobblemon <version>: ...` to the log at launch, or a warning that says what changed.

### Charm's kiln

With Charm Forked 7.0.42 and Aether installed, a right-click on Charm's kiln opens nothing.

- With this mod the kiln opens and fires, whichever mod starts first.
- An item taken from the kiln with a shift-click gives Charm's advancement, as a plain click does.
- It applies only while Charm's kiln keeps the shape it was written against, and writes `patched Charm <version>: ...` to the log at launch, or a warning that says what changed. The server and its players both need this mod.
- Without Charm, that part does nothing.

### An End that does not freeze

With C2ME, exploring the outer End can freeze the server for good, with no crash report. Two mods lead there: BetterEnd 21.0.11, whose plants on walls, hanging plants, mountains and lakes are placed by several threads through the same memory, and Cobbleloots 2.5.0-alpha.2 with Lithium, which can make the server wait for the chunk it is finishing.

- With this mod, those plants, and four other BetterEnd features that share memory the same way, place one at a time, as BetterEnd's other plants already do; its mountains and lakes keep their heights in a map made for several threads; and Cobbleloots no longer asks for a chunk to read a block outside the world.
- Each part applies only while the mod it changes keeps the shape it was written against, and writes `patched betterend <version>: ...` or `patched cobbleloots <version>: ...` to the log, or a warning that says what changed: at launch for BetterEnd, in a world, when a loot ball's spot is first tested, for Cobbleloots.
- Fast Noise before 1.0.13 freezes the End too: update it.
- Without BetterEnd or Cobbleloots, its part does nothing.

### Rare Pokémon that stay ten minutes

Cobblemon removes a wild Pokémon within three minutes when no player is within 32 blocks, even a legendary just announced.

- With this mod, a wild Pokémon that is shiny, legendary, mythical, an ultra beast or a paradox stays ten minutes before it can leave, wherever it comes from. The time starts again when its place is loaded again.
- Every other Pokémon leaves as before, and Cobblemon's settings are not changed.
- It applies only while Cobblemon keeps the shape it was written against, and writes `patched Cobblemon <version>: ...` to the log at launch, or a warning that says what changed.

### Legendary Monuments in each player's language

Legendary Monuments shows part of its texts in English whatever the game's language: messages, dialogues, the Arc Phone's screens, advancements. With this mod, nearly all of them can come from a translation the modpack ships, so each player reads those in their own language.

- A text without a translation stays in English, as Legendary Monuments shows it.
- Its settings screen, its commands, the messages of a block protected by a Sanctuary and the name of the teleport platforms' connector stay in English.
- It applies only where Legendary Monuments keeps the shape it was written against, and writes `patched Legendary Monuments <version>: ...` to the log at launch, or a warning that says what changed.

### Witchery's broom, mandrakes, poppets and vampires

In Witchery 0.3.7 for Fabric, several things do not do what the mod means them to do.

- A mandrake wakes on any day, not on the world's first day only.
- Crouching in flight brings the broom down and its rider stays on it until it lands. Witchery's own key gets off at any time, and the line shown when you mount names it: X unless you changed it. The game gives X to another action too, loading a saved hotbar: if X does nothing, change one of the two in the controls.
- On a server, a player without this mod still reads that the crouch key gets off: that now works on the ground only.
- A worn poppet wears down in its slot, as a held one does, instead of vanishing at its first use: the armor protection poppet saves four items, the hunger protection poppet saves from starving four times. The curse that corrupts poppets no longer takes a worn one away.
- A vampire of level 2 reaches level 3 by Witchery's own conditions: two torn pages read, and five villagers drunk to half.
- With Witchery alone, an armor poppet held in the hand crashed the server on its fourth save. It now breaks as an item does.
- With Witchery alone, a cursed armor poppet crashed the server when it broke an item of its owner, and could break the very item it was saving. It now damages another item only, which simply breaks.
- Each part applies only where Witchery keeps the shape it was written against, and writes `patched Witchery <version>: ...` to the log, or a warning that says what changed.
- Without Witchery, that part does nothing.

### `/reload` with BetterEnd

WorldWeaver 21.0.13, the library BetterEnd needs, makes every `/reload` fail: the game keeps its former datapacks until the world is opened again or the server restarted.

- With this mod, `/reload` goes through, and a changed recipe, loot table, tag or function applies at once. World generation still needs the world opened again, as the game itself asks.
- It applies only where WorldWeaver keeps the shape it was written against, and writes `patched WorldWeaver <version>: ...` to the log, or a warning that says what changed.

## For modpack authors

**The families.** One resource pack that is always enabled ships the rules that sort texts into families, `assets/wildcrest_companion/language_mix/families.json`, an ordered list where the first rule that fits a text gives its family:

```json
{"rules": [
  {"family": "places", "keys": ["^(biome|structure|dimension)\\."]},
  {"family": "pokemon", "namespaces": [".*cobble.*"]},
  {"family": "interface"}
]}
```

A pattern is a regular expression. A namespace pattern must fit the whole namespace of the language file, a key pattern is found anywhere in the key, and a rule with neither takes every text left. A text no rule fits is never mixed.

**The choices.** One small resource pack per choice, none enabled by default: a `pack.mcmeta` and `assets/wildcrest_companion/language_mix/choices.json`, which names families and language codes:

```json
{"pokemon": "fr_fr"}
```

Several packs add up. When two name the same family, the higher one in the list wins.

**The announcements.** Write the token in CobbleTracker's templates, and the key's text in your pack's language files, `en_us` at least:

```json
{"mypack.cobbletracker.galarian.chat": "A Galarian %1$s appeared in the %2$s biome."}
```

- The key is in lower case: letters, digits, `_`, `.` and `-`.
- `%1$s` is the Pokémon's name alone: the sentence says "Shiny" or "Galarian" itself.
- A template holds one token. A second one, or one the mod refuses, reaches the players raw, with a warning in the server's log.
- Ship the key in a resource pack that is always enabled: a player whose game lacks it reads the raw key.

**The kit chooser.** Fill these keys in your pack's language files: `wildcrest_companion.starter_kit.<kit>.name` and `.description`, `<kit>` being the kit's file name in lower case, any character other than a letter, a digit, `_`, `.` or `-` made an underscore; `wildcrest_companion.starter_kit.choose`, whose `%s` is the player's name; and `wildcrest_companion.starter_kit.button`. A text may start with a formatting code such as `§f` to choose its colour.

**Legendary Monuments.** The key of a text is `wildcrest_companion.legendarymonuments.` followed by the English text, each number and the player's name made `%s`: `3/16 soul jars offered` has the key `wildcrest_companion.legendarymonuments.%s/%s soul jars offered`. What follows a label has its own key: `Explosions: %s` and `Blocked`. An advancement's text keeps its numbers. The names and the buttons of its trainers' dialogues have their English text alone as key: `Battle`.

## Safe by design

- A resource pack's file that cannot be used never stops the game, and is never silent: the log says what is ignored and why, with the pack's name.
- A rule's pattern that would run without end stops the mix with an error that names the rule, and the game's texts stay as they were.
- With CobbleTracker installed, the mod writes `patched CobbleTracker <version>` to the log at launch. Without it, that part does nothing.
- With Starter Kit installed, the mod writes `patched Starter Kit <version>` to the log at launch, or a warning that says what changed in its chooser.
- With Mekanism Fabricated installed, the mod writes `restoring the attribute modifiers that Mekanism Fabricated <version> cancels: ...` to the log at launch, or a warning when Mekanism Fabricated changed. An update of one of the mods involved that no longer fits costs its bonuses, with a warning, never the game.

## Limits

- Text that is not a translation key is out of reach, as for any resource pack: a quest book that picks its file by the game's language (FTB Quests), text a server sends as plain strings.
- Language Reload's item search in several languages does not see the mix.
- What CobbleTracker adds around a template stays in English: its `[CobbleTracker]` prefix, and the words around the coordinates it can add to the chat line.
- CobbleTracker's Discord message is not translated.

## Compatibility

- Run with CobbleTracker 1.2.1, Starter Kit 8.0, Cobblemon 1.8.4, Language Reload 1.7.6, Mekanism Fabricated 10.7.19, TieredZ 1.3.7, Thermoo 4.8.0 (with Frostiful 2.3.1 and Scorchful 0.15.10), Eternal Starlight 0.7.0, Witchery 0.3.7, Cobblemon Quests 1.2.0, Cobblemon Journey Mounts 1.7.2, Charm Forked 7.0.42 (with Aether 1.5.11), BetterEnd 21.0.11 (with WorldWeaver 21.0.13), Legendary Monuments 8.2 and Cobbleloots 2.5.0-alpha.2 (with C2ME 0.3.0-alpha.0.362 and Lithium 0.15.3), on Fabric Loader 0.20.1, in single player, in Wildcrest (over 500 mods). It needs Fabric Loader 0.16.9 or later.
- **CobbleTracker 1.2.1 only.** The mod declares that it breaks with any later version: the game then stops at launch with a message that names both mods, until Wildcrest Companion is updated. This holds for every pack that has both mods, whether its templates hold tokens or not. A patch that no longer fits would show raw tokens to every player, so the game stops at launch instead.
- Not run: a dedicated server; Legendary Monuments' texts and Witchery's broom for a player without this mod; a CobbleTracker before or after 1.2.1; two riders on one mount; titles, subtitles and action bars (only chat lines were seen); a choice pack enabled by hand in the resource pack screen (the runs listed the packs in `options.txt`).

## Installing

- On the client for the language mix, the kit chooser and the mount models, where the server runs for the announcements, on both for the item bonuses, Charm's kiln, Legendary Monuments' texts and Witchery's faults, where the server runs for Cobblemon Quests, the riders' seats, the rare Pokémon and `/reload`, and where the world is generated for Witchery's trees and the End's freezes (the server, or the client in single player).
- No required dependency. Witchery's trees use Fabric API's biome module, which Witchery itself requires. CobbleTracker, Starter Kit, Mekanism Fabricated, TieredZ, Thermoo, Eternal Starlight, Witchery, Cobblemon, Cobblemon Quests, Cobblemon Journey Mounts, Charm, BetterEnd, Cobbleloots, WorldWeaver and Legendary Monuments are optional.
- LGPL-3.0-only: use it in any modpack.

## Feedback

Bugs and ideas: [GitHub issues](https://github.com/JordanOlivet/wildcrest-companion/issues). Source: [github.com/JordanOlivet/wildcrest-companion](https://github.com/JordanOlivet/wildcrest-companion).
