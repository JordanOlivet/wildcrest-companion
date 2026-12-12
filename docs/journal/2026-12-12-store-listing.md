# 2026-12-12 — The CurseForge page's texts

The user is creating the mod's CurseForge project and asked for its listing (2026-12-12). ADR-001 left publishing the mod as a later decision of the user.

## Done

- `docs/listing/`: the summary and the description of the page, and a README with the rules of the texts and the fields to set once in the project. Same layout and rules as Heatsink's and Krios's listings, for one mod and one store.
- The page describes the first version to be released: both features, the language mix included (pull request #1, merged the same day). It says first that the mod is Wildcrest's and changes nothing alone, then gives a pack author what another pack would have to ship: the rules, the choice packs and the announcements' keys are a pack's data (ADR-003, ADR-004).
- The summary, first written with both features (228 characters), was cut at the user's word to the mod's purpose and its pack: the details are the description's.
- The page says what the mod does when CobbleTracker updates (the game stops at launch until the mod follows, ADR-003), and that this holds for a pack that uses no token: a reader who installs it outside Wildcrest has to know it before the update.
- The icon is the Wildcrest pack's for now (the user, 2026-12-12).

## Verified

- Each claim of the page against the decision that holds it: the token and its colors, the raw key without the pack's text, the one token per template and what stays in English (ADR-003); the families, the choices, what counts as a translation, the files that cannot be used, the limits (ADR-004); the two log lines against the code (`patched CobbleTracker {}`, `language mix over {}: {}`).
- The versions of "Compatibility" in the Wildcrest instance the two bench sessions of 2026-12-09 ran in: `cobbletracker-fabric-1.2.1.jar`, `Cobblemon-fabric-1.8.4+1.21.1.jar`, `language-reload-1.7.6+1.21.1.jar`, 531 mod jars, and `Loading Minecraft 1.21.1 with Fabric Loader 0.20.1` in the bench's log.
- The example log line is the one of the English session of `2026-12-09-language-mix.md`.
- CobbleTracker's CurseForge project number, read from the instance's manifest.

## Review

A review by an agent without this session's context, of the staged texts against the decisions, the journals and the code. Fixed:

- "a template can hold a token" was too wide: the four kinds of template the mod reaches are named, and the Discord message is listed as not translated (CobbleTracker's config holds a `discord-template` beside them).
- "Compatibility" now lists what was not run, as the listing's own rule asks: a dedicated server, another CobbleTracker version, titles, subtitles and action bars, a choice pack enabled by hand.
- The stop at a CobbleTracker update moved from "Safe by design" to "Compatibility", and says it reaches every pack that has both mods.
- What a pack author needs to write a key: its characters, the Pokémon's name alone as `%1$s`, the token that reaches players raw, `en_us` at least.
- Smaller: the minimum Fabric Loader, the Cobblemon version run, four sentences reworded, the roadmap line set to in progress.

Left, with the reason:

- `fabric.mod.json` names the private repository as the mod's source. It is a change of the jar, and depends on whether the repository becomes public: see "Open".
- No ADR records the publication yet: the user decided to create the project, and what a published file needs (a release workflow, the repository's visibility) is not decided. ADR-001 stays as written until then.

## Not verified

- CurseForge's category names, and that its description editor keeps the code blocks as written (`<tr:...>`, `<#E040FB>`, `<version>`, `\\.`): to look at in the page's preview after pasting.
- Everything the page lists as not run.

After the release (2026-12-12), the user read the page on the store: it is right.

## Open

- The repository is private, so the page links no source and no issue tracker, and the jar's `contact.sources` leads nowhere for a player. Before the first published file, the user decides: the repository becomes public and the page links it, or `contact.sources` leaves `fabric.mod.json`.
- The mod has no icon of its own.
