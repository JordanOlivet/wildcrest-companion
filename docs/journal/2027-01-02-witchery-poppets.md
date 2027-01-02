# R-17: worn poppets, and the cursed armor poppet

The follow-up of R-15. The decision and its reasons are in ADR-017.

## Verified

The Wildcrest bench, Witchery 0.3.7, the same commands with the jar of R-15 (before) and this branch's (after), each by its hash. Each poppet is bound to the player and put in its slot through the accessories screen.

| What is done | Before | After |
|---|---|---|
| A hunger poppet worn, struck by starvation five times | saved once, the poppet gone | saved four times, the poppet at 1, 2, 3 points used, then gone; hurt the fifth time |
| The same, held in the hand (control) | saved four times | not run: nothing changed there |
| A vampiric poppet worn, three blows | gone at the first | 1, 2, 3 points used of 128 |
| A death poppet worn, killed twice | brought back once, the poppet gone | the same: it has one point |
| A death poppet worn, the curse of the corrupt poppet, 130 ticks, no blow | gone | still worn |
| An armor poppet worn, a chestplate at its last point broken five times | saved four times (R-15) | the same |
| A cursed armor poppet held, a chestplate at its last point the only other item, a husk strikes | the error `because "slot" is null`; the chestplate and the poppet gone | no error; the chestplate saved, the poppet at 1 point used |
| The same without Neruina | the server stops, `Ticking entity` in the crash report | not run |
| The same by the command `damage`, three times | the error each time, the chestplate and the poppet gone | no error; saved each time, the poppet at 1 point used |
| The same with a helmet at its last point too, six times | the error each time, one of the two broken and the poppet gone | no error; both saved each time, the poppet at 2 points used: one for each |
| The same with the poppet at its last point too, four times | not run | no error; the chestplate saved and the helmet broken each time, the poppet gone; the message names the helmet |
| A vampiric poppet worn, hard difficulty, no armor, 40 health: 1 damage, then a monster's blow of 7 in the same instant | the poppet gone at the first | 19.8 health left, 2 points used |

The last line comes from the review. With the worn poppets left in their slot and nothing more, that blow stopped the server with a StackOverflowError, seen in the bench: the vampiric poppet hurts its own wearer, and was found again for each of those blows. Its guard was added then, and every line above run again.

The lines of the cursed armor poppet were run once more after the user's choice that the curse spares the item being saved (2027-01-02). The three lines of the command ran on the final jar. The husk's ran on the build just before it, which differs by the name in the message alone: on the final jar the husk killed the player before the reading, with no error in the log. It ran again on 0.3.8's jar, the player given 100 health: three husks, no error, the chestplate saved each time, the poppet at 1 point used. Without it, the curse broke that very item, or spent the whole poppet on it.

Wildcrest ships Neruina, which catches the error of a monster's turn: there, the server goes on. The game itself catches a command's. Without Neruina, nothing does.

The after log holds the eight lines `patched Witchery 0.3.7`, no `"slot" is null`, and no error nor warning of this mod.

## Not verified

- A dedicated server, and a second player who sees an item break.
- A worn vampiric poppet up to its last point, and one worn with Witchery's outfit, where it halves the damage (read in the code).
- The same endless blow with a vampiric poppet held in the hand, as Witchery ships it (read in the code).
- The first column of the last line (read in the code: any first use takes a worn poppet off).
- A worn death poppet saved by an armor poppet held in the hand (read in the code).

## Found beside, left as they are

- The curse's messages have no text in Witchery: without a resource pack that gives one, a player reads keys such as `curse.witchery.corrupt_poppet.armor_effect`.
- The voodoo protection poppet protects from nothing: no code of Witchery's Fabric build uses it (read in the code).
- A vampiric poppet is only found when bound to the player who wears or holds it, so it never sends the damage to somebody else (read in the code).
