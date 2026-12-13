# R-6: the attribute modifiers Mekanism Fabricated cancels, given back

## Plan (validated by the user on 2026-12-13)

- Goal: TieredZ's tier bonuses, the frost and heat resistance Frostiful and Scorchful give armour through Thermoo, and Eternal Starlight's accessories act in Wildcrest, Mekanism Fabricated kept.
- Approach: listen to Mekanism's own `ItemAttributeModifierEvent` and add what its cancel skips; stubs of the members called (ADR-003); a shape check of Mekanism's mixin read with ASM at launch, so nothing is given twice once Mekanism stops cancelling; each source loaded only when its mod is.
- Tests: unit tests for TieredZ's slot rule, the sources' guard and the shape check, the shape check against the pack's Mekanism jar; the Wildcrest bench with the built jar for the end-to-end.
- The user's decisions: in 0.3.0, not released yet; Eternal Starlight's accessories included; no report to Mekanism Fabricated's author for now (its port is maintained by one person with little time).

## Found

- The cause was found in the Wildcrest modpack's R-6.4 (its journal `docs/journal/2026-12-12-r6-4-balance.md`): Mekanism Fabricated 10.7.19's `ItemStackAttributesMixin` injects at the head of `ItemStack`'s two methods that gather an item's attribute modifiers, rebuilds the base ones through its event, adds the enchantments' and always cancels. TieredZ's injection further down, Thermoo's wrap of the modifiers' read and Eternal Starlight's injections at the return never run.
- Mekanism posts `ItemAttributeModifierEvent` on `mekanism.neoshim.neoforge.common.NeoForge.EVENT_BUS` for every item it rebuilds, before it cancels, and the event has `addModifier(Holder<Attribute>, AttributeModifier, EquipmentSlotGroup)`. Read with `javap` from the 10.7.19 jar (MIT).
- TieredZ 1.3.7 adds, for a slot asked: a template's modifier when the slot is one of its required slots, or one of its optional slots and the item's preferred slot (`Tiered.isPreferredEquipmentSlot`: an armour piece's own slot; the main hand, or both hands for bows, crossbows and its main-offhand tag, for the rest). Its `AttributeTemplate.applyModifiers(EquipmentSlot, BiConsumer)` makes the modifier, id `<name>-<slot>`, and is public.
- Thermoo 4.8.0 runs `ModifyItemAttributeModifiersImpl.invoke(stack, modifiers)` only when the stack's component patch has no `attribute_modifiers` entry. Frostiful's `ResistanceComponentBuilder` and Scorchful's `HeatResistanceModifier` listen to that callback.
- Eternal Starlight 0.7.0 adds, at the return of both methods, the modifiers of each stack in the item's `eternal_starlight:accessories` component that carries an `eternal_starlight:accessory` component; its pearl necklace gives +3 oxygen bonus to a chestplate.
- The game's integrated server failed once at the player's join, in a game started for the probe: Sawmill 1.7.2's `RecipeSorter.refreshIfNeeded` threw `IllegalStateException: Accept exceeded fixed size of 467` ("Couldn't place player in world", 22:50). Outside this work; a restart ran clean.

## Done

- Stubs of the members called in Mekanism Fabricated, TieredZ, Thermoo and Eternal Starlight, with their exact signatures; the stubs' source set now compiles against the game, since those members take and give its types.
- `attributes/`: `TierSlots` (TieredZ's rule answered for every slot at once), `MekanismContract` and `MekanismShape`, `RestoredModifiers` (drops a source that throws a `LinkageError`), `TieredSource`, `ThermooSource`, `EternalStarlightSource`, and `AttributeRestoration`, started from `WildcrestCompanion.onInitialize`.
- ADR-007; `CLAUDE.md` (test levels, the hot path, the architecture); the README; the store listing; the description in `gradle.properties`; the roadmap.

## Verified

- Unit tests, with `WILDCREST_MODS_DIR` on the pack's mods folder: `TierSlotsTest` 4, `RestoredModifiersTest` 2, `MekanismShapeTest` 7, `MekanismJarShapeTest` 1, all passing, with the suites before them.
- Each new test seen failing on a planted bug, three runs with the files restored after each: the preferred-slot test dropped, the dedup dropped, the required slots filtered by preference, the guard's removal skipped, a `break` after the first source, the configuration check, the cancel count, the branch check, the head check (TAIL instead of HEAD, which also failed the jar test), the event check, the handler count.
- The built jar's calls use the jars' own intermediary descriptors (`javap` of the remapped jar: `Tiered.TIER:Lnet/minecraft/class_9331;`, `ModifyItemAttributeModifiersImpl.invoke:(Lnet/minecraft/class_1799;Lnet/minecraft/class_9285;)Lnet/minecraft/class_9285;`), and no stub is in it.
- Wildcrest's bench, the template world of 2026-12-13 01:35, the built jar swapped for the pack's in the bench's copy only, Mekanism Fabricated 10.7.19 loaded. At launch: `restoring the attribute modifiers that Mekanism Fabricated 10.7.19+fabric.0 cancels: TieredZ, Thermoo, Eternal Starlight`. Then, with `attribute @s <attribute> get`:

| Item | Pack's jar, Mekanism (control) | Built jar, Mekanism | No Mekanism |
|---|---|---|---|
| Plain iron sword: attack damage, luck | 6.0, 0.0 | 6.0, 0.0 | 6.0, 0.0 |
| Iron sword of `legendary_melee_1`: attack damage, luck | 6.0, 0.0 | 7.200000017881393, 2.0 | 7.200000017881393, 2.0 |
| Iron chestplate of `legendary_armor_1`: armour, max health | 6.0, 20.0 | 8.0, 24.0 | 8.0, 24.0 |
| Full leather armour: frost, heat resistance | 0.0, 0.0 | 0.0, -2.0 | 0.0, -2.0 |
| Iron chestplate, then with a pearl necklace in its accessories: oxygen bonus | 0.0, 0.0 | 0.0, 3.0 | 0.0, 3.0 |

- The tooltip of the legendary sword with the built jar shows 7.2 Attack Damage, +15% Crit Chance and +2 Luck, as without Mekanism.
- The count of log lines holding "exception" or "error" was 848 with the built jar, 847 in the control game.

## Not verified

- The hot path's cost: not measured. The listener runs at each gathering of an item's modifiers while Mekanism cancels; it does the work the three mods do themselves without Mekanism.
- A dedicated server: the bench runs the integrated one.
- Mekanism's own items' modifiers with the listener on: the listener only adds, but no Mekanism item was looked at.
