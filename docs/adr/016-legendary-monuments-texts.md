# ADR-016: Legendary Monuments' English texts get a translation key

Date: 2027-01-02. Status: active.

## Context

Legendary Monuments 8.2 writes part of its texts in English in its code and its data: its messages, Calyrex's dialogue, the Arc Phone's screens, its trainers' lines, the titles of its 59 advancements. No resource pack can translate a text that has no key. The mod is closed, all rights reserved: neither its files nor its texts can be copied into the modpack.

## Decision

- Each of these texts becomes a translatable text whose key is made of the English text itself, `wildcrest_companion.legendarymonuments.<text>`, with the English text as its fallback. Each player reads their language; a text without a translation, and a player without this mod or without the pack, show the mod's English.
- The code gives the key by one rule (`TextTemplate`), not by a list: each number and the player's name is a value (`3/16 soul jars offered` gives `%s/%s soul jars offered`), and what follows a label is a text of its own (`Objective: ...` gives `Objective: %s`). So this mod holds none of Legendary Monuments' texts, and a text an update changes falls back to English alone, without touching the others.
- The mixins change calls, not texts: `Component.literal` in the classes that write English, the plain strings the Arc Phone draws, the English names given to messages that have a key. The advancements are changed in the data the server is about to read. The trainers' lines are changed where Cobblemon turns a script's answer into a text, for any mod that has such lines: without a translation they show as before.
- It has its own configuration and plugin, `LegendaryTextsMixinPlugin`, which leaves out a class that changed, with a warning in the log, as ADR-006 does.
- `LegendaryTextsJarTest` lists the classes of the pack's jar that write English and fails on one that is neither patched nor left out on purpose.

## Left in English

- The settings screen and the commands, for a server's owner.
- The two messages of a block protected by a Sanctuary: the mod writes them in its own mixins, which no mixin can reach.
- The names the mod reads back in the server's language: its teleport platforms' connector, and the armor stands its double pedestals summon from (`zekromsummon`). Translated, no platform would link and no Pokémon would come in single player.

## Rejected

- Changed copies of the mod's data files in a datapack: its licence forbids it, and a copy goes stale at each update.
- A key per text, listed in this mod: about 650 texts of a closed mod to copy, and to follow by hand.
- Changing every `Component.literal` of the game: it would touch all the mods for one.

## Consequences

- The French is in the pack's `Wildcrest-FR.zip`, its keys being English sentences. An update of Legendary Monuments that rewords a sentence shows it in English until the pack's key follows.
- Hoopa's and Calyrex's names are saved with their key: without this mod, they show their English fallback.
- A player whose name is a whole word of a trainer's line (`All`) reads that line in English.
