# Roadmap

The one ordered list of the planned work. States: `[ ]` todo, `[~]` in progress, `[x]` done and verified, `[-]` dropped (with the reason). Reasons go in `docs/journal/`.

## Not scheduled

## Dropped

## Released

### v0.3.8 (2027-01-02, tag `v0.3.8`)

- [x] R-15 Four faults of Witchery 0.3.7 for Fabric: the mandrake that wakes on the first day only, the rider thrown off the broom by crouching, the armor poppet used up by one save, the vampire stuck at level 2 (ADR-017, `docs/journal/2027-01-02-witchery-faults.md`; Wildcrest's R-45); seen in the Wildcrest bench: mandrakes awake on day 6, the broom brought down by crouching, four saves of a worn armor poppet, level 3 at the fifth villager
- [x] R-16 `/reload` works again with WorldWeaver 21.0.13, Better End's library: a server owner changes a datapack without a restart (ADR-018, `docs/journal/2027-01-02-datapack-reload.md`; Wildcrest's R-46); seen in the Wildcrest bench: six reloads out of six, a tag, a loot table, a recipe and a function changed
- [x] R-17 Two more faults of Witchery 0.3.7 for Fabric: a worn poppet, the hunger one first, vanishes at its first use, and a cursed armor poppet can stop the server (ADR-017, `docs/journal/2027-01-02-witchery-poppets.md`); seen in the Wildcrest bench: four saves of a worn hunger poppet, a cursed armor poppet through a husk's blow and thirteen commands without an error

### v0.3.7 (2027-01-02, tag `v0.3.7`)

- [x] R-14 The English texts of Legendary Monuments get translation keys, so the pack shows them in each player's language (ADR-016, `docs/journal/2027-01-02-legendary-texts.md`; Wildcrest's R-11, E.5); seen in the Wildcrest bench in French and in English: advancements, dialogues, the Arc Phone, the Sanctuary, an urn, six summons, two platforms linked

### v0.3.6 (2027-01-02, tag `v0.3.6`)

- [x] R-13 A rare wild Pokémon stays ten minutes before Cobblemon can remove it (ADR-015, `docs/journal/2027-01-02-rare-stay.md`; Wildcrest's R-11, E.4b); seen in the Wildcrest bench: eight of them, one drawn by CobbleTracker and three shiny, left after ten minutes, the common ones before

### v0.3.5 (2026-12-31, tag `v0.3.5`)

- [x] R-12 The End no longer freezes the server under C2ME: Better End's features that share a field between threads run one at a time, its mountains and lakes keep their heights in a map made for several threads, and Cobbleloots reads no block outside the world while a chunk is being finished (ADR-014, `docs/journal/2026-12-30-end-freeze.md`; Wildcrest's R-41); seen in the Wildcrest bench: 21 areas of the outer End, 78,141 chunks, none failed

### v0.3.4 (2026-12-28, tag `v0.3.4`)

- [x] R-11 Charm's kiln opens, and counts an item taken with a shift-click (ADR-013, `docs/journal/2026-12-27-charm-kiln.md`; Wildcrest's R-54); seen in the Wildcrest bench

### v0.3.3 (2026-12-27, tag `v0.3.3`)

- [x] R-10 Riders on the back of their mount: Cobblemon 1.8.4's riding seats without a name get the name it means them to have (ADR-011, `docs/journal/2026-12-27-riding-seats.md`; Wildcrest's R-53); seen in the Wildcrest bench: eleven mounts ridden, two of them through the interaction wheel

### v0.3.2 (2026-12-24, tag `v0.3.2`)

- [x] R-9 Cobblemon Journey Mounts' models that no longer fit Cobblemon 1.8: three disconnect the player who sees them, one crashes the game, one is invisible, the others wear a skin made for another model (ADR-010, `docs/journal/2026-12-24-journey-mounts-models.md`; Wildcrest's R-50); seen in the Wildcrest bench: twelve of them drawn right, nine ridden with a test datapack that names the mod's seats

### v0.3.1 (2026-12-18, tag `v0.3.1`)

- [x] R-8 Cobblemon Quests 1.2.0 with Cobblemon 1.8: its Pokédex listener reads two progress states Cobblemon 1.8 renamed (`CAUGHT` is `OWNED`, `ENCOUNTERED` is `SEEN`), and the server stops at the first Pokédex change, a starter chosen included (ADR-009, `docs/journal/2026-12-17-cobblemon-quests-dex.md`); seen in the Wildcrest bench: a Pokémon given and one caught, the catch counted by the quest

### v0.3.0 (2026-12-15, tag `v0.3.0`)

- [x] R-5 Starter Kit's kit chooser in each player's language: its sentence, the kit's name and description, its button (ADR-006, `docs/journal/2026-12-12-starter-kit-texts.md`); seen in the Wildcrest bench in English and in French
- [x] R-6 Attribute modifiers that Mekanism Fabricated cancels, given back: TieredZ's tiers, Frostiful's and Scorchful's armour resistance through Thermoo, Eternal Starlight's accessories (ADR-007, `docs/journal/2026-12-13-mekanism-attribute-modifiers.md`); seen in the Wildcrest bench for each of the three
- [x] R-7 Witchery's trees and witch circles in the world, rarely: rowan in forests and taigas, alder in swamps, hawthorn in plains, the circles where Witchery's NeoForge build puts them (ADR-008, `docs/journal/2026-12-15-witchery-trees.md`)

### v0.2.0 (2026-12-12, tag `v0.2.0`)

The mod's first release, on CurseForge and as a GitHub Release. It holds the work of v0.1.0, which was never released on its own.

- [x] R-1 CobbleTracker announcements in each player's language (ADR-003, `docs/journal/2026-12-09-bootstrap.md`)
  - [x] R-1.1 The token, the mixin on CobbleTracker 1.2.1, unit tests and the contract test against its jar
  - [x] R-1.2 Seen in the game: an announcement in English, then in French, from the Wildcrest bench
- [x] R-2 Languages mixed by family: the game stays in one language and chosen families of text (Pokémon, dialogues, places) are read in another, each family switched by enabling a small resource pack (ADR-004, `docs/journal/2026-12-09-language-mix.md`)
  - [x] R-2.1 The rules, the choices, the mixin on the game's language loader, unit tests
  - [x] R-2.2 Seen in the game: an English game with Pokémon in French, a French game with places in English, from the Wildcrest bench
- [x] R-3 The mod's CurseForge page: its summary, its description and the project's fields (`docs/listing/`, `docs/journal/2026-12-12-store-listing.md`); read on the store by the user
- [x] R-4 Releases published by CI: a pushed tag `v<version>` publishes the jar to CurseForge and makes a GitHub Release (ADR-005, `docs/journal/2026-12-12-release-ci.md`); proven by the run of the first tag, `v0.2.0`
