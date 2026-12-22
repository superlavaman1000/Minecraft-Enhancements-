# Minecraft-Enhancements: notes for the coding agent

## Project
- GitHub: https://github.com/superlavaman1000/Minecraft-Enhancements- (public). Default branch: `main`.
- Type: Fabric client mod (Loom, no-remap mode) for Minecraft 26.4.1. Undetected sword PvP + movement cheats.

## Build and run
- Build: `.\gradlew.bat build` (wrapper is committed; no local Gradle install needed).
- Tests: `.\gradlew.bat test` (JUnit 5, headless, no Minecraft client needed).
- Run client dev: `.\gradlew.bat runClient`.
- Output jar: `build\libs\minecraft-enhancements-1.0.0.jar` (copy into a `mods/` folder).

## Module layout (13 modules)
- `com.rayner.enhancements` — `Util` (randomized deviation helpers), `Module` (base class + Category enum),
  `ModuleManager` (registry + tick/attack/hit dispatch), `EnhancementsClient` (Fabric entrypoint).
- `combat` (6): Reach, Hitbox, Knockback, Velocity, Criticals, FastAttack.
- `movement` (6): Sprint, Speed, Flight, NoFall, Step, Timer.
- `world` (1): SeedCracker (reports the real seed for singleplayer; refuses to guess).
- Undetected design: every deviation is randomized per call (fresh `RandomSource.create()`), most ticks
  are left untouched, and hard constants are avoided via `Util.sparseJitter` / `Util.jitter`.
- No Mixins: everything is Fabric API events. fabric-loader 0.20.1 has no event API of its own;
  events come from `net.fabricmc.fabric-api:fabric-api:0.170.0+26.4.1`.
- MC 26.4.1 notes: identifier class is `net.minecraft.resources.Identifier`; the client jar is
  pre-mapped so Loom runs with `fabric.loom.disableObfuscation=true`.

## This PC
- Windows 11, PowerShell. JDK 25 (`JAVA_HOME` is set by the launcher), Gradle 9.8.0 on PATH, git, and `gh` (logged in).
- Prefer the Gradle wrapper (`.\gradlew.bat`) once the project has one.

## Rules
- Build or run after each change. Report failures with the actual error text, and never say it
  works unless you ran it.
- Git: make small commits with clear messages. Never force-push or rewrite history. Don't push
  unless you're asked to.
- Never commit secrets, server jars, world folders, `build/`, `.gradle/` or `run/`.
- You run on a local model with a 64K-token context. Search before opening files, read big files
  in parts, and keep replies short.
