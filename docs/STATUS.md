# Status

Where Wildcrest Companion stands. What comes next, in order, is in `docs/ROADMAP.md`; the reasons are in `docs/journal/`; the decisions in `docs/adr/`.

## Current state

- Bootstrapped on 2026-12-09 (`docs/journal/2026-12-09-bootstrap.md`): one Fabric 1.21.1 mod, its code in the `fabric` subproject. Its first feature translates CobbleTracker's spawn announcements per player (ADR-003): the code, its unit tests and the contract test against CobbleTracker 1.2.1's jar pass, and the Wildcrest bench showed a Galarian and a Shiny announcement in English and in French (R-1).
- Version 0.2.0 mixes languages by family of texts (ADR-004, `docs/journal/2026-12-09-language-mix.md`): the game stays in one language and the families a player chooses, by enabling small resource packs, are read in another. The modpack ships the family rules and the choice packs. Its 37 unit tests pass, hostile pack files included, and the Wildcrest bench showed an English game with Pokémon and dialogues in French, and a French game with places in English (R-2).
- Version 0.3.0 shows Starter Kit's kit chooser in each player's language (ADR-006, `docs/journal/2026-12-12-starter-kit-texts.md`): a patch that applies only where the chooser fits, and keys the pack's resource packs fill. Seen in the Wildcrest bench in English and in French (R-5). Not released: the user releases it when the pack needs it.
- Version 0.3.0 also gives back the attribute modifiers Mekanism Fabricated 10.7.19 cancels: TieredZ's tiers, the frost and heat resistance Frostiful and Scorchful give armour through Thermoo, Eternal Starlight's accessories (ADR-007, `docs/journal/2026-12-13-mekanism-attribute-modifiers.md`), through the event Mekanism posts, while its mixin keeps that shape. Seen in the Wildcrest bench for each of the three, against a control game (R-6). Not released, as the rest of 0.3.0.
- Version 0.3.0 also places Witchery's trees and witch circles, rarely, when Witchery is loaded (ADR-008, `docs/journal/2026-12-15-witchery-trees.md`): the first world generation the mod changes, and the first data it ships.
- Version 0.3.1 makes Cobblemon Quests 1.2.0 read Cobblemon 1.8's Pokédex states (ADR-009, `docs/journal/2026-12-17-cobblemon-quests-dex.md`): without it, the server stops at the first Pokédex change, a starter chosen included.
- The check is `uv run tools/check.py` (ADR-002), CI runs it.
- The repository is public and the mod has a CurseForge project, its page's texts in `docs/listing/`. A pushed tag `v<version>` publishes a release there and on GitHub (ADR-005, `docs/journal/2026-12-12-release-ci.md`).
- Released: 0.2.0 on 2026-12-12, tag `v0.2.0`, the mod's first release, on CurseForge and as a GitHub Release. The user read the store's page and the file's relation to CobbleTracker: both right. The Wildcrest pack still carries a jar built before the tag: the same code, without the metadata the release added.
- Released: 0.3.0 on 2026-12-15, tag `v0.3.0`, on CurseForge and as a GitHub Release (the publish job: `Successfully published the assets to CurseForge`; the release `prerelease: false`, its asset `wildcrest_companion-1.21.1-0.3.0.jar`). It holds R-5, R-6 and R-7.
