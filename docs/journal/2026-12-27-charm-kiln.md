# R-11: Charm's kiln opens

Wildcrest's R-54. The decision and its reasons are in ADR-013.

## Plan

- Goal: a right-click on Charm's kiln opens it in the Wildcrest pack, and a fired item taken with a shift-click gives Charm's advancement, which the pack's quest waits for (the user, "go", over a note in the quest's text).
- Approach: complete the list Charm's enum mixin reads, whenever it is read; call Charm's own advancement on a shift-click. Both applied only where they fit.
- Tests: unit, plus the shape check against the pack's Charm jar; the bench for the rest.
- Risk: a later Charm of another shape leaves the patches out, with a warning.

## Found

- The error, `No enum constant ... RecipeBookType.KILN`, comes from the order of the mods, not from a setting: a diagnostic jar that traced the readers of Charm's lists showed the list of types read empty, from `Aether.onInitialize` through `AetherRecipeBookTypes`, before Charm started.
- The list of the client's recipe book tabs is read empty too, from `AetherClient.onInitializeClient`. Left as it is: in the pack, EMI takes the recipe book's place, on the kiln and on the furnace alike (seen on captures of both).
- With the type added, the kiln opens and fires sand in 100 ticks, two in a row, with one coal.
- Charm gives `charm:kilns/fired_item` on a plain click only: seen given by a plain click and not by a shift-click, with the diagnostic jar.
- Charm registers the types of features its configuration turns off: the woodcutter's is missing as the kiln's was (found by the review).

## Verified

- Each new or changed test was seen failing, with faults planted in the code and the resources it covers, the files restored after: 11 failures, then 1 for the store relation, then 4 for the tests the review changed, then 1 for the jar test the second pass tightened.
- Unit tests with `WILDCREST_MODS_DIR`: 150 run, none skipped, none failed.
- Bench, this branch's jar (its hash compared), Charm 7.0.42-forked, Aether 1.5.11: at launch, both `patched Charm 7.0.42-forked: ...` lines and `adding Charm's recipe book types, read before Charm registered them: [woodcutter, kiln] instead of []`; the kiln opened at each right-click, no `No enum constant` in the log.
- Same run: sand fired to glass, taken with a shift-click: the advancement given; a shift-click on the empty slot: not given; a plain click: given.
- An earlier run beside a Gradle build proved nothing on the shift-click: the server lagged and the sand was not fired yet when it was clicked. The probe now waits for the glass.

## Not verified

- A dedicated server, and a client whose enum loads at another moment than the server's.
- A Charm that starts first (a pack without Aether): the unit tests hold that the list is then left as it is.
- The woodcutter turned on.

## Review

One review by an agent without the author's context, on the diff before the last bench. No bug found. Fixed: Charm's two types are added, in Charm's order, instead of the kiln's alone; the shape check also holds the feature's field the mixin reads; the jar test holds Charm's mixin on the enum and the two names; two sentences of the ADR were wrong. A second, light pass on those fixes found no bug; the jar test now holds that each name is written in the list, and the contract says what no test checks, the names' order and the result slot. Kept: a fired item taken with a number key or the drop key gives no advancement (ADR-013).

Charm also gives the advancement on a plain click on the empty result slot, seen in the bench: its own behaviour, left as it is.
