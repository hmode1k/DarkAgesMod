# PLAN.md — Dark Ages Mod Roadmap

The step-by-step plan for building the mod. Read `AGENTS.md` first: its rules apply to every step here.

## How to use this file

1. Find the first unchecked step (`[ ]`). That is the next thing to build.
2. Say who is working on it by adding your name after the step, for example `(Hmode)`, so two people don't build the same thing.
3. Build it on a branch, test it (see "Build and test" in `AGENTS.md`), and open a pull request.
4. When the pull request is merged, change `[ ]` to `[x]` in the same pull request or right after it.
5. If a step turns out too big, split it into sub-steps here instead of leaving it half done.
6. If you find something missing, add it to the **Backlog** at the bottom. Do not build it early.

Status marks: `[ ]` not started · `[~]` in progress · `[x]` done

**`NEEDS TESTING`:** a step marked `[x]` with this note is built but has not been tested in the game by a real person. Only a person who actually ran the game may remove the note, and the milestone is not finished until every note is gone. The full flow is in `AGENTS.md` section 14, and the start-of-session routine is in section 15.

Do not start a phase until the previous one is playable and tested. Steps inside a phase go in order unless a step says otherwise.

## Current status

**Current phase:** Phase 1. Milestone 1A (project setup) is built, and 1B (core framework) is in progress: the age system (1.8, 1.9) and the tech tree (1.10) are built, with commands for both. Everything marked `NEEDS TESTING` still needs a person to run the game (the owner chose to build ahead and test in one go)
**Next step:** test 1A, "How to test 1B so far" and "How to test the tech tree", then continue 1B with step 1.11 (recipe and item gating). Also decide the license (1.4a)
**Open questions:** which license to use
**Last updated:** 2026-12-10

---

## Phase 1: Foundation, Stone Age and Bronze Age

### 1A. Project setup
- [x] 1.1 Create the Fabric project skeleton for Minecraft 1.20.1 (Gradle, Fabric Loom, Java 17), pinned versions in `gradle.properties` — NEEDS TESTING: `./gradlew build` passed on GitHub Actions (run 48399612884) when the project still targeted Minecraft 1.21.10; it was then switched to 1.20.1 (see Decisions log), and `./gradlew build` also passes on 1.20.1 (run 48435586614, JDK 21, Loom 1.11-SNAPSHOT, Fabric API 0.92.11+1.20.1). Still to check by a person: `runClient` and `runServer` actually start (see How to test 1A)
- [x] 1.2 Write `fabric.mod.json` (mod id `darkages`, entrypoints for common and client, dependencies) — NEEDS TESTING: JSON validated; check that "Dark Ages" appears in the in-game mod list and the game does not refuse to load it
- [x] 1.3 Set up the package layout from `AGENTS.md` (`api`, `core`, `content`, `client`, `network`, `config`, `compat`, `util`) — NEEDS TESTING: compiles in the real build on GitHub Actions (run 48399612884); still to check by a person: both entrypoints run in the game (`client` lives in `src/client`)
- [x] 1.4 Add `.gitignore`, `README.md`, `ASSETS.md`, `COMPAT.md`, `CHANGELOG.md` — tested by review only (plain text; no game test needed)
- [ ] 1.4a Choose and add a `LICENSE` file (owner decision). Until then `fabric.mod.json` says `All-Rights-Reserved` and the README says no license is chosen
- [x] 1.5 Add a GitHub Actions workflow that runs `./gradlew build` on every pull request — verified: the workflow ran on the first push and finished green (run 48399612884)
- [x] 1.6 Set up the language files (`en_us.json` first) and the rule that all text goes through them — NEEDS TESTING: JSON validated; the rule is in `AGENTS.md` section 8. Real use starts with the first item (step 1.23)
- [x] 1.7 Confirm every planned library supports 1.20.1 (Fabric API, Cloth Config, GeckoLib, Patchouli, Accessories or Trinkets, REI/EMI) and record the result here, replacing any that don't — NEEDS TESTING: redone for 1.20.1 on 2026-12-10. Fabric API `0.92.11+1.20.1` and Trinkets `3.7.0` are confirmed on Modrinth; the others are expected to exist for 1.20.1 but are not confirmed yet. Results are in `docs/LIBRARIES.md`. A person must re-check each library on Modrinth before first use

