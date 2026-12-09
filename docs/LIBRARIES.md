# Planned libraries and 1.21.10 support

Result of PLAN.md step 1.7. Checked on 2026-12-09 by searching Modrinth and the Fabric docs from a machine that could not download anything, so most entries are **not confirmed**. Re-check each library on its Modrinth page ("Versions" tab, filter Fabric and 1.21.10) **before first use**, then update this table.

| Library | Used for | 1.21.10 on Fabric | What was found |
|---|---|---|---|
| Fabric API | Base library (required) | **Confirmed**: `0.135.0+1.21.10` | [Modrinth page](https://modrinth.com/mod/fabric-api/version/qNm2IWMn) lists Minecraft 1.21.10 only |
| Cloth Config | Config screens | Not confirmed | Search returned many mods that depend on it, but no direct version page. Check Modrinth |
| GeckoLib | Animated mobs and NPCs | Not confirmed | [5.4.4](https://modrinth.com/mod/geckolib/version/5.4.4?dep=1) lists 1.21.11 only. Another GeckoLib version may cover 1.21.10 |
| Patchouli | Guidebook | Not confirmed | No usable result. Check Modrinth or CurseForge |
| Trinkets Updated | Ring and amulet slots (**our choice**) | Yes, per the project owner (not yet verified by us) | The original [Trinkets](https://modrinth.com/mod/trinkets) stops at 1.21.1. Trinkets Updated is a continuation with the same purpose for newer versions ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/trinkets-updated)). Confirm the exact version and mod id before first use |
| Accessories | Ring and amulet slots (Trinkets alternative) | Not confirmed | No usable result. Check [CurseForge](https://www.curseforge.com/minecraft/mc-mods/accessories) or Modrinth |
| EMI | Recipe viewer | Not confirmed | Page found lists 1.21 only. Check the full version list |
| REI | Recipe viewer | Not confirmed | No usable result |
| YACL (Yet Another Config Lib) | Alternative to Cloth Config | Likely yes | A [`3.8.1+1.21.10` Fabric](https://modrinth.com/mod/yacl/version/3.8.1+1.21.10-fabric) version page exists |

## Decision

Only Fabric API is a dependency right now. No other library is added until its 1.21.10 build is confirmed and the step in `PLAN.md` that needs it is reached. Accessory slots use **Trinkets Updated**, not the original Trinkets (which has no 1.21.10 build). If a library has no 1.21.10 build, replace it (for example Cloth Config with YACL) and record the decision in the Decisions log in `PLAN.md`.
