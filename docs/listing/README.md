# Store listing

The texts of the mod's CurseForge page, kept here so a change is reviewed like any other.

```
docs/listing/
  description.md   the page's body, Markdown
  summary.txt      the short description
```

## Rules

- The listing states only what the released version does. What is planned stays out of the feature list; a feature that ships enters it with its release.
- A figure quotes a measure recorded in a journal of `docs/journal/`, with its conditions; a claim names what shows it.
- The texts speak of the targeted mods' behavior only, as a player or a pack author sees it: never of their code's names, nor of how it was read.
- "Compatibility" lists only the versions the mod was run with, and says what was not run.
- The summary gives the mod's purpose and says it is Wildcrest's, nothing more: the description holds the details (the user, 2026-12-12).
- The page names no version of the mod itself: the number goes stale at the next release.
- Edit the store only after the user has validated the text.

## Publishing

The versions are published by the release workflow (ADR-005). The page's texts by hand, until a script is needed: the summary in the project's settings, `description.md` pasted in the description editor (switch it to Markdown first). Then read the page's preview: the code blocks must still show `<tr:...>`, `<#E040FB>`, `<version>` and `\\.` as written.

## Fields set once in the project's settings

| Field | Value |
|---|---|
| Name | Wildcrest Companion |
| CurseForge project | its id is the repository secret `CURSEFORGE_ID` (ADR-012) |
| Class | Mods |
| Categories | set by the user in the project's form |
| Environment | client and server: the client for the language mix, the kit chooser and the mount models, the server (or the client in single player) for the announcements, both for the item bonuses under Mekanism Fabricated, for Charm's kiln, for Legendary Monuments' texts and for Witchery's faults, the side that generates the world for Witchery's trees and the End's freezes, the server (or the client in single player) for Cobblemon Quests, the riders' seats, the rare Pokémon and `/reload` |
| License | LGPL-3.0-only |
| Source, issues | the repository; its issue tracker |
| Dependencies | none required; CobbleTracker (CurseForge project `1628706`), Starter Kit, Cobblemon, Cobblemon Quests, Cobblemon Journey Mounts, Charm Forked, WorldWeaver, Legendary Monuments and Witchery as optional ones; Witchery's trees use Fabric API's biome module, which Witchery requires |
| Icon | the Wildcrest pack's icon for now (the user, 2026-12-12); the mod has none of its own |
