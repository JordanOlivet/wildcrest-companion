# Status

Where Wildcrest Companion stands. What comes next, in order, is in `docs/ROADMAP.md`; the reasons are in `docs/journal/`; the decisions in `docs/adr/`.

## Current state

- Bootstrapped on 2026-12-09 (`docs/journal/2026-12-09-bootstrap.md`): one Fabric 1.21.1 mod, its code in the `fabric` subproject. Its first feature translates CobbleTracker's spawn announcements per player (ADR-003): the code, its unit tests and the contract test against CobbleTracker 1.2.1's jar pass, and the Wildcrest bench showed a Galarian and a Shiny announcement in English and in French (R-1).
- Version 0.2.0 mixes languages by family of texts (ADR-004, `docs/journal/2026-12-09-language-mix.md`): the game stays in one language and the families a player chooses, by enabling small resource packs, are read in another. The modpack ships the family rules and the choice packs. Its 37 unit tests pass, hostile pack files included, and the Wildcrest bench showed an English game with Pokémon and dialogues in French, and a French game with places in English (R-2).
- The check is `uv run tools/check.py` (ADR-002), CI runs it.
- Not released: the jar ships inside the Wildcrest pack.
