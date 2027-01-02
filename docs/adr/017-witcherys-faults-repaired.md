# ADR-017: four faults of Witchery's Fabric build, repaired

Date: 2027-01-02. Status: active.

## Context

Witchery 0.3.7 is the last version for Fabric 1.21.1. Four things in it do not do what its own code or texts say, read in its jar for Wildcrest's R-45:

- **A mandrake wakes only on the world's first day.** The plant compares the hour of the day with the ticks counted since the world began.
- **Crouching throws the rider off the broom in flight.** The broom comes down while its rider crouches, and has its own key to leave it. Witchery holds the rule that keeps a crouching rider on, and nothing in its Fabric build asks it.
- **The armor poppet does not last its four saves.** Worn in its slot, it is taken off the player at the first save and a copy is worn down, which nothing keeps. Held in the hand it lasts, until its last point: Witchery asks the armor poppet to save any item about to break, itself included, and it calls itself without end: the server stops.
- **A vampire stays at level 2.** What each level asks for is a table that starts at level 3. Level 2 has no line there, so a villager half drunk is never counted, and level 3 asks for five of them.

## Decision

Six mixins, in their own configuration with the plugin `WitcheryFaultsMixinPlugin`, which applies each one only while the classes it relies on keep their shape (`WitcheryFaultsShape`), as ADR-006 does.

- `WitcheryMandrakeMixin`: both readings of the time become the hour of the day.
- `WitcheryBroomRiderMixin`, on the game's question whether a player wants to leave its mount: a yes goes through Witchery's own rule, until the broom is down: there, crouching gets the rider off. Witchery's key shares its default, X, with the game's key that loads a saved hotbar, and the game gives a key pressed to one action only: without a mod that shares keys, which Wildcrest has, a rider could otherwise stay on the broom with no way off. `WitcheryBroomHintMixin`, on the client: the line shown on mounting names Witchery's key instead of the crouch key, which no longer works in flight. Both ask for Witchery's key to exist.
- `WitcheryWornPoppetMixin`: for the armor poppet alone, the worn stack itself is worn down, in its slot. `WitcheryArmorPoppetMixin`: while a poppet wears down, one of the same kind is not asked, so it breaks on its fourth save. The guard holds for the wear alone: a cursed armor poppet then damages another item of its owner, which can still be saved. The second is needed by the first, so both apply or neither does.
- `WitcheryVampireLevelsMixin`: the table gets a line for level 2. It follows the others, where level N asks for the torn page N - 1: page 1. Witchery's conditions for level 3 stay whole: page 2, and five villagers drunk to half.

## Rejected

- Changing the other poppets. The hunger poppet has four points too and is used up at once when worn, in the same way. Nobody asked for it, and the pack's quest says it works once.
- Waking the ripe mandrakes: a ripe plant no longer ticks, so it stays as it was when it ripened. Whether every ripe mandrake should wake by day is a choice of play, not a fault of the code.
- A level 2 with no page asked: a vampire without page 1 has no page 2 either, and cannot reach level 3.
- Witchery's rule alone, with its key as the only way off: see the key shared with the game's above (found by the review).
- Repairing the cursed armor poppet: it damages a random item without naming its slot, and the game stops when that item breaks. It is another fault, read in the code and not seen.

## Consequences

- A player who breaks a mandrake that is awake meets it. Before, this happened on the first day only.
- A rider leaves the broom with Witchery's key, X unless the player changed it, or by crouching once it is down.
- On a server with this mod, a player without it still reads that the crouch key gets off: true on the ground only.
- Another poppet about to break is still saved by the armor poppet, as Witchery ships it.
- The pack gave level 3 by a quest's reward. It is not needed once this is released, and does no harm meanwhile: it acts on a level 2 vampire only.
- A Witchery that repairs one of these itself leaves nothing for its patch to do: the hour of an hour is itself, and a table with a level 2 is kept.