**Done when:** the empty mod builds, `runClient` launches a world with the mod loaded, `runServer` starts, and CI is green.

**How to test 1A** (needs a computer with JDK 21 and internet; about 10 minutes plus first-time downloads. JDK 17 is too old for the build tools, and Java 26 is too new for Gradle 8.14):
1. `git pull`, then run `./gradlew build` (Windows: `gradlew.bat build`). Expect `BUILD SUCCESSFUL` and a jar in `build/libs/`.
2. If it fails on a version (Loom, loader or Fabric API): open https://fabricmc.net/develop/template/ , choose Minecraft 1.20.1, copy the Loader, Loom and Fabric API versions into `gradle.properties`, and try again. If it fails on Gradle itself, use the Gradle version that page recommends in `gradle/wrapper/gradle-wrapper.properties`. Write what you changed in the Decisions log below.
3. `./gradlew runClient`: the game should start. Check the mods list for "Dark Ages", create a new world, and look for the log line `Dark Ages is loading.` and `Dark Ages client is loading.`
4. `./gradlew runServer`: the first run stops and asks you to accept the EULA in `run/eula.txt`. Set `eula=true`, run again, and the server should start with `Dark Ages is loading.` and no client-only crash.
5. Check the **build** check on GitHub is green.
6. If all of this works, replace each `NEEDS TESTING` note above with `— tested by <name>, <date>`.

### 1B. Core framework
- [x] 1.8 Public API skeleton in `api/`: API version constant, age registry and the age-changed event (the tech and quest registries are added by steps 1.10 and 1.13) — NEEDS TESTING: compiles on GitHub Actions (run 48435586614); a person must check that the six ages exist in the game (see How to test 1B)
- [x] 1.9 **Age system:** define an age (id, order, name), store each player's current age, persist it across saves and deaths (age requirements come with the quests in 1.13, and syncing to the client comes with 1.16) — NEEDS TESTING: compiles on GitHub Actions (run 48435586614); a person must check that the age is saved after relogging, restarting and dying (see How to test 1B)
- [x] 1.10 **Tech tree:** define a tech (id, age, prerequisites, icon), load techs from datapack JSON, store which techs a player has unlocked (what a tech unlocks, such as recipes, comes with 1.11) — NEEDS TESTING: compiles on GitHub Actions (run 48437341882) and 12 unit tests pass for the validation and unlock rules (run 48437051689); a person must check loading, saving and the commands in the game (see How to test the tech tree). Format is documented in `docs/DATAPACKS.md`
- [ ] 1.11 **Recipe and item gating:** locked recipes and crafting until the age or tech is reached, with a clear message explaining why; foreign items unlocked by default with the `darkages:age_locked/<age>` tags from `AGENTS.md` section 5
- [ ] 1.12 **Research:** a way to spend resources or time to unlock techs
- [ ] 1.13 **Quest system:** data-driven quest definitions (JSON), objective types (collect item, craft item, kill entity or entity tag, build or place, reach location), rewards (items, research points, age unlock), progress saved per player
- [ ] 1.14 Config file with Cloth Config screen: difficulty, caps, event frequency, effects toggles (even if most options are placeholders)
- [~] 1.15 Developer commands for testing: set age, unlock tech, complete quest, reset progress — partly done: `/darkages age get|set` and `/darkages tech list|available|info|learn|unlock|lock` exist (NEEDS TESTING with 1.9 and 1.10); the quest and reset commands come with their systems
- [ ] 1.16 Networking: sync age, techs and quest progress to the client
- [~] 1.17 Basic unit tests for tech tree rules, age requirements and quest conditions — done for the tech tree validation and the tech unlock rules (12 tests, run on every build by CI, last green run 48437341882); age requirements and quest conditions come with the quest system

**Done when:** a test datapack can define one age, one tech and one quest, and the game enforces them in singleplayer and on a dedicated server.

