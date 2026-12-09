# Dark Ages

A Fabric mod for Minecraft 1.20.1 that adds a civilization-progression system. Start in the Stone Age and advance through six ages (Stone, Bronze, Iron, Steam, Electric, Space). Each age unlocks new tools, mobs, mechanics and a tech tree, guided by a quest book. Later phases add kingdoms, wars, plague and famine, an economy, arcane arts and exploration.

> **Status:** early development (Phase 1, project setup). Nothing is playable yet.

## For contributors

Read these first, in this order:

1. [`AGENTS.md`](AGENTS.md): the development rules (content rules, architecture, performance, compatibility, workflow).
2. [`PLAN.md`](PLAN.md): the step-by-step roadmap and where the project currently stands.

## Requirements

- JDK 21 (21 up to 24 also work). JDK 17 is too old for the build tools, and Java 25 or 26 is too new for the Gradle version we use. The mod itself targets Java 17, as Minecraft 1.20.1 does
- Git
- An IDE such as IntelliJ IDEA (recommended)

## Build and run

```
./gradlew build        # build the mod jar (output in build/libs/)
./gradlew runClient    # start Minecraft with the mod
./gradlew runServer    # start a dedicated server with the mod
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The first run downloads Minecraft and dependencies, which can take several minutes. A dedicated server also needs you to accept the Minecraft EULA by editing `run/eula.txt`.

## Project layout

```
src/main/java/com/darkages/     common code (client and server)
src/client/java/com/darkages/   client-only code
src/main/resources/             mod metadata, assets, data packs
docs/                           extra documentation
```

## License

Not chosen yet. Until the owner picks one, all rights are reserved.
