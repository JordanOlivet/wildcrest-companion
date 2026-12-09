# ADR-003: CobbleTracker announcements in each player's language

Date: 2026-12-09. Status: active.

## Context

CobbleTracker (closed source, "All Rights Reserved") announces notable spawns: a chat line, a title, a subtitle, an action bar. Their text is a template in the server's `config/cobbletracker/announcements.yml`; the server fills its placeholders with plain strings (the species' English name, the biome's id made readable) and sends the parsed result to every player. A resource pack cannot reach it, and the config has no language setting.

Read from CobbleTracker 1.2.1, the version Wildcrest ships: every one of those texts goes through `Msg.parseAny(String)` after its placeholders are filled, three times in `AnnouncementService.announce` (title, subtitle, action bar) and three in `AnnouncementService.buildChat` (the chat line whole, or the two parts around its waypoint). Both methods take the `SpawnRecord`, whose `speciesId()` (`cobblemon:meowth`) and `biome()` (`minecraft:plains`) are ids. Cobblemon names a species with the key `<namespace>.species.<path>.name`, the game a biome with `biome.<namespace>.<path>`.

## Decision

- A template may hold one token, `<tr:key>`, with up to two colors, `<tr:key:white:green>`, for the species and the biome. The translation of `key` takes the species as `%1$s` and the biome as `%2$s`, both translated with their English name as fallback.
- A mixin wraps the six `Msg.parseAny` calls (`@WrapOperation`, with the spawn record by `@Local(argsOnly = true)`). A template without a token goes through unchanged. One with a token is parsed with a private-use character in its place, so CobbleTracker's colors apply as before; that character's place then takes the translated sentence, with its style. Each player's client resolves the keys in its own language.
- The patch fails loudly, never in silence: the mixin requires all six calls, the mod loads `AnnouncementService` at launch so a patch that no longer fits stops the game there, the mod checks at launch that the handler was merged into the class, and `fabric.mod.json` declares `breaks` on any CobbleTracker after 1.2.1, so an update stops the game with a message naming both mods until the patch is checked against it. Without CobbleTracker the mod does nothing.
- The code compiles against a stub of `SpawnRecord` (its three accessors), never shipped; the call's descriptor is the jar's own, intermediary names included, and the mixin is not remapped. `AnnouncementShapeTest` holds this contract against the jar in `WILDCREST_MODS_DIR`.
- The translations live in the pack: English in its always-loaded resource pack, French in its French resource pack. The mod ships no text.

## Rejected

- Falling back to the English template when the patch does not apply: the templates hold tokens, which CobbleTracker alone would show raw or drop. An announcement in the wrong language is better caught at launch.
- Rewriting the announcement code in the mod: it would copy CobbleTracker's preferences, sounds and radius rules, and drift from them at each update.
- French templates in the server's config only: every player of the server would read French, and the species and biome would stay English.

## Consequences

- A CobbleTracker update needs this patch checked (`AnnouncementShapeTest` with the new jar), then the `breaks` bound raised.
- Traits CobbleTracker adds to `%species%` (Shiny, Boss) are not in the token's arguments: a category's sentence says them itself.
- What CobbleTracker adds around a template stays English: the `[CobbleTracker]` prefix (a name), and with `show-spawn-location-in-chat: true` the ` at` before the coordinates and their "Copy coordinates" hover. Wildcrest keeps that setting off.
- The sentence's key has no fallback text: a client without the pack's resource packs reads the raw key.
- A template holds one token; a second one, or a `<tr:` the pattern refuses (an upper-case key, a biome color without a species color), reaches the players raw, with a warning in the server log.