**How to test 1B so far** (steps 1.8, 1.9 and the age commands; test together with 1A):
1. Start a client with `./gradlew runClient` and make a new world with cheats on (Creative, "Allow Commands").
2. Run `/darkages age get`. Expect: "<your name> is in the Stone Age".
3. Type `/darkages age set @s ` and press Tab. Expect the six ages to be suggested (`darkages:stone` to `darkages:space`).
4. Run `/darkages age set @s darkages:bronze`, then `/darkages age get`. Expect the Bronze Age. Run the same `set` again. Expect "already in the Bronze Age".
5. Run `/darkages age set @s darkages:nonsense`. Expect "Unknown age".
6. Save and quit, reopen the world, run `/darkages age get`. Expect the Bronze Age still.
7. Die (for example `/kill @s`), respawn, run `/darkages age get`. Expect the Bronze Age still.
8. On a dedicated server (`./gradlew runServer`), repeat 2 to 6 from the server console or as an operator, and check that a normal player (not an operator) cannot use `set`.
9. If it all works, replace the `NEEDS TESTING` notes on 1.8, 1.9 and 1.15 with `— tested by <name>, <date>`.

**How to test the tech tree** (step 1.10; use the same cheats world, as an operator):
1. When the world loads, the log (`run/logs/latest.log`) should say `Loaded 8 techs (0 invalid or skipped)`. Any `Invalid tech` or `Skipping tech file` line is a bug to report.
2. `/darkages tech list`. Expect: "has not unlocked any techs".
3. `/darkages tech available`. Expect only "Flint Tools" (the only Stone Age tech with no prerequisite).
4. `/darkages tech info darkages:bronze_weapons`. Expect the name, "Bronze Age", a description, "Requires: Bronze Casting, Hunting", and "You have not unlocked this tech yet". Pressing Tab after `info ` should suggest all eight techs.
5. `/darkages tech learn darkages:fire_making`. Expect a failure: "needs these techs first: Flint Tools".
6. `/darkages tech learn darkages:flint_tools`. Expect "learned Flint Tools". Run it again. Expect "already knows".
7. `/darkages tech available`. Expect "Fire Making" and "Hunting" now.
8. Learn Fire Making, then `/darkages tech learn darkages:copper_working`. Expect "needs the Bronze Age first". Run `/darkages age set @s darkages:bronze`, then learn Copper Working again. Expect it to work.
9. `/darkages tech unlock @s darkages:bronze_weapons` (ignores the rules, expect success), then `/darkages tech lock @s darkages:bronze_weapons` (expect it removed).
10. Save and quit, reopen the world, run `/darkages tech list`. Expect the same techs as before.
11. Run `/reload`. Expect no errors in the log and the log line from step 1 again. Your unlocked techs must still be there.
12. On a dedicated server, check that a normal player can use `list`, `available` and `info` but not `learn`, `unlock` or `lock`.
13. If it all works, replace the `NEEDS TESTING` note on 1.10 with `— tested by <name>, <date>`.

### 1C. UI and guidebook
- [ ] 1.18 Quest book screen: chapters per age, quest list, progress, rewards, claim button
- [ ] 1.19 Tech tree screen: nodes, prerequisites, locked and unlocked states
- [ ] 1.20 Age progress indicator (simple HUD or book page)
- [ ] 1.21 Patchouli guidebook with the first pages (how ages work, how to use the quest book)
- [ ] 1.22 Recipe viewer support (REI or EMI) showing locked recipes with their age requirement

**Done when:** a player can open the quest book and tech tree and see their real progress.

### 1D. Stone Age content
- [ ] 1.23 Materials and items: flint, bone, sticks, plant fiber, hide, and related drops
- [ ] 1.24 Tools and weapons: flint knife, bone spear, club, sling, flint axe and pickaxe equivalents
- [ ] 1.25 Fire by friction (fire starter item) and how it ties to the first smelting-free crafting
- [ ] 1.26 Primitive buildings: hut, drying rack, campfire upgrades
- [ ] 1.27 Hunting and gathering: new drops, a few wild animals
- [ ] 1.28 Stone Age mobs: at least a few (for example wolves variants or wild boar), data-driven spawns, low-poly models
- [ ] 1.29 **Stone Age boss:** giant cave bear (vanilla boss bar, data-driven loot, tagged `darkages:bosses`)
- [ ] 1.30 Stone Age tech tree and quest chapter (from "make fire" to "defeat the cave bear" to "unlock the Bronze Age")
- [ ] 1.31 Textures, models, sounds and lang entries for everything above; log sources in `ASSETS.md`

**Done when:** a new player can play from an empty world through the full Stone Age chapter and unlock the Bronze Age.

