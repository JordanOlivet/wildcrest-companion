# R-9: Cobblemon Journey Mounts' models with Cobblemon 1.8

Wildcrest's R-50. The decision and its reasons are in ADR-010.

## Plan

- Goal: no Pokémon of Cobblemon Journey Mounts 1.7.2 disconnects, crashes or shows a scrambled skin with Cobblemon 1.8.4 and Mega Showdown.
- Approach: at load, the current model takes the place of the mod's outdated copy, with the mod's seat added to it. The user asked whether the outdated copies could be repaired rather than replaced: they cannot, since their cubes point into textures nobody ships any more. The seat is the only thing the mod adds to them, so grafting it loses nothing.
- Tests: unit, plus a test against the three mods' jars; the bench for the rest.
- Risks: a seat at the wrong height on a redrawn body; a list that misses a model.

## Found

- 56 of the mod's models are faulty: three with a first bone of another name, 53 whose cubes differ from today's.
- The first criterion, the texture's size, found 25 models. The review showed that it missed those redrawn at the same size and took Lucario wrongly, whose textures the mod ships. The criterion is now each cube's size and place on the texture.
- In the bench, Companion 0.3.1, what the player gets:
  - Alolan Persian, Hisuian Typhlosion, Hisuian Zoroark: `Can't find part ...`, then "Connection Lost".
  - Mega Pidgeot: the game crashes ("Rendering entity in world").
  - Talonflame: invisible, `Failed to deserialize pose` in the log.
  - Pidgeot, Nidoking, Skarmory, Tyranitar, Absol, Greninja, Golbat, Lopunny: a scrambled look.

## Verified

- Bench, this branch's jar (its hash compared), Cobblemon Journey Mounts 1.7.2, Cobblemon 1.8.4: the log says `repaired 56 models of Cobblemon Journey Mounts`. Alolan Persian, Hisuian Typhlosion, Hisuian Zoroark, Talonflame, Mega Pidgeot, Pidgeot, Nidoking, Skarmory, Tyranitar, Absol, Greninja and Golbat are drawn right, and the player stays in the world.
- The grafted seats, with a test datapack (see below), on Pokémon the player owns. Height of the rider above the mount's feet, in blocks: Greninja 0.35, Talonflame 0.39, Alolan Persian 0.53, Pidgeot 0.57, Primarina 0.91, Turtonator 2.18, Hisuian Typhlosion 2.45, Hisuian Zoroark 3.13, Tyranitar 4.24. The pictures show the rider on the back of each.
- Each new test was seen failing, with faults planted in the code.

## Found beside it: the rider stands at the mount's feet

On the mod's mounts, repaired or not, the rider is placed at the mount's feet, not on its seat. Ninetales and the common Typhlosion, which this change does not touch, do it too (height 0), while Cobblemon's own Charizard and Arcanine carry theirs at 1.25 and 1.00. None of the mod's 279 seats names its locator. With a test datapack that names them `seat_1`, `seat_2`..., Ninetales carries its rider at 0.54. Why Cobblemon 1.8.4 does not find an unnamed seat was not traced: its `RidingProperties` seems to name them by itself. Not fixed here: it is another subject, in the mod's data and not its models.

## Not verified

- The other 44 repaired models were not looked at in the game; the jar test covers them.
- The mount was made with `/ride`, not with Cobblemon's interaction wheel.
- `lucario_alpha`: its layer probably lands wrong on the mod's Lucario. Not looked at.
- Mega Pidgeot has riding data of its own with no seat, so it is not rideable, before or after this change.
- A dedicated server: the review read that the mixin is client only; none was started.

## Review

One review by an agent without the author's context, before the bench. Fixed: the incomplete list, a crash on a malformed bone, documentation. Kept: no log line when nothing is repaired, since the absence of the `repaired` line shows it.
