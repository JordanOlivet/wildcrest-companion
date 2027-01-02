# ADR-018: `/reload` finds WorldWeaver's biomes again

Date: 2027-01-02. Status: active.

## Context

WorldWeaver 21.0.13, the library of Better End, puts the biomes a mod registers through it in their tags each time the game loads the biome tags. It then forgets those biomes, as if a world loaded its tags once. A `/reload` loads the tags again and the biomes do not: WorldWeaver asks for what it forgot, gets nothing, and throws a null pointer. The game gives up the whole reload and keeps its former data, so a server owner must restart to change a datapack.

It happens with WorldWeaver alone, at each reload, in any pack (WorldWeaver's issues 14, 18, 22 and 34). Its author repaired it for Minecraft 1.21.6 and later in 2026, by keeping the biomes, and wrote that 1.21.1 is no longer supported: 21.0.13, of August 2024, is the last version for it.

## Decision

- One mixin, `WorldWeaverBiomeTagsMixin`: WorldWeaver no longer forgets its biomes once their tags are loaded. This is its author's own repair. WorldWeaver makes the list anew for each new biome registry, so another world never gets the former one's.
- It has its own configuration and plugin, `DatapackReloadMixinPlugin`, which applies it only while the method keeps its shape (`DatapackReloadShape`), as ADR-006 does.

## Rejected

- Skipping the step when the biomes are missing, as issue 34 proposes: the reload then succeeds, but WorldWeaver clears its tags at each reload, so a biome a mod registers through it would lose them without a word. No mod of Wildcrest registers one so (1,128 jars read, the nested ones included): there, both repairs give the same tags.
- A newer WorldWeaver: none exists for 1.21.1.

## Consequences

- A reload a mod asks for now succeeds too. In Wildcrest, Tumbleweeds runs one, once, when a world is created, and it failed until now.
- A reload has its own cost, which a pack did not see while it failed: in Wildcrest, the server stops for about 20 s and the game keeps about 2 GB more after the first one, no more after the next ones (`docs/journal/2027-01-02-datapack-reload.md`).
- WorldWeaver keeps one world's list of biomes, and through it that world's registries, until the next world is loaded: one world's, never more. It makes the list anew for another world by comparing the biomes it is asked for with the last ones; `DatapackReloadJarTest` holds that comparison.
- What a reload does not reload is the game's own rule: world generation, dimensions and the other registries still need the world opened again.
- A WorldWeaver that repairs this itself no longer has the call: the patch stays out, with a warning, and can be removed.
