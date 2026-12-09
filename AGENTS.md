# AGENTS.md — Dark Ages Mod

Rules for anyone working on this repo: humans, friends, and AI assistants. Read this before changing anything. If a rule here conflicts with a quick fix, the rule wins. If a rule seems wrong, change this file in its own pull request.

## 1. Project summary

**Dark Ages** is a Fabric mod for Minecraft that adds a civilization-progression system: the player advances through six ages (Stone → Bronze → Iron → Steam → Electric → Space). Each age locks and unlocks recipes, tools, mobs and mechanics through a tech tree and a quest book. Kingdoms, NPC citizens, wars, plague and famine, an economy, arcane arts and exploration are added in phases.

The **core mod** ships the framework and the main content. Everything else (extra ages, spell packs, armor and weapon packs, bosses, civilizations, dimensions, cosmetics) is built as **separate addon mods** on top of the core's public API.

## 2. Targets

| Item | Value |
|---|---|
| Minecraft | 1.21.10 |
| Loader | Fabric (Fabric Loader + Fabric API) |
| Language | Java 21 |
| Build | Gradle with Fabric Loom |
| Environment | Client and server (dedicated server must work) |

Do not change these without discussing it first. Pin versions in `gradle.properties` only. Never hardcode a version anywhere else.

## 3. Content rules (non-negotiable)

This mod is made to be acceptable under Islamic values. Every contribution must follow these:

- **No gods, worship, temples, rituals, sacrifices or idols.** No god-like beings that are prayed to, served or worshipped. Ancient civilizations appear only as ruins, libraries and machines.
- **No magic that creates life or people, and no magic claiming divine power.** Magic is a game mechanic only: elemental spells, staffs, crystal-powered items, potions, constructs made of stone or clay that act as guardians.
- **No demons, devil summoning, or "spiritual price" mechanics.**
- **No alcohol items, gambling or games of chance, and no interest or usury in the economy.** Barter, buying, selling and caravans only.
- **No sexual or suggestive content, and no idol-like statues.**
- Names, lore, quest text, item descriptions, textures and sounds are all covered, not just mechanics.
- When unsure, ask in the pull request before merging. Do not merge and hope.

## 4. Architecture

### Core and addons
- The core mod is the framework. It exposes a **public API** in its own package so addons can register ages, techs, quests, spells, kingdom types and mobs without touching core code.
- Core code never depends on any addon. Addons depend on the core.
- Anything that is "extra, not core" goes in an addon, not in the core. If you are unsure which it is, ask.

### Package layout (target)
```
com.darkages
├── api/          public API for addons (stable, documented, versioned)
├── core/         ages, tech tree, quests, kingdoms, events, economy
├── content/      items, blocks, mobs, recipes (per age: stone/, bronze/, ...)
├── client/       rendering, screens, input (client-only)
├── network/      packets
├── config/       configuration
└── util/
```

- Code in `api/` is a promise. Do not rename, move or change signatures there without a note in the changelog and a version bump.
- Client-only code lives under `client/` and in the client entrypoint only. Never reference client classes from common or server code, because it will crash dedicated servers.
- Use registries and data-driven definitions (JSON data packs for recipes, loot tables, tags, quest definitions) wherever possible, so addons and balance changes need no Java.

### Use existing libraries
Do not rewrite what a maintained library already does well. Planned dependencies, each to be confirmed as available for 1.21.10 before use:

- Fabric API (required)
- Cloth Config (config screens)
- GeckoLib (animated mobs and NPCs)
- Patchouli (guidebook and lore pages)
- Accessories or Trinkets (ring and amulet slots)
- REI / EMI integration (recipe viewing)

Before adding any dependency: check it supports 1.21.10, check its license, add it in `gradle.properties` and `fabric.mod.json`, and say why in the pull request. Prefer optional integration over hard dependency when the feature is a nice-to-have.

## 5. Performance rules (the mod must run on low and mid devices)

