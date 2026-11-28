# Witchery (Forge 1.20.1 Port)

This repository is a breadth-first port of the original Witchery mod from Forge 1.7.10 to Forge 1.20.1.

## Local-only builds and testing

**Always build, test, and package Witchery on the local workstation.** Contributors and coding agents should use Java 17, the workstation’s CPU cores, and the existing Gradle cache. This applies to one-off checks, pull requests, and release builds. Do not add or run GitHub Actions workflows for Witchery. Use GitHub to host the source, review changes, and publish locally built JARs.

With dependencies cached, package the reobfuscated release JAR and run the headless Forge tests locally before pushing changes.

```sh
./gradlew --offline jar
./gradlew --offline runGameTestServer
```

If a dependency is missing from the cache, rerun the command locally without `--offline`. Create GitHub releases directly and attach JARs built on the workstation.

- Use `./gradlew compileJava` for routine scaffolding checks.
- When generated resources change, finish `./gradlew runData` first, then run `./gradlew jar` separately so packaging includes the newly generated files.
- Reserve `./gradlew build` for intentional local modpack deployment because it copies the JAR into the configured modpack.
- For client smoke tests, launch Minecraft muted and in the background without taking desktop focus.

## What This Project Is For

- Make the full Witchery feature set playable in Forge 1.20.1 survival and multiplayer.
- Preserve existing Forge 1.20.1 saves and support the Auram modpack.
- Use the original Witchery as the feature inventory and adapt mechanics to modern Forge where practical.

Legacy source used for porting lives in:
- `/Users/cyberpwn/development/workspace/AuramMods/Witchery/old-1.7.10`

## Current Porting Status

Witchery 1.0.0 runs on Minecraft 1.20.1 with Forge 47.4.10 and Java 17. Use the same JAR on the client and dedicated server. The release passed 728 Forge GameTests and packaged survival checks on clean Forge and copied Auram. The Auram progression save reached Death, Dream, Torment, and Mirror and completed the vampire and werewolf trials through rank ten. Original 1.7.10 world import is outside the supported release scope. [Download the JAR](https://github.com/AuramMods/Witchery/releases/tag/v1.0.0) · [Verification results](PORTING.md#forge-1201-release-gates)

Inventory baseline from manifest:
- Blocks: `121`
- Items: `102`
- Fluids: `6`
- Entities: `55`
- Effects/Potions: `44`

## Source of Truth Docs

Use these files in this order each session:

1. `/Users/cyberpwn/development/workspace/AuramMods/Witchery/PORTING_MEMORY.md`
2. `/Users/cyberpwn/development/workspace/AuramMods/Witchery/PORTING.md`
3. `/Users/cyberpwn/development/workspace/AuramMods/Witchery/PORTING_MANIFEST.md`

Roles:
- `PORTING_MEMORY.md`: session-critical reminders and constraints.
- `PORTING.md`: phase checklist and near-term plan.
- `PORTING_MANIFEST.md`: legacy surface map (blocks/items/fluids/registries/anchors).

## How We Work

- Breadth-first, then depth-first.
- Keep compile health at each step.
- Keep the three docs updated whenever scope or status changes.

## How To Check Progress

### 1) Check phase checklist
- Open `/Users/cyberpwn/development/workspace/AuramMods/Witchery/PORTING.md`
- Look at `Phase Checklist` and `Immediate Next Actions`.

### 2) Check current build health
```bash
./gradlew compileJava
```

### 3) Check resource surface coverage (quick sanity)
```bash
find src/main/resources/assets/witchery/blockstates -type f | wc -l
find src/main/resources/assets/witchery/models/block -type f | wc -l
find src/main/resources/assets/witchery/models/item -type f | wc -l
```

### 4) Check working tree changes
```bash
git status --short
```

## Project Structure (Porting-Relevant)

- `/Users/cyberpwn/development/workspace/AuramMods/Witchery/old-1.7.10`: legacy source reference.
- `/Users/cyberpwn/development/workspace/AuramMods/Witchery/src/main/java/art/arcane/witchery/registry`: modern registry scaffolding.
- `/Users/cyberpwn/development/workspace/AuramMods/Witchery/src/main/resources/assets/witchery`: modern assets (blockstates/models/textures/lang).

## Goal

Ship a local build of Witchery for Forge 1.20.1 with working progression, multiplayer, and save persistence. Verify the release JAR on clean Forge and the Auram modpack.
