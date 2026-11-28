# Ping Mod

A Java Fabric client mod for Minecraft 26.3.

## Covered block visibility

During chunk rendering, blocks directly below a full solid block are omitted from the render mesh. Glass and other non-solid blocks do not count as covers. The client caches each visibility result briefly, preserves that cache during ordinary movement, and clears it when the world, spectator state, or setting changes. Cache capacity is managed incrementally to avoid large clear spikes. Spectator mode bypasses the rule and renders covered blocks.

Open **Options → Video Settings** and use **Hide covered blocks: ON/OFF** to change the setting. The choice is saved in `config/pingmod.properties`.

Minecraft retains the actual block data; the cache stores only whether each position is covered. If a visibility check fails, the mod falls back to rendering normally. Settings are written through a temporary file with a backup copy.

## Requirements

- JDK 25
- IntelliJ IDEA or another Java IDE with Gradle support

## Build

On Windows, run `gradlew.bat build`. On macOS/Linux, run `./gradlew build`.

The built mod jar will be in `build/libs`.

## Project details

- Mod ID: `pingmod`
- Minecraft: 26.3
- Fabric Loader: 0.20.1
- Fabric API: 0.166.2+26.3
- Java: 25
