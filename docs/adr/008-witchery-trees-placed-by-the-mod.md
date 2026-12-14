# ADR-008: Witchery's trees and witch circles placed by the mod, rarely, with the data it needs

Date: 2026-12-15. Status: active.

## Context

Wildcrest's quest book teaches Witchery, and its altar needs rowan logs. In the pack, no Witchery tree grows in the world: the rowan comes only from using Mutandis on saplings.

- Witchery 0.3.7 (Fabric, the pack's version) defines its rowan, alder and hawthorn trees as configured features (`data/witchery/worldgen/configured_feature/rowan.json` and the others) and placed features at the density of a forest (2 to 4 trees a chunk), and places none of them: its Fabric entry point adds only its wispy cotton to plains.
- Its NeoForge build of the same version places the wispy cotton and its witch circles (`biome_modifier/witchy.json`, biomes `#witchery:witch_circle_biomes`); the Fabric port leaves the circles out. Its latest NeoForge build, 0.5.43, places no tree either: in that remake the trees come from Mutandis by design.
- Fabric has no data-driven biome modifier: adding a feature to a biome takes code, Fabric API's `BiomeModifications.addFeature`, read in the pack's Fabric API 0.116.18 (`fabric-biome-api-v1`). Given a placed feature its registry lacks, it throws an `IllegalArgumentException` at the world's load.
- Fabric API's resource conditions apply to the entries of the world generation registries (`RegistryLoaderMixin` in `fabric-resource-conditions-api-v1`).

The user wants the trees in the world (2026-12-15: "C'est dommage que les arbres ne poussent pas"), rare ("go arbres rares"), in Wildcrest Companion.

## Decision

- When Witchery is loaded, Wildcrest Companion adds to the overworld's biomes, at the vegetal decoration step: the rowan to `#minecraft:is_forest` and `#minecraft:is_taiga`, the alder to `#c:is_swamp`, the hawthorn to `#c:is_plains`, and Witchery's own witch circles to Witchery's own `#witchery:witch_circle_biomes`, as its NeoForge build does. The biomes are ours: Witchery's author places no tree.
- The trees are placed through the mod's own placed features, `wildcrest_companion:witchery/rowan`, `alder` and `hawthorn`: Witchery's tree, Witchery's own survival test and grove size (2 trees, sometimes 4), behind a rarity filter of one chunk in 8.
- The mod ships those three files: the placement code and its data load together or not at all, where data left to a datapack could be missing and stop the world's load. Each carries the resource condition `fabric:all_mods_loaded` on `witchery`, and the code runs only when Witchery is loaded.
- Fabric API's biome module is compiled against and not bundled (`modCompileOnly`): the pack's Fabric API provides it, and Witchery itself requires Fabric API.
- `WitcheryTrees` holds the table in plain Java and the rules of a placement (the condition on Witchery, the file's own tree, a rarity of at least 4 chunks as the first step, the survival test on that tree's sapling), checked by a unit test against every file of the folder. `WitcheryJarShapeTest` holds what the placements draw from Witchery against the jar in `WILDCREST_MODS_DIR`: the three trees and Witchery's own placements of them, the circles' placed feature and biome tag, and a survival test equal to Witchery's own, which names the sapling and its state.
- At launch the mod logs `Witchery's trees and witch circles registered for <n> biome tags`, or that Witchery is not loaded. Fabric applies them when a world loads: only a world shows the trees.

## Consequences

- Only chunks generated after the mod is installed get the trees; Mutandis stays a way to a rowan.
- Witchery's trees change the world's generation: a pack that treats Wildcrest Companion as a mod that changes no world generation (Wildcrest's bench did) has to stop.
- The mod now ships pack data, three placed features, against the rule it held till now ("the mod ships no text and no pack data"): the exception is this one, data its code cannot run without.
- A Witchery version that drops one of the three trees, or changes a sapling's state, stops the world's load; `WitcheryJarShapeTest` finds it before a release, against the pack's mods folder.
- An existing world gets the mod's data pack at its next load: Fabric API enables mods' data packs by default. A world whose settings turned it off would not load; the bench checks a world made before the mod shipped data.
