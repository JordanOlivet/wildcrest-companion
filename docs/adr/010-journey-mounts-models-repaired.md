# ADR-010: Cobblemon Journey Mounts' faulty models replaced by the originals with the mod's seat, at load

Date: 2026-12-24. Status: active.

## Context

Wildcrest ships Cobblemon 1.8.4, Mega Showdown and Cobblemon Journey Mounts 1.7.2, which makes more Pokémon rideable: riding data, and 343 model files, 332 of which replace one of Cobblemon's or Mega Showdown's to add a seat. 56 of these copies no longer fit.

- Three have a first bone of another name than the one Cobblemon's code asks for: the Alolan Persian, the Hisuian Typhlosion, the Hisuian Zoroark. The model's class throws, and the client leaves the world as soon as it sees the Pokémon.
- Fifty-three have been redrawn since, with their texture: the cubes of the mod's copy differ from today's in size or in place on the texture, so the skin lands in the wrong places, all over for most of them, on a few parts for the others. Two of them also lack bones their poses ask for: Talonflame is invisible, and Mega Pidgeot crashes the game.

## Decision

- As Cobblemon lists its model files, each of the 56 that comes from the mod is replaced by the file right below it in the resource packs (Cobblemon's or Mega Showdown's), with the mod's seat bone added in place of any seat of its own (`MountModels`, `SeatGraft`). The mod's riding data gives offsets from its own seat, so the two go together.
- The originals of Mega Swampert, Mega Altaria and the Hisuian Goodra keep their own seats: the riding data in use for them is not the mod's.
- The models are named one by one in `MountModelsContract`. `MountModelsJarTest` holds the list against the jars in `WILDCREST_MODS_DIR`: every model whose cubes differ from the original's is on it, and every seat finds its place.
- Lucario's model differs too and stays the mod's: the mod ships the base and shiny textures that go with it.
- A model that a resource pack puts above the mod's is left alone. A seat that does not fit leaves the original without it, with a warning.
- One client mixin, `CobblemonModelLoaderMixin`, redirects the call that lists the files. Its plugin applies it only when the mod is loaded and Cobblemon's loader makes that call once, as ADR-006 does.

## Rejected

- Repairing the mod's own 53 outdated models: their cubes point into textures that neither mod ships any more.
- Corrected models in the pack's assets: Cobblemon's models are under a non-commercial Creative Commons licence and Mega Showdown's under its own, and the pack is MIT.
- Giving the misnamed bones their name back and keeping those three models: the originals have the same cubes, plus the locators the mod's copies lost.
- The texture's size as the sign of an outdated model: it misses 29 models redrawn at the same size.
- Detecting the faulty models at load: a list that a test holds against the jars is plain to read, and a wrong guess would change a model that works.

## Consequences

- An update of Cobblemon, Mega Showdown or Cobblemon Journey Mounts can make other models faulty: run the unit tests with `WILDCREST_MODS_DIR` when one of them changes. The test compares cubes, not the names Cobblemon's classes ask for.
- A later Cobblemon Journey Mounts that ships a corrected model with its own texture, as it does for Lucario, would still have it replaced until the model leaves the list.
