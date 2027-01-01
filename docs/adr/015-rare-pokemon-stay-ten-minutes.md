# ADR-015: a rare wild Pokémon stays ten minutes

Date: 2027-01-01. Status: active.

## Context

CobbleTracker announces a legendary 32 to 80 blocks from a player, and Cobblemon removes it soon after. Cobblemon 1.8.4 has one rule for every wild Pokémon, `CobblemonAgingDespawner.shouldDespawn`: from 32 blocks of the nearest player on, a creature older than 600 ticks can leave, the sooner the farther it is, and at 3,600 ticks it leaves for sure. A player who reads the announcement has less than three minutes to come within 32 blocks.

The ages and distances of Cobblemon's config rule all wild Pokémon: raised, they fill the world with common ones. CobbleTracker neither marks its creatures nor has a setting for their stay.

## Decision

- One mixin, `CobblemonDespawnerMixin`, on the rule's answer: when Cobblemon is about to remove a wild Pokémon that is shiny or has the label `legendary`, `mythical`, `ultra_beast` or `paradox`, and it is younger than 12,000 ticks, it stays. From then on, Cobblemon's rule is alone again.
- The creature itself decides, not CobbleTracker's list of live spawns: a creature another mod summons stays too, and nothing depends on CobbleTracker's private state.
- Nothing is written on the creature, so nothing has to be taken back.
- It has its own configuration and plugin, `RareStayMixinPlugin`, which applies it only while Cobblemon's classes keep their shape (`RareStayShape`), as ADR-006 does.
- No setting: the modpack is the only user, and ten minutes is the user's choice (2027-01-01), the shiny ones too (2027-01-02).

## Rejected

- A datapack function in Wildcrest that sets `PersistenceRequired` on these species and takes it back after ten minutes: it searches the entities all the time and rewrites a Pokémon's whole data. One missed removal leaves the creature in the world for good.
- Cobblemon's config, for the reason above.

## Consequences

- Cobblemon does not save a creature's age: one whose chunk is unloaded, or the game restarted, has ten minutes again when it is loaded.
- A creature left behind by players who go far stays in its chunk when it is saved before ten minutes, and waits there for the next visitor.
- Cobblemon asks the rule each tick for each wild Pokémon. The patch reads the creature's rarity only when the answer is to remove it; on any other answer it adds one test.
