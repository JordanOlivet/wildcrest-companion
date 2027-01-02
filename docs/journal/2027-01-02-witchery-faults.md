# R-15: four faults of Witchery's Fabric build

Wildcrest's R-45. The decision and its reasons are in ADR-017.

## Verified

The Wildcrest bench, Witchery 0.3.7, the same commands with 0.3.7's jar (before) and the branch's jar by its hash (after). The broom and the poppet were run again after the review's fixes; the mandrake and the vampire, whose mixins did not change, were not.

| What is done | Before | After |
|---|---|---|
| 49 young mandrakes ticked at noon of day 1, then of day 6: awake | 46, then 0 | 41, then 20 |
| The same at night of day 6: awake | 0 | 1 |
| On the broom, 17 blocks up, crouching | the rider is off at once | the rider stays on while the broom comes down, and is off once it is down |
| In flight, 8 blocks up, Witchery's key, X | not run | the rider is off |
| The line shown on mounting | names the crouch key | names X |
| A boat, crouching (control) | the rider is off | the rider is off |
| A diamond chestplate at its last point broken, an armor poppet worn | saved once, the poppet gone; broken from the second time | saved four times, the poppet at 1, 2, 3 points used, then gone; broken the fifth time |
| The same, the poppet held in the hand | saved three times, then a StackOverflowError stops the server | saved four times, the poppet gone |
| At level 2, with pages 1 and 2, five villagers drunk to half (750 of 1,500) | none counted, level 2 | counted one by one, `Vampire Level Up: 3` at the fifth |

The 20 mandrakes of day 6 stood on the farmland the first test had used. Days 6 and 1 in turn, on fresh farmland each time, four times each: where every count was read, 42 and 36 awake on day 6, 39 and 48 on day 1.

With a cursed armor poppet held, a chestplate at its last point and a new helmet, four blows, the poppet and the helmet new each time: the chestplate saved each time, the poppet at 1, 2, 2 and 1 points used. Two points for one blow are a save inside a save: the item the curse damages is saved too.

The pack has X on two other keys, Accessorify's and a dragon's. With Keybind Fix Plus, which the pack ships, X still gets the rider off.

The log holds the six lines `patched Witchery 0.3.7`, and no error nor warning of this mod.

## Not verified

- How many mandrakes ripen awake: none ripened during the test meant to count them. Growing puts a mandrake back to sleep and a ripe one no longer ticks (read in the code), so many should ripen asleep, and breaking those wakes nothing.
- A dedicated server, a second player, and X without Keybind Fix Plus. The game gives a key to one action only, and its own key for loading a saved hotbar is X too (read in the code): that is why crouching gets off once the broom is down.

## Found beside, left as they are

- The worn hunger poppet is used up at once too, in the same way.
- A cursed armor poppet damages a random item without naming its slot: if that item breaks, the game stops (read in the code, not seen).
- An armor poppet can spend a point saving another poppet about to break.
