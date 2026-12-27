# ADR-013: Charm's kiln opens, whatever mod starts first, and counts a shift-click

Date: 2026-12-27. Status: active.

## Context

Charm 7.0.42-forked's kiln asks for `RecipeBookType.KILN`, a value Charm adds to the game's enum. Its mixin on the enum reads the values to add from a list, and Charm's features fill that list as they start. The game runs the enum's initializer once, at its first use.

In the Wildcrest pack, Aether starts before Charm and names the enum from its own entry point: the enum loads while Charm's list is empty, `KILN` never exists, and each right-click on a kiln throws `No enum constant ... RecipeBookType.KILN`. No screen opens. Seen in the bench by a trace of the list's reader: the list was `[]`, the caller `AetherRecipeBookTypes`, from `Aether.onInitialize`.

The kiln also gives its advancement, `charm:kilns/fired_item`, on a plain click on the result slot only: an item taken with a shift-click does not count, which would leave a quest tied to it undone.

## Decision

- `CharmRecipeBookTypesMixin`, on `CommonRegistry.recipeBookTypeEnums()`: the list the enum reads always holds both names Charm writes there, `woodcutter` then `kiln`, in the order Charm writes them when it starts first. Charm's own mixin still makes the values. When Charm started first, the names are there already and nothing is added.
- `CharmKilnMenuMixin`, on the kiln menu's click: a shift-click on a filled result slot gives the advancement, through Charm's own call.
- Both are listed for both sides, in their own configuration with the plugin `CharmKilnMixinPlugin`, which applies each one only while the class it changes keeps its shape (`CharmKilnShape`), as ADR-006 does.

## Rejected

- Running Charm's start earlier: it registers all of Charm's content, and the order of the registries would change for the whole pack.
- Making the kiln's menu ask for the furnace's type: the kiln would then share the furnace's recipe book settings, and Charm would go on writing the kiln's names of settings over the crafting table's.
- Adding the kiln's name alone: Charm registers the woodcutter's type whatever its configuration turns off. Without that value it falls back on the crafting table's, whose saved settings then take the woodcutter's names; and a side where the enum loads early would hold one value less than a side where Charm starts first.
- Counting the other ways to take a fired item (a number key, the drop key): not asked for, and a swap can be refused by the game.
- The recipe book's tabs on the client (`RecipeBookCategories`), which Aether loads too early in the same way: Charm falls back on the crafting tabs, and in the pack EMI takes the recipe book's place, on the kiln as on the furnace.

## Consequences

- The game writes the settings of every recipe book type to the network in the enum's order: a server and its players need the same set of values, so this mod on both sides or, as before it, an enum loaded at the same moment on both.
- A shift-click with a full inventory gives the advancement though the item stays, as Charm's plain click does with an empty slot.
- A fired item taken with a number key or the drop key still gives no advancement; the next one taken with a click does.
- With Charm loaded and its kiln turned off, the enum has values nothing uses, as when Charm starts first.
- A Charm that adds its values itself, whatever the order, leaves nothing for the first mixin to do: it can then be removed.
