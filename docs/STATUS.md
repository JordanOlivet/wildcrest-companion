# Status

Where Wildcrest Companion stands. What comes next, in order, is in `docs/ROADMAP.md`; the reasons are in `docs/journal/`; the decisions in `docs/adr/`.

## Current state

- Bootstrapped on 2026-12-09 (`docs/journal/2026-12-09-bootstrap.md`): one Fabric 1.21.1 mod, its code in the `fabric` subproject. Its first feature translates CobbleTracker's spawn announcements per player (ADR-003): the code, its unit tests and the contract test against CobbleTracker 1.2.1's jar pass, and the Wildcrest bench showed a Galarian and a Shiny announcement in English and in French (R-1).
- The check is `uv run tools/check.py` (ADR-002), CI runs it.
- Not released: the jar ships inside the Wildcrest pack.
