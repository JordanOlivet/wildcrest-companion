# ADR-005: Releases by tag, published by CI; a public repository

Date: 2026-12-12. Status: active. Amends ADR-001.

## Context

ADR-001 kept the repository private and the mod out of the stores, its jar carried by the Wildcrest pack, and left the rest to the user. On 2026-12-12 the user created the mod's CurseForge project, made the repository public and asked for the releases to be published by CI. The author's other mods, Heatsink and Krios, release through the shared workflow `JordanOlivet/ci-workflows`' `publish-mod.yml`.

Read from that workflow at its tag `v1`, and from the publisher it runs, mc-publish 3.3.1, at that tag:

- The workflow takes the version from the tag, fails when it differs from `version=` in `gradle.properties`, builds with that version, writes the changelog from the commits since the previous tag (those of type docs, chore, ci and test left out), publishes and makes the GitHub Release. An empty project id skips a store.
- The publisher reads the store relations from the jar's `fabric.mod.json`. A mod under `breaks` becomes "incompatible" on CurseForge. An entry of `custom.mc-publish.dependencies` with the same id replaces the one read from `breaks`.

## Decision

- The version is SemVer, in `gradle.properties`. The Minecraft version is no part of it: it shows in the jar's name, `wildcrest_companion-1.21.1-0.2.0.jar`, and in the jar's metadata.
- A tag `v<version>` drives a release: `.github/workflows/release.yml` calls `publish-mod.yml@v1`, which publishes the jar to CurseForge and makes a GitHub Release. A tag with `-alpha.N` publishes as alpha, `-beta.N` or `-rc.N` as beta, none as a release. The workflow run by hand publishes an existing tag again.
- CurseForge is the one store. Its project id is the repository variable `CURSEFORGE_ID`, its token the repository secret `CURSEFORGE_TOKEN`. The id is no secret, and the user wants none written in the repository's files all the same (2026-12-12). The workflow's first job fails when the store is asked for and either is empty: the shared workflow skips a store without an id, the publisher one without a token, and both end green all the same.
- Pushing a tag is the user's word each time: a release is public and cannot be taken back.
- `fabric.mod.json` lists each patched mod in `custom.mc-publish.dependencies` as optional, so the store shows it as an optional dependency: `breaks` only bounds the versions a patch was checked against (ADR-003). The publisher sends the mod's id to CurseForge as the project's slug, and drops a relation the store does not know without failing: `cobbletracker` is both, and a mod whose slug differs from its id is written `<id>(optional){curseforge:<slug>}`. `StoreRelationsTest` holds that each mod under `breaks` or `conflicts` has its optional entry; it cannot check a slug.
- The repository is public: the jar's metadata and the store page link its source and its issue tracker.
- The store page's texts stay by hand (`docs/listing/`): a release brings the page to what the release does, in the pull request before the tag.

## Rejected

- The project id written in the workflow file: the first draft, because a variable that is not set skips the store without an error. Dropped at the user's word; the first job covers the variable left unset.
- Modrinth: the mod has no project there.

## Consequences

- The mod has releases of its own; ADR-001's "its release follows the pack's" no longer holds. The pack can take the jar from CurseForge once a version is published.
- A CobbleTracker update asks for a release: the patch checked against the new version, the `breaks` bound raised (ADR-003).
- A fix to code that was never released shows in the first changelog: read the generated text at the first tag.
