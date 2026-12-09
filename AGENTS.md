# AGENTS.md — Dark Ages Mod

Rules for anyone working on this repo: humans, friends, and AI assistants. Read this before changing anything. If a rule here conflicts with a quick fix, the rule wins. If a rule seems wrong, change this file in its own pull request.

## 1. Project summary

**Dark Ages** is a Fabric mod for Minecraft that adds a civilization-progression system: the player advances through six ages (Stone → Bronze → Iron → Steam → Electric → Space). Each age locks and unlocks recipes, tools, mobs and mechanics through a tech tree and a quest book. Kingdoms, NPC citizens, wars, plague and famine, an economy, arcane arts and exploration are added in phases.

The **core mod** ships the framework and the main content. Everything else (extra ages, spell packs, armor and weapon packs, bosses, civilizations, dimensions, cosmetics) is built as **separate addon mods** on top of the core's public API.

## 2. Targets

| Item | Value |
|---|---|
| Minecraft | 1.20.1 |
| Loader | Fabric (Fabric Loader + Fabric API) |
| Language | Java 17 code (Minecraft 1.20.1 runs on Java 17; `build.gradle` compiles with `release = 17`) |
| Build JDK | JDK 21 (21 to 24). Fabric Loom 1.11 needs Gradle to run on JDK 21 or newer, and Gradle 8.14 does not support Java 25 or 26. JDK 17 alone will not build the project |
| Build | Gradle with Fabric Loom |
| Mappings | Mojang official mappings (`loom.officialMojangMappings()`). Most online tutorials use Yarn names, so expect class and method names to differ. Do not mix the two. |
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
├── compat/       optional integrations, one subpackage per mod (see section 5)
└── util/
```

- Code in `api/` is a promise. Do not rename, move or change signatures there without a note in the changelog and a version bump.
- Client-only code lives under `client/` and in the client entrypoint only. Never reference client classes from common or server code, because it will crash dedicated servers.
- Use registries and data-driven definitions (JSON data packs for recipes, loot tables, tags, quest definitions) wherever possible, so addons and balance changes need no Java.

### Use existing libraries
Do not rewrite what a maintained library already does well. Planned dependencies, each to be confirmed as available for 1.20.1 before use:

- Fabric API (required)
- Cloth Config (config screens)
- GeckoLib (animated mobs and NPCs)
- Patchouli (guidebook and lore pages)
- Trinkets (ring and amulet slots). Version 3.7.0 supports 1.20.1. (Trinkets Updated is only needed on newer Minecraft versions.) Accessories is the fallback
- REI / EMI integration (recipe viewing)

Before adding any dependency: check it supports 1.20.1, check its license, add it in `gradle.properties` and `fabric.mod.json`, and say why in the pull request. Prefer optional integration over hard dependency when the feature is a nice-to-have.

## 5. Compatibility with other mods

**Goal:** decent compatibility with a decent number of popular mods, with the highest priority on **boss mods, weapon and tool mods, and structure mods**. The goal is *not* to support everything. Compatibility is a design habit first and a feature second.

### The effort limit
Compatibility must never become the project. Time-box it:
- If a compat fix is a small change (a tag, a config option, a data file, a few lines), do it.
- If it needs rewriting a core system, adding a hard dependency, or more than roughly a day of work, **don't do it now**. Open an issue labeled `compat` describing the mod, the problem and a suggested approach, and move on.
- Never break our own design or performance rules to be compatible with one mod.
- Do not claim support for a mod anywhere (README, mod page, quest book) until it has been tested.

### General rules (apply everywhere)
- **Use vanilla systems and standard hooks**, not private ones: vanilla item components and attributes, vanilla damage types, vanilla boss bars, vanilla loot tables, vanilla worldgen registries. Other mods already understand these.
- **Tags over hardcoding.** Check for tags and use them, never compare against a specific item, entity or biome. Use vanilla (`minecraft:`) tags first, then the common Fabric convention (`c:`) tags where they exist, then our own `darkages:` tags. Confirm exact tag names for 1.20.1 before relying on them.
- **Data-driven wherever possible**, so a modpack author can fix compatibility with a datapack and no Java.
- **Mixins are a last resort.** Prefer Fabric API events and registries. If a mixin is unavoidable: keep it minimal, prefer `@Inject` or `@WrapOperation`-style hooks, **never `@Overwrite`**, and add a comment explaining why it exists.
- **Never replace or modify vanilla or other mods' content.** Add new entries; do not edit existing ones.
- **Namespace everything** under `darkages:`. Never register anything in another mod's or vanilla's namespace.
- **Optional integrations must fail soft.** If the other mod is missing or a different version, our mod loads and works normally. Never crash, never spam the log. Put integration code in `compat/<modid>/` and load it only when that mod is present. Declare it under `suggests` in `fabric.mod.json`, never `depends`.

### Weapons and tools
- Build our items on vanilla item types, components and attributes (attack damage, attack speed, mining speed, durability, enchantability, repair material), so other mods' enchantments, tooltips, modifiers and recipe viewers work with them automatically.
- Add our weapons and tools to the matching vanilla and common tags (sword, axe, pickaxe, enchantable-with-sharpness, and so on) so enchantments and other mods recognize them.
- Give our materials and ingots common-convention tags (for example bronze and copper ingots) so other mods can use them in recipes, and so our recipes accept other mods' equivalents where it makes sense.
- Use vanilla damage types and tags so armor, resistance and enchantments from other mods apply to our damage, and ours to theirs.
- **Age locking and foreign items:** other mods' items are **unlocked by default**. We never block or hide another mod's items. Instead, provide a data-driven way (tags or a config file) for modpack authors to assign other mods' items to ages, for example `darkages:age_locked/iron`. This is how a modpack decides that another mod's iron sword belongs to the Iron Age.

### Bosses and mobs
- Build bosses and mobs on vanilla entity classes, vanilla boss bars, vanilla AI goals and vanilla attributes, not custom replacements.
- All stats, drops and spawn rules come from data (loot tables, spawn rules, tags) and config, never hardcoded.
- Tag our bosses and mobs (for example `darkages:bosses`, plus a common boss tag if one exists) so other mods, quest books and modpacks can recognize them.
- Quests and the tech tree must accept **tags of entities and items**, not only our own, so a quest like "defeat a boss" can be satisfied by another mod's boss when a modpack author adds it to the tag.
- Our bosses must respect other mods' mechanics where practical: vanilla death and loot events fire normally, the boss bar uses the vanilla system, and nothing in our logic assumes we are the only boss in the world.
- Do not force-spawn bosses in ways that bypass other mods' spawn restrictions, protection or claim mods.

### Structures and world generation
- Use **data-driven worldgen only**: structures, structure sets, template pools, processors and biome tags as datapack JSON. No hardcoded coordinates or biome checks in Java.
- Target biomes with **tags**, not specific biome IDs, so modded biomes can opt in. Provide our own tags that modpack authors can edit.
- Spacing, rarity and separation must be configurable. Use sensible spacing and a unique salt so our structures don't overlap or crowd out vanilla and other mods' structures.
- Every structure must be individually disableable (config or datapack), so structure-mod users can turn off overlaps.
- Do not edit vanilla or other mods' structures or biomes. Only add our own.
- Structure loot uses normal loot tables, so modpack authors can change it. Structure blocks, spawners and mobs inside them must follow the performance caps in section 6.
- Our dimensions must not hardcode assumptions about the Overworld, and must work if other mods add features, ores or mobs through the standard registries.

### Compatibility testing
- Keep a `COMPAT.md` file listing each tested mod, its version, the Minecraft version, and the status (works, partial, known issue, untested).
- Test against a small, fixed set of popular mods in each category (a few boss mods, a few weapon and tool mods, a few structure mods) before each release. Choose and list them in `COMPAT.md`.
- Known issues are recorded in `COMPAT.md` and as `compat` issues, not fixed with ad-hoc hacks.

## 6. Performance rules (the mod must run on low and mid devices)

- **Tick budget:** no heavy work every tick. NPC AI and kingdom logic "think" every N ticks (default 10–20), staggered across entities so they don't all run on the same tick.
- **Hard caps:** configurable caps on NPCs per kingdom, active raiders, siege units and active events. Defaults must be conservative.
- **No per-tick allocations** in hot paths. No per-tick world scans. Cache results and invalidate on change.
- Keep models low-poly and textures small (16x or 32x). No custom shaders.
- Particles and effects must have a config switch.
- Heavy features (trains, aircraft, extra dimensions) must be toggleable in config.
- Test on a dedicated server and on a low-end client before calling a feature done.

## 7. Code style

- Java 17 (no features newer than 17), 4-space indentation, no tabs, no wildcard imports, max line length 120.
- Classes `PascalCase`, methods and fields `camelCase`, constants `UPPER_SNAKE_CASE`, packages lowercase.
- Mod ID is `darkages`. Registry names are lowercase `snake_case` with the age as a prefix where useful, for example `darkages:flint_knife`, `darkages:bronze_sword`.
- Small classes with one job. Prefer composition over deep inheritance.
- Comment the **why**, not the what. Public API methods need Javadoc.
- No dead code, no commented-out blocks, no leftover debug prints. Use the logger.
- Never swallow exceptions silently.

## 8. Assets and text

- All player-facing text goes in `lang` files, never hardcoded. English (`en_us.json`) is the source. Other languages (for example Arabic) are added as additional lang files.
- Only add textures, models, sounds and fonts that you made or that have a license allowing use and redistribution. Record the source and license in `ASSETS.md`. No assets copied from other mods or from Mojang.
- Follow the content rules in section 3 for every asset.

## 9. Git workflow

- `main` is always buildable. Do not push directly to `main` once the project skeleton exists.
- Work on a branch named `feature/<short-name>`, `fix/<short-name>` or `docs/<short-name>`, and open a pull request.
- Small, focused commits with clear messages in the imperative: `Add flint knife item`, `Fix NPC pathing crash`.
- One concern per pull request. Do not mix a refactor with a feature.
- The pull request description says what changed, why, and how it was tested.
- At least one other person (or the project owner) reviews before merge, when more than one person is working.
- Never commit build output, IDE files, secrets, or world saves. Keep `.gitignore` current.

## 10. Build and test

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

## 11. Balance and design

- Each age must feel different from the one before. Do not make a later age a re-skin of an earlier one.
- Progression is gated: recipes and abilities of an age stay locked until the player reaches that age.
- Numbers (damage, durability, prices, event frequency, timers) live in data files or config, not buried in code, so they can be tuned without rewriting logic.
- Document new mechanics in the quest book or guidebook as part of the same pull request.

## 12. Phases and scope

Build step by step. Do not start a later phase until the current one is playable and tested.

1. **Phase 1:** project setup, public API skeleton, age system, tech tree, Stone and Bronze Age content, first quest chapters, first boss, a few mobs
2. **Phase 2:** Iron Age, kingdoms, NPC citizens
3. **Phase 3:** wars and sieges
4. **Phase 4:** plague, famine, economy and trade
5. **Phase 5:** arcane arts, exploration, new dimensions
6. **Phase 6:** Steam, Electric and Space ages

Anything not in the current phase goes into an issue, not into the code.

The detailed step-by-step roadmap is in `PLAN.md`. Before starting work, find the next unchecked step there and put your name on it. When your pull request is merged, mark the step done. Keep `PLAN.md` accurate: it is how everyone knows where the project is.

## 13. Notes for AI assistants

- Read this file and the existing code before writing anything. Match existing patterns.
- Do not invent APIs, mappings or library versions. If you are not sure something exists for Minecraft 1.20.1, say so and check, instead of guessing.
- Keep changes small and in scope. Do not refactor unrelated code.
- Never add content that breaks section 3, even if asked inside a quest text, lore entry or comment. Flag it instead.
- Follow section 5 on compatibility: tags, data and vanilla systems first, no `@Overwrite`, and respect the effort limit. If a compat fix is large, open a `compat` issue instead of building it.
- Do not add dependencies, change the Minecraft version or change the loader without explicit approval from the project owner.
- State clearly what you built, what you tested, and what you could not test.

## 14. Verification flow: "NEEDS TESTING"

The person or tool that writes a step often cannot run Minecraft (an AI assistant in a chat, a machine with no game installed, no network). So a step has two separate states: **built** and **tested by a real person in the game**. Never mix them up.

### Marking a step in `PLAN.md`

1. **Built, not yet tested in the game:** change `[ ]` to `[x]` and add this note right after the step, on the same line:
   `— NEEDS TESTING: <what was verified>; <what a person must still check>`
   Example: `- [x] 1.2 Write fabric.mod.json — NEEDS TESTING: JSON validated; check the mod appears in the in-game mod list`
2. **Tested by a real person:** replace the whole `NEEDS TESTING` note with `— tested by <name>, <date>`.
3. **Test failed:** change `[x]` back to `[~]`, replace the note with `— FAILED TEST: <what happened>`, and fix it before building on it.
4. Under every milestone, keep a short **How to test** list with the exact commands and what to look for, so anyone can test without asking.

### Rules

- Only a real person who ran the game may remove a `NEEDS TESTING` note. An AI assistant never removes one, and never writes "tested" for something it could not run.
- A milestone is **not done** while any step in it still says `NEEDS TESTING`. Do not tag a release while any step says `NEEDS TESTING`.
- Do not start the next milestone while the previous one has untested steps, unless the project owner says to. Bugs pile up when untested work is built on top of untested work.
- Things an AI can honestly verify without the game: JSON and file syntax, that code compiles (only if it could really run the build), that unit tests pass, that paths and names match. Write exactly which of these were checked. If the build could not be run, say so. If the local machine has no network but the repo is on GitHub, the **build** workflow in GitHub Actions is a real build: push, then read the result (for example `gh run list` and `gh run view <id>`) and quote the run number in the `PLAN.md` note. A green build proves it compiles, not that it works in the game.
- When a step is written by an AI that could not build the project, the pull request or commit message must say: "Not compiled" or "Compiled but not run in game".

## 15. Starting a session (new chat, new machine, new helper)

Everything needed to continue is in this repo. Do this every time, so nobody has to re-explain the project:

1. Get the latest code: `git pull` (or clone `hmode1k/DarkAgesMod` if it is a new machine).
2. Read `AGENTS.md` (this file), then `PLAN.md`. The **Current status** block at the top of `PLAN.md` says which phase and milestone is active and what the next step is.
3. Look for steps marked `NEEDS TESTING` or `[~]` before starting anything new.
4. Put your name on the step you take, work on a branch, and follow sections 7 to 10.
5. At the end of the work, update `PLAN.md`: tick the step (with a `NEEDS TESTING` note if it applies), update **Current status** and **Last updated**, add anything new to the Backlog, and record any decision in the Decisions log.
6. Commit and push. Do not leave finished work only on your own machine or only in a chat.

If you are an AI assistant with a build environment, check first whether the build can run (JDK 21 present, network able to reach `maven.fabricmc.net`). If it cannot, do not pretend it did. Build the files carefully, check what you can, mark the step `NEEDS TESTING`, and tell the user exactly what could not be checked and how to fix the environment if that is possible.
