# Wildcrest Companion

The Wildcrest modpack's own mod, for Minecraft 1.21.1 on Fabric.

## What it does

- **CobbleTracker announcements in each player's language.** CobbleTracker writes its spawn announcements on the server, in the text of its config. With this mod, a template of `config/cobbletracker/announcements.yml` can hold a translation token instead of fixed text, and each player reads the announcement in their own language, the Pokémon's and the biome's names included:

  ```yaml
  chat: "<#E040FB><tr:wildcrest.cobbletracker.galarian.chat:white:green></#E040FB>"
  ```

  The key's translation takes the species as `%1$s` and the biome as `%2$s`; the two colors after the key, optional, style them. Templates without a token are shown as CobbleTracker writes them. Read from CobbleTracker 1.2.1; any later version stops the game at launch until the patch is checked against it.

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
