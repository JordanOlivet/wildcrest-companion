# R-16: `/reload` works again with WorldWeaver

Wildcrest's R-46. The decision and its reasons are in ADR-018.

## The fault

Wildcrest's own logs of 2026-12-01 and 2026-12-05 already hold it, at the creation of a world: it is older than the work it was found in. WorldWeaver 21.0.13 alone causes it, whatever the datapacks.

## Verified

The Wildcrest bench, WorldWeaver 21.0.13, Better End 21.0.11, the same world and the same commands with 0.3.7's jar (before) and the branch's jar by its hash (after).

| What is done | Before | After |
|---|---|---|
| `/reload`, nothing changed | fails, `NullPointerException` in `onBootstrapTags` | goes through |
| `/reload` in all, in that world | 4 of 4 fail | 6 of 6 go through |
| An item added to a tag, a loot count changed from 9 to 5, a recipe removed, a function added, then `/reload` | none applies | the four apply |
| The four files put back, `/reload` | not applicable | the former loot, recipe and tag are back, the function is gone |
| Crystal Mountains, Foggy Mushroomland and Plains against six biome tags | right | right after six reloads |
| The nearest Crystal Mountains by their tag, and the nearest structure an Eye of Ender finds | not run | both found |
| A world made through the game's own screen: Tumbleweeds' reload at its creation | fails (the logs of December) | goes through; the 8 datapacks left off stay off |
| New terrain in the outer End after two reloads | not run | several of Better End's biomes, no error |
| A second world opened in the same game, `/reload` in it | fails | goes through |

After a reload the game counts 2 recipes and 2 advancements more than at the world's start, always the same number: 24,397 for 24,395, 24,606 for 24,604. Which ones was not found.

## What a reload costs in Wildcrest

Single player, 8 GB of memory for the game.

- The server stops for 7 to 8 s. Advanced Loot Info then works out its 19,344 pages on the same thread, 11 to 14 s more. Reloads that follow each other wait for it: 22 to 24 s, and once ModernFix's watchdog logged a tick over 40 s.
- The memory in use after a full collection, in MB:

| | 0.3.7's jar | The branch's jar |
|---|---|---|
| World open | 4,237 | 4,247 |
| After one reload | 5,505 (it failed) | 6,191 |
| After two, then three | not run | 6,067, 6,290 |
| A second world open | 5,952 | 6,675 |
| After one reload in it | 6,383 (it failed) | 6,723 |

- The first world's server stays in memory once a second one is open, with both jars: the pack keeps it, not this mod.
- In a longer game with the branch's jar (a world made, three reloads, the End explored, then a second world), the memory was full, 7,382 MB in use after a full collection, and the reload in the second world took about 90 s. That game was not run with 0.3.7's jar, where no reload goes through: in the shorter one above, the same reload took 55 s, Advanced Loot Info's pages included, and failed after 3 s with 0.3.7's.

## Not verified

- A dedicated server, and several players: the freeze above is then everyone's.
- What the longer pause at a world's creation amounts to: no world was made with both jars on one seed.

## Seen beside

- A world made by Rehearsal's `world <name> create` command records no list of datapacks left off, so its first reload turns on all eight: a limit of that test command, not of the game's own screen.
