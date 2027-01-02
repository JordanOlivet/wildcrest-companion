# ADR-017: six faults of Witchery's Fabric build, repaired

Date: 2027-01-02. Status: active. Extended the same day to every worn poppet and to the cursed armor poppet, on the user's word.

## Context

Witchery 0.3.7 is the last version for Fabric 1.21.1. Six things in it do not do what its own code or texts say, read in its jar for Wildcrest's R-45:

- **A mandrake wakes only on the world's first day.** The plant compares the hour of the day with the ticks counted since the world began.
- **Crouching throws the rider off the broom in flight.** The broom comes down while its rider crouches, and has its own key to leave it. Witchery holds the rule that keeps a crouching rider on, and nothing in its Fabric build asks it.
- **The armor poppet does not last its four saves.** Worn in its slot, it is taken off the player at the first save and a copy is worn down, which nothing keeps. Held in the hand it lasts, until its last point: Witchery asks the armor poppet to save any item about to break, itself included, and it calls itself without end: the server stops.
- **No other worn poppet lasts either.** The same search serves them all: the hunger poppet has four points and the vampiric one 128, and the first use takes them off. A look is enough: every five seconds, the curse of the corrupt poppet looks for a poppet to corrupt, and each look takes the worn one.
- **A cursed armor poppet can stop the server.** On each save it damages one of its owner's equipped items, drawn at random, the one it saves included, and does not say in which slot. When that item breaks, the game tells the players near which slot broke, and stops on a slot that is not there. With one damageable item on, its first save is enough. Neruina, which Wildcrest ships, catches the error when a monster struck the blow; without it the server stops.
- **A vampire stays at level 2.** What each level asks for is a table that starts at level 3. Level 2 has no line there, so a villager half drunk is never counted, and level 3 asks for five of them.

## Decision

Eight mixins, in their own configuration with the plugin `WitcheryFaultsMixinPlugin`, which applies each one only while the classes it relies on keep their shape (`WitcheryFaultsShape`), as ADR-006 does.

- `WitcheryMandrakeMixin`: both readings of the time become the hour of the day.
- `WitcheryBroomRiderMixin`, on the game's question whether a player wants to leave its mount: a yes goes through Witchery's own rule, until the broom is down: there, crouching gets the rider off. Witchery's key shares its default, X, with the game's key that loads a saved hotbar, and the game gives a key pressed to one action only: without a mod that shares keys, which Wildcrest has, a rider could otherwise stay on the broom with no way off. `WitcheryBroomHintMixin`, on the client: the line shown on mounting names Witchery's key instead of the crouch key, which no longer works in flight. Both ask for Witchery's key to exist.
- `WitcheryWornPoppetMixin`: the search gives the worn stack itself and leaves it in its slot, whatever the poppet. What uses a poppet wears down the stack it is given, so a worn one now lasts as a held one does, and a look takes nothing. `WitcheryArmorPoppetMixin`: while a poppet wears down, one of the same kind is not asked, so it breaks on its fourth save. The guard holds for the wear alone: a cursed armor poppet then damages another item of its owner, which can still be saved. The second is needed by the first.
- `WitcheryVampiricPoppetMixin`: the vampiric poppet answers once to a blow. It hurts the player it is bound to, always the one who has it on, before it wears down. Left in its slot, it is found again for that second blow, and for the next: a strong blow just after a weak one, in hard difficulty and without armor, went on without end. Held in the hand, it already did. The three patches apply together, or none does.
- `WitcheryCursedArmorPoppetMixin`: the item the curse damages is given its slot, the one that holds it, so it breaks as any other, and the message to the player names it, not the air it leaves. The item being saved is left out of the draw (the user, 2027-01-02): the curse strikes before that item is made whole, and could break the very item its poppet saves after spending the poppet's other points on it. It is known by its wear, at its end until the poppet has answered. With no other item to damage, the save is a plain one, by Witchery's own rule.
- `WitcheryVampireLevelsMixin`: the table gets a line for level 2. It follows the others, where level N asks for the torn page N - 1: page 1. Witchery's conditions for level 3 stay whole: page 2, and five villagers drunk to half.

## Rejected

- A list of the poppets to repair. The fault is in the search they share, and the curse's look takes any of them.
- Waking the ripe mandrakes: a ripe plant no longer ticks, so it stays as it was when it ripened. Whether every ripe mandrake should wake by day is a choice of play, not a fault of the code.
- A level 2 with no page asked: a vampire without page 1 has no page 2 either, and cannot reach level 3.
- Witchery's rule alone, with its key as the only way off: see the key shared with the game's above (found by the review).

## Consequences

- A player who breaks a mandrake that is awake meets it. Before, this happened on the first day only.
- A rider leaves the broom with Witchery's key, X unless the player changed it, or by crouching once it is down.
- On a server with this mod, a player without it still reads that the crouch key gets off: true on the ground only.
- Another poppet about to break is still saved by the armor poppet, as Witchery ships it. This now holds for a worn death poppet with an armor poppet in the hand: before, the armor poppet spent its point and the death poppet was lost all the same.
- A worn vampiric poppet lasts its 128 points, and does what a held one did. Witchery only finds one bound to its own wearer: it halves their damage when they wear Witchery's outfit, can hurt them a second time when they do not, and adds half the damage once cursed.
- Witchery counted on the search to take off a spent voodoo poppet. Nothing reaches that code in 0.3.7, and the poppet slot refuses a voodoo poppet.
- The pack gave level 3 by a quest's reward. It is not needed once this is released, and does no harm meanwhile: it acts on a level 2 vampire only.
- A Witchery that repairs one of these itself leaves nothing for its patch to do: the hour of an hour is itself, and a table with a level 2 is kept.
