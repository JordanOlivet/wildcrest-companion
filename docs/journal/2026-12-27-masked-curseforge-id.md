# The CurseForge id masked in the public logs

The decision and its reasons are in ADR-012.

## Found

- The public log of 0.3.3's release run showed the project's id on five lines: this repository's settings job, and the shared workflow's jobs that print their inputs.
- The user, asked whether to delete the logs of the past releases: mask it for the next ones only. Those logs stay.

## Done

- ci-workflows #18 (`5e06914`, v1.0.22, tag `v1` moved): `publish-mod.yml` takes the id as an optional secret; callers that give it as an input are not affected.
- #14 here (`31d7329`): the release workflow gives the repository secret `CURSEFORGE_ID`.
- One review of both changes by an agent without the author's context: no defect; ADR-012 completed on the old variable.

## Verified

- `actionlint` on both workflows, `uv run tools/check.py` (6 steps), CI green.
- A run by hand on `main`, tag `v0.3.3`, CurseForge and GitHub Release unticked (run 52142691993): the log shows `ID: ***`, the id is on no line, the publish jobs are skipped.

- The release of 0.3.4 on 2026-12-28 (run 52187191651): uploaded to CurseForge with the secret, and the id is on no line of the run's log.

## Closed

- The repository variable `CURSEFORGE_ID`, which nothing read any more, was deleted on 2026-12-28 (the user's word).
