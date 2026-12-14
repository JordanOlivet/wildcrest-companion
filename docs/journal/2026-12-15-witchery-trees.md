# Witchery's trees in the world (R-7)

## Plan

- Goal: Witchery's rowan, alder and hawthorn trees, and its witch circles, grow in Wildcrest's world, rarely (the user, 2026-12-15: "go arbres rares").
- Approach: Fabric API's `BiomeModifications.addFeature`, run when Witchery is loaded, with three placed features of the mod's own that draw Witchery's trees behind a rarity filter, each behind a resource condition on Witchery; the witch circles through Witchery's own placed feature and biome tag (ADR-008).
- Test levels: unit (the table against the shipped files, the rules of a placement); the contract against the pack's Witchery jar (`WILDCREST_MODS_DIR`); end to end, Wildcrest's bench with the built jar, a new world and its log line.
- Risks: a missing placed feature stops the world's load (read in Fabric API 0.116.18: `BiomeModificationContextImpl.getEntry` throws); Wildcrest's bench treated Companion as a mod that changes no world generation.

## Found

- Witchery 0.3.7 for Fabric (the pack's) defines the three trees and their placed features (2 to 4 trees a chunk, a survival test on the sapling) and places none; its entry point adds only the wispy cotton to plains. Its NeoForge 0.3.7, from Modrinth, also places the witch circles in `#witchery:witch_circle_biomes`; its NeoForge 0.5.43 places no tree either. The biomes are therefore ours.
- Fabric API 0.116.18, the pack's: `BiomeModifications.addFeature(Predicate, Decoration, ResourceKey)` and `BiomeSelectors.tag(TagKey)`; a placed feature the registry lacks throws at the world's load; resource conditions apply to the world generation registries.
- Wildcrest Companion depended on the loader alone; Fabric API's biome module is now compiled against, not bundled.

## Done

- `witchery/WitcheryTrees` (plain Java: the table, the files drawn from Witchery, the rules of a placement) and `witchery/WitcheryWorldgen` (the call to Fabric API, from the entry point).
- `data/wildcrest_companion/worldgen/placed_feature/witchery/{rowan,alder,hawthorn}.json`: Witchery's tree, its survival test and grove size, a rarity of one chunk in 8, the condition `fabric:all_mods_loaded` on `witchery`.
- ADR-008; `CLAUDE.md`, the README, the store page, the status and the roadmap.

## Verified

- `WitcheryTreesTest` (3 tests) and `WitcheryJarShapeTest`, against the pack's `witchery-fabric-0.3.7.jar`, pass. Each was seen failing once on a planted bug, its file restored after: the rowan's rarity set to 2 failed `everyPlacementOfTheModFitsItsRules`; the alder's line taken out of the table failed `eachWitcheryTreeIsPlacedSomewhere`; the load condition left unchecked failed `aPlacementWithoutWitcheryOrRarityIsRefused`; a fourth tree, `witchery:birch`, failed `thePacksWitcheryHasWhatThePlacementsDraw` (and the table test).
- `uv run tools/check.py`: 6 steps passed.

## Review (agent without the author's context)

- No crash path found. Fixed: the store page said "No dependency, not even Fabric API" and left Witchery out of the optional mods, of the install sides and of what was not run (`docs/listing/description.md`, its `README.md` fields); the jar test missed the sapling's state the survival test names (now held equal to Witchery's own placement of each tree); the rules accepted a file drawing another tree, a rarity filter after the count, a load condition matched as a substring, and a file of the folder the table does not name; the log line said "added" where Fabric only registers; `CLAUDE.md` lacked the feature in its test levels, hot paths and opening.
- After the fixes: 7 tests, each seen failing once on its own planted bug (an extra file in the folder; the rowan's rarity at 2; the alder left out of the table; the load condition matched as a substring; any Witchery feature accepted; a fourth tree `birch`; the rowan sapling's stage at 1), the files restored after.
- Left for the bench: a world made before the mod shipped data (the bench's template world) loaded with the new jar, the log line, `/place feature`, and rowans in new chunks of a forest.
