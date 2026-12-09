# Wildcrest Companion

The Wildcrest modpack's own mod, for Minecraft 1.21.1 on Fabric.

## What it does

- **CobbleTracker announcements in each player's language.** CobbleTracker writes its spawn announcements on the server, in the text of its config. With this mod, a template of `config/cobbletracker/announcements.yml` can hold a translation token instead of fixed text, and each player reads the announcement in their own language, the Pokémon's and the biome's names included:

  ```yaml
  chat: "<#E040FB><tr:wildcrest.cobbletracker.galarian.chat:white:green></#E040FB>"
  ```

  The key's translation takes the species as `%1$s` and the biome as `%2$s`; the two colors after the key, optional, style them. Templates without a token are shown as CobbleTracker writes them. Read from CobbleTracker 1.2.1; any later version stops the game at launch until the patch is checked against it.

## License

LGPL-3.0-only: see `LICENSE` and `COPYING`.