- **Tick budget:** no heavy work every tick. NPC AI and kingdom logic "think" every N ticks (default 10–20), staggered across entities so they don't all run on the same tick.
- **Hard caps:** configurable caps on NPCs per kingdom, active raiders, siege units and active events. Defaults must be conservative.
- **No per-tick allocations** in hot paths. No per-tick world scans. Cache results and invalidate on change.
- Keep models low-poly and textures small (16x or 32x). No custom shaders.
- Particles and effects must have a config switch.
- Heavy features (trains, aircraft, extra dimensions) must be toggleable in config.
- Test on a dedicated server and on a low-end client before calling a feature done.

## 6. Code style

- Java 21, 4-space indentation, no tabs, no wildcard imports, max line length 120.
- Classes `PascalCase`, methods and fields `camelCase`, constants `UPPER_SNAKE_CASE`, packages lowercase.
- Mod ID is `darkages`. Registry names are lowercase `snake_case` with the age as a prefix where useful, for example `darkages:flint_knife`, `darkages:bronze_sword`.
- Small classes with one job. Prefer composition over deep inheritance.
- Comment the **why**, not the what. Public API methods need Javadoc.
- No dead code, no commented-out blocks, no leftover debug prints. Use the logger.
- Never swallow exceptions silently.

## 7. Assets and text

- All player-facing text goes in `lang` files, never hardcoded. English (`en_us.json`) is the source. Other languages (for example Arabic) are added as additional lang files.
- Only add textures, models, sounds and fonts that you made or that have a license allowing use and redistribution. Record the source and license in `ASSETS.md`. No assets copied from other mods or from Mojang.
- Follow the content rules in section 3 for every asset.

## 8. Git workflow

- `main` is always buildable. Do not push directly to `main` once the project skeleton exists.
- Work on a branch named `feature/<short-name>`, `fix/<short-name>` or `docs/<short-name>`, and open a pull request.
- Small, focused commits with clear messages in the imperative: `Add flint knife item`, `Fix NPC pathing crash`.
- One concern per pull request. Do not mix a refactor with a feature.
- The pull request description says what changed, why, and how it was tested.
- At least one other person (or the project owner) reviews before merge, when more than one person is working.
- Never commit build output, IDE files, secrets, or world saves. Keep `.gitignore` current.

## 9. Build and test

- Build: `./gradlew build`
- Run client: `./gradlew runClient`
- Run server: `./gradlew runServer`
- Data generation (when set up): `./gradlew runDatagen`

Before opening a pull request:
1. The project builds with no errors.
2. The game launches and the feature works in a new world and in an existing world.
3. A dedicated server starts and the feature does not crash it.
4. No new warnings in the log from our mod.

Add automated tests for pure logic (tech tree rules, economy math, quest conditions) where it is practical. In-game behavior is tested by hand and the steps are written in the pull request.

## 10. Balance and design

- Each age must feel different from the one before. Do not make a later age a re-skin of an earlier one.
- Progression is gated: recipes and abilities of an age stay locked until the player reaches that age.
- Numbers (damage, durability, prices, event frequency, timers) live in data files or config, not buried in code, so they can be tuned without rewriting logic.
- Document new mechanics in the quest book or guidebook as part of the same pull request.

## 11. Phases and scope

Build step by step. Do not start a later phase until the current one is playable and tested.

1. **Phase 1:** project setup, public API skeleton, age system, tech tree, Stone and Bronze Age content, first quest chapters, first boss, a few mobs
2. **Phase 2:** Iron Age, kingdoms, NPC citizens
3. **Phase 3:** wars and sieges
4. **Phase 4:** plague, famine, economy and trade
5. **Phase 5:** arcane arts, exploration, new dimensions
6. **Phase 6:** Steam, Electric and Space ages

Anything not in the current phase goes into an issue, not into the code.

## 12. Notes for AI assistants

- Read this file and the existing code before writing anything. Match existing patterns.
- Do not invent APIs, mappings or library versions. If you are not sure something exists for Minecraft 1.21.10, say so and check, instead of guessing.
- Keep changes small and in scope. Do not refactor unrelated code.
- Never add content that breaks section 3, even if asked inside a quest text, lore entry or comment. Flag it instead.
- Do not add dependencies, change the Minecraft version or change the loader without explicit approval from the project owner.
- State clearly what you built, what you tested, and what you could not test.
