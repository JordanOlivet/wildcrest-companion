# ADR-002: The check and CI

Date: 2026-12-09. Status: active.

## Decision

- One command, `uv run tools/check.py`, run before each commit and by CI. Six steps: the file size ratchet (600 lines, `ratchet-baseline.txt`), the ADR numbers, the white space hygiene, the roadmap's form, ruff on the Python tools, and the mod's unit tests, whose compilation runs Error Prone.
- The ratchet comes from `JordanOlivet/ci-workflows`, pinned to a commit (tag v1.0.21); ruff is pinned to 0.17.6; Error Prone to 2.53.0, its warnings off and seven rules as errors (`EmptyCatch`, `FutureReturnValueIgnored`, `IntLongMath`, `ListRemoveAmbiguous`, `MissingOverride`, `ModifyCollectionInEnhancedForLoop`, `NarrowCalculation`), as on Heatsink, Farfield and Krios.
- No layout formatter: the global rules give the reasons.
- CI is a thin caller of the shared workflow `build-gradle-mod.yml`: it builds the jar, uploads it, then runs the check.

## Consequences

- A test that needs the targeted mod's jar (ADR-003) reads it from `WILDCREST_MODS_DIR` and is skipped without it: CI has no such jar.
