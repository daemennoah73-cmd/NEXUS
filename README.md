# NEXUS

NEXUS is a client-side Fabric mod project with a modular feature architecture and a custom Admin Tools panel.

## Target toolchain

- Minecraft Java Edition: **26.4** (project target; verify release compatibility in CI)
- Fabric Loader: **0.20.1**
- Fabric API: **0.169.3+26.4**
- Fabric Loom: **1.19-SNAPSHOT**
- Gradle: **9.8.0**
- Java: **25**

## Build locally

1. Install a Java 25 JDK and Gradle 9.8.0.
2. Run `gradle build`.
3. Find the mod JAR in `build/libs/`.

## Current milestone: 0.2.0

- Fabric client entrypoint
- Module base class, categories and registry
- Initial HUD module registration
- Admin Tools screen, opened with **O**
- Quick buttons for gamemode, time, weather, effects, spawn and save
- Custom command field
- GitHub Actions build workflow

## Admin Tools permissions

Admin Tools sends ordinary commands as the local player. It does not grant operator status or bypass server permissions. The server decides whether each command is allowed. Some actions require cheats in single-player or appropriate permissions on a server.

## Updates

GitHub Actions builds the mod artifact when code is pushed. This avoids repeatedly downloading source ZIP files. It does not silently replace a running Minecraft mod; automatic installation requires a separate updater/launcher with confirmation and rollback.

## Project structure

```text
src/main/java/dev/nexus/client/
  NexusClient.java
  admin/
    AdminTools.java
    AdminToolsScreen.java
  module/
    Module.java
    ModuleCategory.java
    ModuleRegistry.java
    impl/HudModule.java
src/main/resources/
  fabric.mod.json
  assets/nexus/lang/en_us.json
.github/workflows/
  build.yml
```

**Build status:** initial scaffold; compatibility and compilation still need to be verified against the target Minecraft/Fabric toolchain.
