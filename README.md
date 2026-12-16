# NEXUS

**NEXUS** is an actively developed, client-side Minecraft Fabric mod built around a modular ClickGUI, movement features, visual HUD tools, and client utilities.

> Development is active. Features are added incrementally and are not all equally mature yet. Check the build workflow before installing the newest commit.

[![Build NEXUS](https://github.com/daemennoah73-cmd/NEXUS/actions/workflows/build.yml/badge.svg)](https://github.com/daemennoah73-cmd/NEXUS/actions/workflows/build.yml)

## Target toolchain

- Minecraft Java Edition: **26.4**
- Fabric Loader: **0.20.1**
- Fabric API: **0.169.3+26.4**
- Fabric Loom: **1.19-SNAPSHOT**
- Gradle: **9.8.0**
- Java: **25**

## Current development status

The current development line is **0.6.0**. The project has moved beyond the original **0.2.0 scaffold**. Current work includes:

- **Modular client core:** module base class, categories, registry, and an upgraded ClickGUI with a category sidebar, active-module counts, searchable module names/descriptions, animated panel reveal, hover states, and paging for large categories.
- **Movement:** sprint, speed, flight, jumps, strafing, step and other movement experiments.
- **Visual:** Fullbright, Zoom, FOV Lock, No View Bobbing, Entity ESP, Tracers, and an expanded HUD suite for movement telemetry, health/food/armor, world time, weather, inventory capacity, target details, durability, and survival/combat item counts. Telemetry readouts share one HUD render callback.
- **Player automation:** Auto Tool selects the strongest suitable hotbar mining tool; Auto Eat selects food when hunger drops below a configurable threshold; Auto Weapon selects a sword or a shield-breaking axe based on the crosshair target.
- **Player utilities:** client-side Admin Tools screen and command field.
- **Build automation:** GitHub Actions compiles the mod and uploads a JAR artifact when a build succeeds.

Some movement experiments are still being developed. No Web now applies local movement handling while inside cobwebs, but server collision rules may still apply. A successful build confirms compilation, not in-game compatibility with every server, shader pack, or mod.

## Build locally

1. Install a Java 25 JDK and Gradle 9.8.0.
2. Clone this repository.
3. Run `gradle build`.
4. Find the mod JAR in `build/libs/`.

## Get build artifacts

Open [GitHub Actions](https://github.com/daemennoah73-cmd/NEXUS/actions), select a **successful** build, and download its `nexus-...` artifact. For a public versioned download, push a version tag such as `v0.4.1`; the workflow builds the JAR and publishes it as a GitHub Release automatically. The newest commit may still be building or may fail, so use an artifact only after its workflow run succeeds.

## Admin Tools permissions

Admin Tools sends ordinary commands as the local player. It does not grant operator status or bypass server permissions. The server decides whether each command is allowed. Some actions require cheats in single-player or appropriate permissions on a server.

## Updates

NEXUS is updated through commits to this repository. GitHub Actions builds the mod artifact; it does not silently replace a running Minecraft mod. Automatic installation would require a separate updater or launcher with confirmation and rollback.

## Project structure

```text
src/main/java/dev/nexus/client/
  NexusClient.java
  admin/
  gui/
  module/
    Module.java
    ModuleCategory.java
    ModuleRegistry.java
    impl/
src/main/resources/
  fabric.mod.json
  assets/nexus/
.github/workflows/
  build.yml
```

## Roadmap

The next development areas include richer combat and world tools, entity and storage visuals, configurable module settings, keybind management, and persistent profiles. The registry now contains 203 modules. The next development areas are richer combat and world tools, entity and storage visuals, configurable module settings, keybind management, and persistent profiles. The module count is a milestone, not a substitute for distinct utility. These will be marked complete only when implemented and tested.

**Build status:** see the live [GitHub Actions workflow](https://github.com/daemennoah73-cmd/NEXUS/actions).