### 1E. Bronze Age content
- [ ] 1.32 Ores and materials: copper, tin, bronze ingot; smelting furnace (multi-step smelting)
- [ ] 1.33 Tools and weapons: bronze sword, axe, shield, javelin, pickaxe, shovel, hoe
- [ ] 1.34 Bronze armor
- [ ] 1.35 Tribal traders (simple villager-like NPC trading barter-style, no interest or gambling)
- [ ] 1.36 Bronze Age mobs: for example raiders and tribal fighters
- [ ] 1.37 **Bronze Age boss:** raider warlord
- [ ] 1.38 First structure: a small tribal camp (data-driven worldgen, configurable spacing, tagged biomes)
- [ ] 1.39 Bronze Age tech tree and quest chapter
- [ ] 1.40 Textures, models, sounds and lang entries; update `ASSETS.md`

**Done when:** the player can progress Stone to Bronze to the unlock of the Iron Age, with bosses and quests working.

### 1F. Phase 1 polish and release
- [ ] 1.41 Balance pass (age length, tool stats, drop rates), numbers kept in data and config
- [ ] 1.42 Performance pass on a low-end client and a dedicated server; fix anything over budget
- [ ] 1.43 Compatibility pass: test with a few boss, weapon and tool, and structure mods; record results in `COMPAT.md`
- [ ] 1.44 Content rules check: review all names, text, lore and assets against `AGENTS.md` section 3
- [ ] 1.45 Write the changelog and tag version `0.1.0`

---

## Phase 2: Iron Age and Kingdoms

- [ ] 2.1 Iron ores, smelting, iron tools, weapons and armor (longsword, mace, crossbow, war hammer)
- [ ] 2.2 Kingdom core block: founding a kingdom, claimed borders, per-player or per-team ownership
- [ ] 2.3 Kingdom data: name, members, level, storage of resources, persisted on the server
- [ ] 2.4 NPC citizens: base entity with jobs (farmer, builder, guard, crafter), staggered AI, hard cap per kingdom
- [ ] 2.5 NPC needs and happiness (food, housing, safety), kept simple and cheap
- [ ] 2.6 Buildings: castle blocks, walls, gates, workstations for each job
- [ ] 2.7 Horses and carts
- [ ] 2.8 Iron Age mobs, structures and **boss: siege-golem commander**
- [ ] 2.9 Iron Age tech tree and quest chapter, kingdom quest line
- [ ] 2.10 Multiplayer: shared kingdoms, permissions, protection from griefing
- [ ] 2.11 Balance, performance and compatibility passes, release `0.2.0`

## Phase 3: Wars and Sieges

- [ ] 3.1 Barbarian raid events against kingdoms (data-driven strength, hard caps)
- [ ] 3.2 Defense: guards, walls and towers that actually matter in raids
- [ ] 3.3 Siege equipment: catapult, ram, siege tower (limited unit counts)
- [ ] 3.4 War declaration between kingdoms and players, war rules and war end conditions
- [ ] 3.5 Alliances and treaties for multiplayer
- [ ] 3.6 Anti-grief and safety rules (opt-in PvP wars, protected zones, time limits)
- [ ] 3.7 Quests and rewards for defense and conquest
- [ ] 3.8 Balance, performance and compatibility passes, release `0.3.0`

## Phase 4: Plague, Famine, Economy and Trade

- [ ] 4.1 Event system: random events with config frequency and an off switch
- [ ] 4.2 Plague: disease spreading between NPCs, symptoms, effects on the kingdom
- [ ] 4.3 Cures: herbal remedies first, medicine and research later
- [ ] 4.4 Famine: crop failure and food shortage, food storage mechanics
- [ ] 4.5 Metal coins and a currency system
- [ ] 4.6 Markets and shops (player and NPC)
- [ ] 4.7 Trade caravans between villages and kingdoms, raidable
- [ ] 4.8 Dynamic prices based on resource scarcity (no interest, no gambling)
- [ ] 4.9 Quests, balance, performance and compatibility passes, release `0.4.0`

## Phase 5: Arcane Arts and Exploration

