# 2026-12-12 — R-4: releases published by CI

The user created the CurseForge project, made the repository public and asked for the CI that publishes the mod (2026-12-12).

## Plan

- Goal: a pushed tag `v<version>` publishes the jar to CurseForge and makes a GitHub Release.
- Approach: a thin caller of the shared `publish-mod.yml@v1`, as Heatsink and Krios have (ADR-005). Nothing is published by this work: the first tag is a later go of the user.
- Test level: unit, for what the publisher reads from the jar's metadata. The workflow itself has no test level: it is proven by its first run, on the first tag.
- Risks: a release cannot be taken back, so the store relations and the changelog are read before the first tag; the token is the user's to set.

## Found

- The publisher (mc-publish 3.3.1, read from its source at that tag) turns every mod under `breaks` or `conflicts` of `fabric.mod.json` into an "incompatible" relation on CurseForge. Published as it was, the mod's page would have shown CobbleTracker, the mod it is made to run with, as incompatible. An entry of `custom.mc-publish.dependencies` with the same id replaces the one read from `breaks`.
- The publisher sends that id to CurseForge as the project's slug. A slug the store does not know is dropped and the upload tried again without the relation: no error. CobbleTracker's project, `1628706`, has the slug `cobbletracker`, the same as its mod id.
- The publisher skips a store whose token is empty, warns and ends green; the shared workflow skips the whole publish job when the project's id is empty. The GitHub Release is made all the same. A release with either setting missing would look published.
- The shared build uploads `<working directory>/*/build/libs/*.jar`, the sources and javadoc jars left out, and keeps the folders after the first wildcard: the publisher finds the jar at `fabric/build/libs/wildcrest_companion-*.jar`. An artifact of `main`'s CI holds that one jar at that path.
- The tracked files of `main` hold no machine path and no e-mail address (`git grep`), now that the repository is public.

## Done

- `.github/workflows/release.yml`: the caller, for tags `v*`, and by hand for an existing tag. CurseForge only. Its first job fails when CurseForge is asked for and the variable `CURSEFORGE_ID` or the secret `CURSEFORGE_TOKEN` is empty.
- `fabric.mod.json`: `custom.mc-publish.dependencies` with `cobbletracker(optional)`; `contact.issues`, now that the repository is public.
- `StoreRelationsTest`: every mod under `breaks` or `conflicts` is published as optional, with or without the store's own name for it.
- ADR-005 (amends ADR-001). The store page's "Feedback" links the issue tracker and the source; `docs/listing/README.md` holds the project's id.
- The project's id was first written in the workflow file. The user asked for a repository variable instead, to keep the id out of the repository's files (2026-12-12): `CURSEFORGE_ID`, as Heatsink has. The first pull request, #3, was closed for this one, so the id is in no commit of `main`.
- The secret `CURSEFORGE_TOKEN` (the user) and the variable `CURSEFORGE_ID` are set on the repository (2026-12-12; their names read with `gh secret list` and `gh variable list`).

## Verified

- `StoreRelationsTest` seen failing before the metadata changed (`AssertionFailedError at StoreRelationsTest.java:44`), passing after. After the review: seen failing with a mod planted under `conflicts` (`AssertionFailedError at StoreRelationsTest.java:52`), and passing with the entry written `cobbletracker(optional){curseforge:cobbletracker}`; both plants removed.
- The settings job's script, taken from the workflow file and run with each case: exit 0 and `CURSEFORGE_ID and CURSEFORGE_TOKEN are set` when asked for with both, exit 1 and the error of each missing one when asked for without the id, the token or both, exit 0 when not asked for.
- The processed `fabric.mod.json` of the build parses, with `breaks`, `custom` and both links.
- Both workflow files parse with a YAML parser.
- `uv run tools/check.py`: 6 steps passed on each commit's tree.
- The first release, at the user's word ("go v0.2.0", 2026-12-12), once the workflow was listed `active` and `main`'s CI green on the tagged commit: the tag `v0.2.0` pushed, the run green in about a minute. Its own lines: `CURSEFORGE_ID and CURSEFORGE_TOKEN are set`, `Version 0.2.0 (release)`, `Successfully published the assets to CurseForge`. The GitHub Release "Wildcrest Companion 0.2.0" holds `wildcrest_companion-1.21.1-0.2.0.jar` (49,780 bytes), not a pre-release, with the changelog's three lines.

## Review

By an agent without this session's context, of the three commits against the shared workflow, the publisher's source, Heatsink's release and the rules. It found no way for the first release to fail or to publish a wrong relation with the secret set. Fixed:

- A missing secret gave a green run with nothing on the store: the settings job, which also covers the id since it became a variable.
- The test asked for the literal `<id>(optional)`, right only while a mod's id is its CurseForge slug, and read `breaks` alone: it takes the form with the store's name, and `conflicts`; the slug rule is in ADR-005 and `CLAUDE.md`.
- ADR-005 said the Minecraft version lives in the jar's name only; it is in the metadata too.

Left, with the reason:

- In the shared workflow, `contents: write` also reaches the jobs that build the tagged code, and the publisher is pinned by a tag, not a commit: both belong to `JordanOlivet/ci-workflows`, which every mod of the author calls.

## Not verified

- A run by hand on a tag already on CurseForge: what the store does with a second upload of the same version.
- The CurseForge page and its categories compared with `docs/listing/`: not read back.
- The relation as CurseForge shows it (an optional dependency on CobbleTracker): the run's log does not print the relations it sent, so it is read on the file's page of the store.
- The file once the store has approved it: the user saw it on the project's page, waiting for the store's approval (2026-12-12).
