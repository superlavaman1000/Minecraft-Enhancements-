# Minecraft-Enhancements: notes for the coding agent

## Project
- GitHub: https://github.com/superlavaman1000/Minecraft-Enhancements- (public). Default branch: `main`.
- Status: brand-new, empty repo. The project type is NOT decided yet. Before scaffolding anything,
  ask which kind it is (Fabric mod, Paper plugin, datapack or resource pack) and which Minecraft
  version. Once that is decided, replace this line with the real build and run commands.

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
