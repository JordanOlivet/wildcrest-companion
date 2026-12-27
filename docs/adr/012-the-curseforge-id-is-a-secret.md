# ADR-012: The CurseForge project id is a repository secret

Date: 2026-12-27. Status: active. Amends ADR-005.

## Context

ADR-005 keeps the project's id in a repository variable, so that no file of the repository holds it. But GitHub prints a variable in the log of each run that uses it, and this repository's logs are public. The user wants it masked in the next ones.

## Decision

- `CURSEFORGE_ID` is a repository secret, which GitHub masks in the logs.
- The release workflow gives it to the shared workflow under `secrets:`, which takes it there since its `curseforge-id` secret was added, and no longer under `with:`.

## Rejected

- `::add-mask::` in the jobs: GitHub prints a job's inputs before its first step runs.
- Deleting the logs of the releases already made: the user keeps them (2026-12-27).

## Consequences

- A secret cannot be read back: the id is read on the project's CurseForge page.
- The repository variable of the same name stays until a release has passed with the secret, then goes: nothing reads it any more.
