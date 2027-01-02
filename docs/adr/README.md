# Architecture Decision Records

One file per structuring decision, `NNN-title.md`. This index has one line per decision. Decisions are **binding**. A decision file is never rewritten: a new decision amends or supersedes it, and this index marks the old one.

- **Status** says whether a decision still holds: `active`, or `superseded by NNN`; "amended by" names the later decisions that change a part of it.
- A file is one line per paragraph and per list item, with no hard wrap.
- To add a decision: take the next free number on your branch, write the file, add its line here, and mark the decisions it amends or supersedes. The check fails when two files share a number.

| ADR | Decision | Date | Status |
|-----|----------|------|--------|
| [001](001-the-packs-own-mod.md) | Wildcrest Companion: the pack's own mod, Fabric 1.21.1, Java 21, LGPL-3.0, private | 2026-12-09 | active, amended by 005 |
| [002](002-the-check-and-ci.md) | The check and CI: ratchet, Error Prone, ruff, no layout formatter, the shared workflow | 2026-12-09 | active |
| [003](003-cobbletracker-announcements-per-player.md) | CobbleTracker announcements in each player's language: a token in the templates, a required mixin | 2026-12-09 | active |
| [004](004-languages-mixed-by-family.md) | Languages mixed by family of texts: rules and choice packs in the modpack, a client mixin on the game's language loader | 2026-12-09 | active |
| [005](005-releases-by-tag-published-by-ci.md) | Releases by tag, published by CI to CurseForge and a GitHub Release; a public repository; patched mods shown as optional on the store | 2026-12-12 | active, amended by 012 |
| [006](006-starter-kit-chooser-in-each-players-language.md) | Starter Kit's kit chooser in each player's language: keys the pack fills, a client patch that applies where it fits | 2026-12-12 | active |
| [007](007-attribute-modifiers-mekanism-cancels.md) | The attribute modifiers Mekanism Fabricated cancels (TieredZ, Thermoo, Eternal Starlight) given back through its own event, while its mixin keeps that shape | 2026-12-13 | active |
| [008](008-witchery-trees-placed-by-the-mod.md) | Witchery's trees and witch circles placed by the mod, rarely, with the three placed features it needs; Fabric API's biome module compiled against | 2026-12-15 | active |
| [009](009-cobblemon-quests-reads-cobblemon-18-states.md) | Cobblemon Quests 1.2.0 reads Cobblemon 1.8's renamed Pokédex states: a patch that applies where it fits | 2026-12-17 | active |
| [010](010-journey-mounts-models-repaired.md) | Cobblemon Journey Mounts' 56 faulty models replaced at load by the originals with the mod's seat: a client patch that applies where it fits | 2026-12-24 | active, amended by 011 |
| [011](011-riding-seats-without-a-name-named.md) | Cobblemon's riding seats without a name get the `seat_<rank>` Cobblemon means them to have: a patch that applies where it fits | 2026-12-27 | active |
| [012](012-the-curseforge-id-is-a-secret.md) | The CurseForge project id is a repository secret, so the public logs mask it | 2026-12-27 | active |
| [013](013-charms-kiln-opens.md) | Charm's kiln opens whatever mod starts first, and a shift-click on its result counts: patches that apply where they fit | 2026-12-27 | active |
| [014](014-the-end-does-not-freeze.md) | The End does not freeze the server under C2ME: Better End's shared features place one at a time, Cobbleloots reads no block outside the world; patches that apply where they fit | 2026-12-30 | active |
| [015](015-rare-pokemon-stay-ten-minutes.md) | A wild Pokémon that is shiny, legendary, mythical, an ultra beast or a paradox stays ten minutes before Cobblemon can remove it: a patch that applies where it fits | 2027-01-01 | active |
| [016](016-legendary-monuments-texts.md) | Legendary Monuments' English texts get a translation key made of the text, so the pack translates them; patches that apply where they fit | 2027-01-02 | active |
| [017](017-witcherys-faults-repaired.md) | Six faults of Witchery 0.3.7 for Fabric repaired: the mandrake's hour, crouching on the broom, the armor poppet's four saves, every worn poppet's wear, the cursed armor poppet that stops the server, the vampire's level 3; patches that apply where they fit | 2027-01-02 | active |
| [018](018-reload-finds-worldweavers-biomes.md) | `/reload` finds WorldWeaver's biomes again, so a datapack changes without a restart: a patch that applies where it fits | 2027-01-02 | active |