- [ ] 5.1 Energy crystals and the arcane resource system (see `AGENTS.md` section 3 for limits)
- [ ] 5.2 Spells and staffs: fire, ice, lightning, with a clear unlock path
- [ ] 5.3 Stone and clay guardians (constructs that protect, never created life or people)
- [ ] 5.4 Arcane arts fading as technology advances; rare hybrid items that remain
- [ ] 5.5 Ancient maps, buried treasure and discovery quests
- [ ] 5.6 Ruins of extinct civilizations (ruins, libraries and machines only)
- [ ] 5.7 Dimension: **Upper Ruins** (advanced ancient technology)
- [ ] 5.8 Dimension: **Echo Realm** (mythical creatures, no worship or spirits of the dead)
- [ ] 5.9 Quests, bosses, balance, performance and compatibility passes, release `0.5.0`

## Phase 6: Steam, Electric and Space Ages

- [ ] 6.1 Steam Age: steam engines, boiler and pressure mechanics, steam tools, factories
- [ ] 6.2 Trains and rails (toggleable in config, performance tested)
- [ ] 6.3 **Steam Age boss:** runaway steam titan
- [ ] 6.4 Electric Age: generators, wires, power networks, lighting, machines, electric tools
- [ ] 6.5 Aircraft (toggleable in config, performance tested)
- [ ] 6.6 **Electric Age boss:** rogue power-grid construct
- [ ] 6.7 Space Age: rockets, launch pads, new planets as dimensions, futuristic tools
- [ ] 6.8 **Space Age boss:** alien guardian
- [ ] 6.9 Quest chapters for all three ages, balance, performance and compatibility passes, release `0.6.0`

## Phase 7: Polish and 1.0

- [ ] 7.1 Full playthrough test from Stone Age to Space Age in singleplayer and multiplayer
- [ ] 7.2 Full performance pass on low-end and mid-range devices
- [ ] 7.3 Full content rules review (`AGENTS.md` section 3)
- [ ] 7.4 Full compatibility test list in `COMPAT.md`
- [ ] 7.5 Arabic and other language files
- [ ] 7.6 Public API documentation and example addon
- [ ] 7.7 Release `1.0.0`

---

## Addons (separate repos, after the core is stable)

Built on the public API. Not part of the core.

- [ ] A.1 Example addon template (shows how to register an age, a tech and a quest)
- [ ] A.2 Extra ages
- [ ] A.3 More spell packs and magic schools
- [ ] A.4 Armor and weapon packs
- [ ] A.5 Extra bosses and boss dungeons
- [ ] A.6 Extra civilizations (architecture, units, tech)
- [ ] A.7 Extra dimensions and biomes
- [ ] A.8 Cosmetic packs (skins, banners, building sets)

## Backlog (ideas not yet scheduled)

Add new ideas here. Move them into a phase only after discussing it.

-

## Decisions log

Record important decisions so nobody has to ask again.

| Date | Decision |
|---|---|
| 2026-12-09 | Fabric, Minecraft 1.21.10, Java 21 |
| 2026-12-09 | Core mod plus separate addons, built on a public API |
| 2026-12-09 | Mod follows Islamic content rules (see `AGENTS.md` section 3) |
| 2026-12-09 | Compatibility is best-effort and time-boxed (see `AGENTS.md` section 5) |
| 2026-12-09 | Mojang official mappings instead of Yarn: no Yarn build number to guess, and Mojang names exist for every version |
| 2026-12-09 | Versions in use: Fabric API `0.135.0+1.21.10`, Loom `1.11-SNAPSHOT`, loader `0.19.5`, Gradle `8.14.3`. `./gradlew build` passes on GitHub Actions; in-game launch still needs a person to test |
| 2026-12-09 | Only Fabric API is a dependency for now; other libraries are added when needed, after confirming 1.21.10 support (`docs/LIBRARIES.md`) |
| 2026-12-10 | Accessory slots use Trinkets Updated (the original Trinkets has no 1.21.10 build). Confirm the exact version before first use. **Superseded** by the next row |
| 2026-12-10 | **Minecraft version changed from 1.21.10 to 1.20.1** (owner decision: more mods available). Java target 17 (build still needs JDK 21 because of Loom 1.11), Fabric API `0.92.11+1.20.1`. Accessory slots go back to the original Trinkets 3.7.0, which supports 1.20.1. Only Fabric mods are compatible, not Forge |
| 2026-12-09 | Work is marked `NEEDS TESTING` until a real person has run it in the game (`AGENTS.md` section 14) |
