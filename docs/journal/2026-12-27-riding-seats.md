# R-10: riders on the back of their mount

Wildcrest's R-53. The decision and its reasons are in ADR-011.

## Plan

- Goal: the rider of a mount whose data does not name its seats, as every mount of Cobblemon Journey Mounts 1.7.2, sits on its back instead of standing at its feet.
- Approach, chosen by the user over a datapack: name the seats in Cobblemon's own `RidingProperties`, with Cobblemon's own constructor.
- Tests: unit, plus the shape check against the pack's Cobblemon jar; the bench for the rest.
- Risk: a seat badly placed in a model now shows.

## Found

- Cobblemon 1.8.4 names an unnamed seat `seat_<rank>` in the constructor of `RidingProperties`, which Gson does not go through. Run on Cobblemon's real classes, outside the game: two unnamed seats read by Gson are named `""` and `""`, and by the constructor `seat_1` and `seat_2`.
- All the seats of Cobblemon's own species are named, none of the mod's 279 is.
- 342 of the mod's 343 models have a `seat_<rank>` locator; `ashgreninja.geo.json` has none.
- Cobblemon 1.8.4 has no field for the `offset` and `poseOffsets` of the mod's seats: ADR-010's sentence on them was wrong, and ADR-011 corrects it.

## Verified

- Each new test was seen failing, with faults planted in the code and the resources it covers, the files restored after: 10 failures out of 14 tests run, the 7 new ones of the seats among them; then 3 out of 14 for the two tests the review added and the jar test it widened.
- Unit tests with `WILDCREST_MODS_DIR`: 139 run, none skipped, none failed.
- Bench, this branch's jar (its hash compared), Cobblemon Journey Mounts 1.7.2, Cobblemon 1.8.4, no datapack: the log says `patched Cobblemon 1.8.4+1.21.1: ...` at launch, then `naming the riding seats Cobblemon left without a name` in the world.
- Height of the rider above the mount's feet, in blocks, `/ride` on owned Pokémon, 0 before on the mounts of the mod: Ninetales 0.55, common Typhlosion 1.25, Tyranitar 3.04 to 3.28, Alolan Persian 0.47, Hisuian Zoroark 2.02 to 2.19, Talonflame 0.33 to 0.37, Greninja 0.31, Turtonator 1.21 to 1.27, Cloyster 1.11, Mewtwo 1.65, Lucario 0.56. Cobblemon's own Charizard: 1.30. Pictures taken from behind show the rider on the back of nine of them.
- Mounted through Cobblemon's interaction wheel (sneak and right-click the Pokémon, then the wheel's west button): Ninetales 0.47, Tyranitar 3.00. R-9 had left the wheel not verified.
- The released 0.3.3 jar, installed from CurseForge (its sha256 is the GitHub release's), played by the user in the bench on 2026-12-27 on Ninetales, Typhlosion and Tyranitar: "C'est bon pour les trois".

## Not verified

- The other mounts of the mod were not ridden: a seat can be badly placed in one of their models.
- Hisuian Zoroark, Turtonator and Tyranitar measured about one block higher on 2026-12-24, with the datapack that named the seats (3.13, 2.18 and 4.24). Why was not traced; the pictures show the rider on their back today.
- A second rider: Mantine should seat two. Cloyster takes a second one too, who stays at its feet, since its model has no `seat_2` (read in the data and the code, not run).
- A dedicated server.

## Review

One review by an agent without the author's context, before the bench. Fixed: the shape check left out `Seat`, whose getter the mixin calls; the documents said the client needs the patch, where a remote client names its seats by itself; the seats are published to the other thread as an immutable copy; null conditions leave a mount as it is; no test held the mixin configurations against `fabric.mod.json`. Kept: a seat whose name is written `null` is left alone without a warning, as in Cobblemon, since the getter runs each tick and no species file of the pack has one.
