# ADR-001: Wildcrest Companion, the pack's own mod

Date: 2026-12-09. Status: active.

## Context

The Wildcrest modpack ships in English and gives everything a player needs to play it in French (the user, 2026-12-09). Some of the pack's text cannot be translated by a resource pack: CobbleTracker writes its spawn announcements on the server, as plain text. Changing that takes code inside the game, and more fixes of that kind may follow.

## Decision

- One mod, **Wildcrest Companion** (`wildcrest_companion`), holds the code the pack itself needs: each feature is a package of its own (`io.lakio.wildcrest.companion.<feature>`). The first is CobbleTracker's announcements (ADR-003).
- Minecraft 1.21.1, Fabric only, Java 21, the same toolchain as the author's other mods (Heatsink, Farfield, Krios): Loom 1.8, Mojang mappings with Parchment, Fabric Loader 0.16.9 or later. No Fabric API: nothing needs it yet.
- One Gradle build at the root, its code in the `fabric` subproject, which the shared CI workflow expects (ADR-002).
- License: LGPL-3.0-only, its files in the jar. The repository is private on GitHub (`JordanOlivet/wildcrest-companion`) and the mod is not published on a store for now: it ships inside the pack. Making the repository public or publishing the mod is a later decision of the user.

## Consequences

- The pack carries the jar in its `mods` folder; its release follows the pack's.
- A feature that is not the pack's own belongs in another mod (Heatsink holds the performance patches).
