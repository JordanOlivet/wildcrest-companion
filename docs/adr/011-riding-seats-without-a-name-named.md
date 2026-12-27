# ADR-011: Cobblemon's riding seats without a name get the name Cobblemon means them to have

Date: 2026-12-27. Status: active. Amends ADR-010.

## Context

Cobblemon 1.8.4 places a rider on the locator of the mount's model that has the seat's name. A seat whose data gives no name is meant to be called `seat_<rank>`: the constructor of `RidingProperties` does it. But Gson reads the species files, and it makes the object with the constructor without arguments, then writes the fields: the name stays empty. The server sends that empty name, the client finds no such seat or locator, and `PokemonClientDelegate.positionRider` returns without placing the rider, who stays at the mount's feet.

Run on Cobblemon 1.8.4's own classes: two seats without a name read by Gson are called `""` and `""`; the constructor calls the same two `seat_1` and `seat_2`.

Cobblemon's own species name all their seats, so it does not show there. None of the 279 seats of Cobblemon Journey Mounts 1.7.2 has a name, and 342 of its 343 models have a `seat_<rank>` locator.

## Decision

- One mixin, `CobblemonRidingPropertiesMixin`, on `RidingProperties.getSeats()`: when a seat's name is empty, the seats are replaced, once, by those Cobblemon's own constructor makes of them. It acts where the server runs, or the client in single player: the server sends each rider's seat by its name. A remote client needs nothing, since it builds its seats with that constructor. The mixin is listed for both sides, as single player needs it on the client.
- It holds for every mod and datapack that leaves a seat without a name, not for Cobblemon Journey Mounts alone.
- It has its own configuration and plugin, `MountSeatsMixinPlugin`, which applies it only while Cobblemon's class keeps its shape (`MountSeatsShape`), its constructor's `seat_<rank>` and the name's getter of `Seat` included, as ADR-006 does.
- What the plugins of the patches that apply where they fit share is in one base class, `OptionalPatchPlugin`.
- ADR-010 says that the riding data of Cobblemon Journey Mounts gives offsets from its own seat, so that the two go together. Cobblemon 1.8.4 reads no offset: `Seat` holds a locator, a condition, pose animations and `handsBusy`, and nothing else. The seat's place comes from the model alone. ADR-010's decision holds: the mod's seat bone is what places the rider.

## Rejected

- A datapack with Cobblemon Journey Mounts' 276 species files and the names added: its MIT licence allows it, but the copies would have to be made again at each update of the mod, and they repair no other mod.
- A Gson adapter for `RidingProperties`: it would have to be registered in the builder of Cobblemon's species loader, a longer call to patch than a getter.

## Consequences

- Two seats of a mount without a name were equal, and seats are the keys of the map of the riders: such a mount took one rider. Named, it takes one per seat. Two mounts of Cobblemon Journey Mounts 1.7.2 have two seats: Mantine's model has both locators, Cloyster's has `seat_1` only, so a second rider on Cloyster is accepted and stays at its feet.
- A species file that writes a null name or null conditions keeps its mount as it is: Cobblemon's constructor refuses them.
- A Cobblemon that names the seats itself leaves nothing for the mixin to do: it can then be removed.
- A seat placed badly in a model of Cobblemon Journey Mounts now shows, where the rider was at the feet before.
