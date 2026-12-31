# R-12: the End no longer freezes the server

Wildcrest's R-41. The decision and its reasons are in ADR-014.

## Plan

- Goal: the outer End generates in the Wildcrest pack without a failed chunk and without freezing the server.
- Approach: a lock where Better End shares a feature's state between threads, and no read of a block outside the world by Cobbleloots. The user, "go pour Companion 0.3.5", after updating Fast Noise (zfastnoise) to 1.0.14 for the first fault, which is its own.
- Tests: unit, plus the shape checks against the pack's Better End and Cobbleloots jars; the bench for the rest, Chunky over areas of the outer End.
- Risk: a lock slows the generation; a later version of either mod leaves its patch out, with a warning.

## Found

- Better End's `ScatterFeature` already places under a lock; six other classes share state without one.
- A second fault of Better End came out of the bench only once the areas were wide enough: its mountains and lakes fill a plain `HashMap` from several threads. The broken map throws `ClassCastException`, or makes a thread loop without end, with no line in the log. Two thread dumps, 2 s apart, show the workers in `HashMap$TreeNode.root` and `balanceInsertion`, called by `MountainPiece.getHeight` and `LakePiece.getHeight`.
- Mixin refuses a mixin of several classes whose `@Shadow` is left to remap, with one error line at launch, and the game starts without the patch. `noShadowOfAMixinOfSeveralClassesIsLeftToRemap` now catches it.

## Verified

The bench, Wildcrest's pack with zfastnoise 1.0.14, Better End 21.0.11, Cobbleloots 2.5.0-alpha.2, C2ME 0.3.0-alpha.0.362: each game goes to the three places where the End froze or failed, then Chunky generates areas of 3,721 chunks. "Loot balls always" sets Cobbleloots' `generation_chance` to 1, "off" leaves the End out of its generation.

| Jar | Loot balls | Areas finished | Chunks failed | Server |
|---|---|---|---|---|
| 0.3.4 | always | 0 of 1 | 0 | frozen after 21 chunks, `CobblelootsFilterEvaluator.checkBlockFilter` in the stack |
| 0.3.4 | off | 3 of 4 | 1 | answers |
| 0.3.4 | off | 5 of 7 | 2 (mountains) | answers |
| locks and Cobbleloots only, 4 areas a game | as shipped, always | 8 of 8 | 0 | answers |
| locks and Cobbleloots only, 7 areas a game | always, off three times | 22 of 28 | 2 (mountains) | answers |
| 0.3.5 | always | 7 of 7 | 0 | answers |
| 0.3.5 | as shipped | 7 of 7 | 0 | answers |
| 0.3.5 | off | 7 of 7 | 0 | answers |

- So 0.3.5 finished 21 areas of 21, 78,141 chunks. Without the map's patch, 8 areas of 35 did not finish in the games of 7 areas, 0.3.4 included. Three more games, whose jar held the map's patch but where Mixin had refused it, are left out of the table: 19 areas of 21, 1 chunk failed.
- Speed: the four areas that 0.3.4's game of 7 finished after its last stall took 34.3 s; the same four took 33.0, 29.8 and 31.7 s with 0.3.5. No slowdown seen, over one game without the patch.
- The eight `patched betterend` lines at launch, `patched cobbleloots` in the world, no refused mixin.
- Each new test was seen failing once, with faults planted in the code and the resources and the files restored after; the shadow test failed on the real fault.

## Not verified

Listed to the user, who then had the version published (2026-12-31).

- A player who flies there: the bench teleports the player, who falls into the void, and Chunky generates without them.
- A dedicated server.
- A world that already met the fault: a chunk that failed should be generated again.
- The other dimensions. Cobbleloots' patch covers them; no freeze was looked for there.

## Review

Three passes by an agent without the author's context, on the diff. No deadlock and no blocking fault found. Fixed: one lock per class instead of one per feature, which left out an array two features share; `OreLayerFeature` and `MossyGlowshroomFeature` added; a test that ties the mixins' targets to the contract; the store text said Cobbleloots' line came at launch, and that buildings froze the End; the ADR left out the endless loop and BCLib's `StructureErode`. Kept: six features and `StructureErode` shuffle a shared array of directions, which throws nothing (ADR-014); the test on collections reads Better End's own fields only, so not `VoxelPiece`'s BCLib map, which placing only reads.
