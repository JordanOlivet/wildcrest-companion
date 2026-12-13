# ADR-007: the attribute modifiers Mekanism Fabricated cancels, given back through its own event

Date: 2026-12-13. Status: active.

## Context

Wildcrest's item tiers did nothing in play: a legendary iron sword read 6 attack damage, as a plain one, where its tier gives +20 % and +2 luck. The pack's R-6.4 found why, in the jars the pack ships.

- Vanilla gathers an item's attribute modifiers in two `ItemStack` methods, one by equipment slot, one by slot group. TieredZ 1.3.7 adds a tier's modifiers inside both, at their call to `EnchantmentHelper`; Thermoo 4.8.0 wraps their read of the item's modifiers to run its item attribute callback, through which Frostiful and Scorchful give armour its frost and heat resistance; Eternal Starlight 0.7.0 adds the modifiers of the accessories attached to an item at their return.
- Mekanism Fabricated 10.7.19 (MIT), a Fabric port of Mekanism, injects at the head of both methods (`mekanism.fabric.mixin.ItemStackAttributesMixin`), rebuilds the item's base modifiers through its own `ItemAttributeModifierEvent`, adds the enchantments' and always cancels. None of the three runs.
- In Wildcrest's bench, the same probe gave 7.2 attack damage, +2 luck and -2.0 heat resistance with Mekanism left out of the bench's copy, and 6.0, 0 and 0.0 with it.
- Mekanism posts its event on its own bus, `mekanism.neoshim.neoforge.common.NeoForge.EVENT_BUS`, for every item it rebuilds, before it cancels: anyone may add modifiers there.

The user chose to keep Mekanism and fix this in Wildcrest Companion (2026-12-13): "il a été créé exactement pour ce genre de cas".

## Decision

- Wildcrest Companion listens to Mekanism's `ItemAttributeModifierEvent` and adds, through its `addModifier`, what the cancel skipped. No mixin: the event is Mekanism's own public hook.
- Three sources, each a class loaded only when its mod is loaded:
  - TieredZ: the tier the item's `tiered:tier` component names, each attribute in each slot TieredZ's rule gives (a required slot always, an optional slot only when it is the item's preferred one), the modifier made by TieredZ's own `AttributeTemplate.applyModifiers`, so its id and amount stay TieredZ's. TieredZ asks its rule slot by slot; the event takes every slot at once, so `TierSlots` answers it for all, in plain Java.
  - Thermoo: its item attribute callback run as Thermoo's own mixin runs it (`ModifyItemAttributeModifiersImpl.invoke`), only on an item whose modifiers are not set on the stack itself, started from no modifier so only what the callback adds comes back.
  - Eternal Starlight: the modifiers of each accessory in the item's accessories component.
- The code compiles against stubs of the members it calls, with their exact signatures (ADR-003). A source whose mod no longer matches its stub throws a `LinkageError` at its first call: it is dropped then, with a warning that names it, and the others go on. The listener itself calls Mekanism's event through a stub, and Mekanism's bus runs it inside vanilla's methods with no catch: `GuardedListener` stops it for good at a `LinkageError`, with a warning, so a Mekanism update that changed its event costs the modifiers, never the game. Any other error is not caught.
- At launch, `MekanismShape` reads Mekanism's mixin class and mixin configuration with ASM: the configuration lists the mixin among its common ones, each of the two handlers is a cancellable injection at the head that cancels once, with no jump, switch or try block, and calls once a method of the mixin that makes and posts the event. The listener is registered only then, and the log says `restoring the attribute modifiers that Mekanism Fabricated <version> cancels: <sources>`; otherwise it warns and gives nothing back. A Mekanism that stopped cancelling runs the three mods' own code again, and a second copy of their modifiers would double them.
- `MekanismJarShapeTest` holds the shape against the jar in `WILDCREST_MODS_DIR`.
- The four mods are not added to `fabric.mod.json`'s store relations: ADR-005 lists there the mods whose code this mod patches, and this fix patches none; it acts only when they are installed.

## Rejected

- Taking Mekanism Fabricated out of the pack: the simplest fix, but the user keeps its machines and ores.
- A mixin on Mekanism's handler (through MixinSquared or a priority race at the head of the vanilla methods): a coupling to a merged mixin method's name, where the event is a hook Mekanism already offers.
- Calling TieredZ's own handler: it is a private method merged into `ItemStack` by TieredZ's mixin, not an API.
- A report to Mekanism Fabricated's author first: the user's call, for later (2026-12-13); the port is maintained by one person with little time.

## Consequences

- The modifiers come back on both sides: the server's attributes and the tooltips.
- Mekanism's `addModifier` refuses a second modifier with the same attribute and id, whatever its slot: a TieredZ attribute that names one slot both as required and as optional acts once there, and a Thermoo callback's modifier that shares an id with one of the item's own loses to it, where Thermoo's own merge keeps the callback's. Rare, and no Wildcrest item was seen doing it.
- The tooltip can show a tier's required slot that is not the item's preferred one, which TieredZ's own tooltip path leaves out: TieredZ applies the rule per slot group there, the first slot that fits only. The player's stats follow the per-slot path, which `TierSlots` matches.
- The listener runs each time an item's modifiers are gathered while Mekanism cancels: on each equipment change and each tooltip frame, the same work the three mods would do without Mekanism.
- An update of Mekanism, TieredZ, Thermoo or Eternal Starlight is checked against this decision: Mekanism through the shape check at launch, the others through their stubs and the `LinkageError` guard.
