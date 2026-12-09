# Planned libraries and 1.20.1 support

Result of PLAN.md step 1.7, redone for Minecraft 1.20.1 on 2026-12-10 (the project moved from 1.21.10 to 1.20.1). Re-check each library on its Modrinth page ("Versions" tab, filter Fabric and 1.20.1) **before first use**, then update this table.

| Library | Used for | 1.20.1 on Fabric | What was found |
|---|---|---|---|
| Fabric API | Base library (required) | **Confirmed**: `0.92.11+1.20.1` | Modrinth version pages for [0.92.11](https://modrinth.com/mod/fabric-api/version/xhLT3C5f), [0.92.9](https://modrinth.com/mod/fabric-api/version/hu6gukgT), [0.92.8](https://modrinth.com/mod/fabric-api/version/aLxYjsiv) and [0.92.6](https://modrinth.com/mod/fabric-api/version/UapVHwiP) list 1.20.1 on Fabric. A newer build may exist |
| Trinkets | Ring and amulet slots | **Confirmed**: `3.7.0` | [Modrinth](https://modrinth.com/mod/trinkets/version/z8ProfKL) lists 1.20 to 1.20.1 on Fabric and Quilt. Trinkets Updated is only needed for newer Minecraft versions |
| Cloth Config | Config screens | Not confirmed | Widely used on 1.20.1, but we did not check an exact version. Check Modrinth |
| GeckoLib | Animated mobs and NPCs | Not confirmed | Check Modrinth for a 1.20.1 Fabric build (the 4.x line is the one expected for 1.20.1) |
| Patchouli | Guidebook | Not confirmed | Check Modrinth or CurseForge for a 1.20.1 Fabric build |
| EMI | Recipe viewer | Not confirmed | Check the full version list on Modrinth |
| REI | Recipe viewer | Not confirmed | Check Modrinth |
| Accessories | Fallback for Trinkets | Not confirmed | Only needed if Trinkets causes problems |

## Decision

Only Fabric API is a dependency right now. No other library is added until its 1.20.1 build is confirmed and the step in `PLAN.md` that needs it is reached. If a library has no 1.20.1 build, replace it and record the decision in the Decisions log in `PLAN.md`.

## Note on 1.20.1 and Fabric

Many popular mods exist for 1.20.1, but a large share of them are **Forge** mods. Only Fabric builds work with this project. Always filter by Fabric when looking for compatible mods.
