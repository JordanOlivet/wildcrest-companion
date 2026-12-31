# ADR-014: the End does not freeze the server under C2ME

Date: 2026-12-30. Status: active.

## Context

C2ME generates chunks on several threads. A chunk whose generation throws, or never ends, is never finished, and the server freezes, without a crash, as soon as something on its thread asks for that chunk. In the Wildcrest pack, two mods lead there in the End, by three faults, beside zfastnoise 1.0.11, which its own 1.0.13 fixes:

- **Better End 21.0.11.** Some of its features keep what they place (a plant, a building, an island's centre, a shape) in a field or an object all threads share, between the test of a spot and the placing. The plants that go through `ScatterFeature` do it under a lock on the feature. Six classes have no lock: `WallScatterFeature` (plants on walls), `InvertedScatterFeature` (hanging plants and vines), `NBTFeature` (buildings), `BiomeIslandFeature`, `OreLayerFeature` and `MossyGlowshroomFeature`. Seen in the bench, on a wall plant: one thread changes the plant under another, which then sets a direction on a block that has none, and the chunk fails. 21.0.11 is Better End's last release for 1.21.1 (August 2024).
- **Better End's mountains and lakes.** One structure piece spans many chunks, so several threads place it at once, and `MountainPiece` and `LakePiece` keep the heights they read in a plain `HashMap`. Seen in the bench: `ClassCastException` between two kinds of the map's nodes in `MountainPiece.getHeight`, and the chunk fails; or, with no error at all, workers that loop without end inside the broken map, for a mountain and for a lake (thread dumps).
- **Cobbleloots 2.5.0-alpha.2.** From the event of a chunk being finished, it tests a random spot for a loot ball. In a column that is empty down to the bottom of the world, it reads the block under the world through the level. The game answers such a read without a chunk; Lithium's version of `getBlockState` fetches the chunk first. Under C2ME, that chunk is the one the server thread is finishing: it waits for itself. No later alpha names a fix.

## Decision

- `BetterEndSharedFeatureMixin` wraps `place` of the six classes in a lock, one per class: a lock on the feature, as Better End takes for its other plants, would not cover the array of directions that `WallPlantFeature` and `WallPlantOnLogFeature` share through their base. For the last four classes no exception was seen or found in the code: the lock keeps one thread's building, shape or blocks out of another's.
- `BetterEndSharedHeightsMixin` gives the two pieces a `ConcurrentHashMap` in place of theirs. Two threads may compute the same height twice, as before; no lock is needed.
- `CobblelootsBlockFilterMixin` answers Cobbleloots' reads outside the world's height with void air, as the game does, without asking for a chunk.
- The three are listed for both sides, in their own configuration with the plugin `EndFreezeMixinPlugin`, which applies each one only while the class it changes keeps its shape (`EndFreezeShape`), as ADR-006 does. A class that takes a lock of its own is left as it is.

## Rejected

- Turning Cobbleloots' generation off in the End, in its config: the End loses its loot balls, and any other dimension with a void under it keeps the fault.
- Turning off Lithium's `inline_block_access`: every block read of the game pays for one read of one mod.
- A lock around the pieces' placing: a mountain spans many chunks, which would then be placed one after the other.
- A field per thread in place of the features' lock: more code in each class of a mod that already locks for the same reason.
- Finishing a chunk whose generation threw (C2ME's `recoverFromErrors`): it concerns the loading of saved chunks, may lose data, and hides the fault.

## Consequences

- The features that share one of the six classes place one at a time. The chunk generation bench of the End is in `docs/journal/2026-12-30-end-freeze.md`.
- `CrashedShipFeature`, which extends `NBTFeature` with a `place` of its own, is not locked: the field it writes holds the same structure for every thread. Better End's caves write error counters only. `EndFreezeJarTest` fails when another of its features writes a field, or keeps one of BCLib's shapes in a static field, without a lock.
- Left as they are: six features (`GeyserFeature`, `SulphuricCaveFeature`, `BushWithOuterFeature`, `TenaneaBushFeature`, `LucerniaFeature`, `TenaneaFeature`) shuffle a static array of directions. Two threads at once can make one direction appear twice and another never; nothing throws, so nothing freezes. BCLib's `StructureErode`, which erodes the edges of Better End's buildings, does the same. `EndFreezeJarTest` does not see them.
- Any other mod whose generation throws, or that asks for the chunk being finished, still freezes the server.
- In a world that already met the fault, a chunk that failed should be generated again: not verified.
