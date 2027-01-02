# R-14: the English texts of Legendary Monuments

Wildcrest's R-11, step E.5. The decision and its reasons are in ADR-016.

## Verified

The Wildcrest bench in French, Legendary Monuments 8.2 (its jar says 8.1-Love-for-All), Cobblemon 1.8.4, the branch's jar by its hash, the pack's French with 786 texts for these keys. Seen in the game:

- An advancement in the chat (`La sécurité des lacs`), and `118 texts of its advancements can be translated` in the log: the titles and descriptions of 59.
- Calyrex's first lines, the answers offered and two of its replies; the dialogues of Archie and Mustard, their names and buttons.
- The Arc Phone: the applications' names, a quest and its reward, the list of places, the key items, the upgrades.
- The Sanctuary's screen, and an urn's tooltip, its figures and its type included.
- Two platforms linked with the connector, whose name stays in English, in a French game.
- An urn and a lake guardian summoned, the urn's message in French; Zekrom, Kyurem, Zacian and Hoopa summoned from their double pedestals, which find their armor stand by its name.

The same bench in English: an advancement, an urn, a quest and Mustard's dialogue read as Legendary Monuments writes them.

Each new test was seen failing with a bug planted.

## Not verified

- A dedicated server, and a player without this mod: the fallback is the game's own, but no such run was made.
- Every message in the game: the list comes from the jar's classes and data, a sample was seen.
- Archie's and Maxie's lines after a battle: four of them hold an apostrophe their script does not escape, a fault of Legendary Monuments, and what the game shows then was not looked at.
