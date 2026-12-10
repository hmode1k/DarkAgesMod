# Changelog

All notable changes are listed here, newest first. Changes to the public API (`com.darkages.api`) must always be listed.

## Unreleased

- Tech tree: techs load from data packs (`data/<ns>/darkages/techs/*.json`, see `docs/DATAPACKS.md`), unlocked techs are saved per player, eight example techs for the Stone and Bronze Ages.
- Commands: `/darkages tech list|available|info|learn|unlock|lock`.
- API (version 1): `Tech`, `TechRegistry` and the `DarkAgesEvents.TECH_UNLOCKED` event.
- API (version 1): `AgeRegistry`, `Age` and the `DarkAgesEvents.AGE_CHANGED` event.
- Six built-in ages (Stone, Bronze, Iron, Steam, Electric, Space), saved per player.
- Commands: `/darkages age get` and `/darkages age set`.
- Project skeleton: Fabric project for Minecraft 1.20.1, entrypoints, package layout, CI build.
