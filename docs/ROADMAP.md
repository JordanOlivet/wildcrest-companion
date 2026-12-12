# Roadmap

The one ordered list of the planned work. States: `[ ]` todo, `[~]` in progress, `[x]` done and verified, `[-]` dropped (with the reason). Reasons go in `docs/journal/`.

## v0.1.0

- [x] R-1 CobbleTracker announcements in each player's language (ADR-003, `docs/journal/2026-12-09-bootstrap.md`)
  - [x] R-1.1 The token, the mixin on CobbleTracker 1.2.1, unit tests and the contract test against its jar
  - [x] R-1.2 Seen in the game: an announcement in English, then in French, from the Wildcrest bench

## v0.2.0

- [x] R-2 Languages mixed by family: the game stays in one language and chosen families of text (Pokémon, dialogues, places) are read in another, each family switched by enabling a small resource pack (ADR-004, `docs/journal/2026-12-09-language-mix.md`)
  - [x] R-2.1 The rules, the choices, the mixin on the game's language loader, unit tests
  - [x] R-2.2 Seen in the game: an English game with Pokémon in French, a French game with places in English, from the Wildcrest bench
- [~] R-3 The mod's CurseForge page: its summary, its description and the project's fields (`docs/listing/`, `docs/journal/2026-12-12-store-listing.md`) (remains: the "Feedback" section, which now links the public repository, pasted again by the user, and the page and its categories read back against `docs/listing/`)
- [x] R-4 Releases published by CI: a pushed tag `v<version>` publishes the jar to CurseForge and makes a GitHub Release (ADR-005, `docs/journal/2026-12-12-release-ci.md`); proven by the run of the first tag, `v0.2.0`

## Not scheduled

## Dropped

## Released

0.2.0, on 2026-12-12, tag `v0.2.0`: on CurseForge and as a GitHub Release. Its section and v0.1.0's move here once the user has said where R-3, not done, goes.
