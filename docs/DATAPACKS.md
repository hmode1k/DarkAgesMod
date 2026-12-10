# Data pack formats

Dark Ages content that is data, not code, is defined in JSON files. A modpack author or an addon can add or change it without writing Java. Files go in the mod's `data/` folder or in any data pack.

After editing files in a running game, use `/reload` to load them again. Invalid files are skipped and written to the log; they never crash the game.

## Techs

Path: `data/<namespace>/darkages/techs/<name>.json`. The tech id is `<namespace>:<name>`, so `data/darkages/darkages/techs/flint_tools.json` is `darkages:flint_tools`. Sub-folders are allowed.

```json
{
  "age": "darkages:stone",
  "prerequisites": ["darkages:flint_tools"],
  "icon": "minecraft:campfire"
}
```

| Field | Required | Meaning |
|---|---|---|
| `age` | yes | The age the tech belongs to. A player cannot learn it before reaching this age. The age must be registered (see the Age API) |
| `prerequisites` | no | Tech ids that must be unlocked first |
| `icon` | no | An item id used as the tech's icon |

A tech is dropped and an error is logged if:
- the file is not valid JSON, the `age` is unknown, or an id is written wrongly;
- a prerequisite does not exist, or was dropped itself;
- a prerequisite belongs to a **later** age than the tech;
- it is part of, or depends on, a **cycle** of prerequisites.

### Names and descriptions

Text goes in the lang files, never in the JSON:

```json
{
  "tech.darkages.flint_tools": "Flint Tools",
  "tech.darkages.flint_tools.desc": "Shape flint into simple knives and axes."
}
```

The keys are `tech.<namespace>.<name>` and `tech.<namespace>.<name>.desc`.

## Planned

Quests, research costs and item locks (steps 1.11 to 1.13 in `PLAN.md`) will be documented here when they exist.
