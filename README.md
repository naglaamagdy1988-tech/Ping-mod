# Ping Mod

A Java Fabric client mod for Minecraft 26.3.

## Covered block visibility

During chunk rendering, a block model is omitted only when full solid blocks enclose it on all six sides. If any side is open, the block remains visible from that side. Glass and other non-solid blocks do not count as covers. This block optimization also works in spectator mode. Fully enclosed block entities, including monster spawners and Trial Chamber spawners, are also skipped. Mobs fully hidden behind solid blocks are skipped in normal play and remain visible in spectator mode.

Open **Options → Video Settings** and use **Hide covered blocks: ON/OFF** to change the setting. The choice is saved in `config/pingmod.properties`.

Minecraft retains the actual block data; the chunk cache stores only temporary block-state reads. If a visibility check fails, the mod falls back to rendering normally. Settings are written through a temporary file with a backup copy.

Performance work reuses block-state reads during each section build, skips duplicate block-occlusion checks, and reuses block-entity visibility results within a game tick. Version 1.6.6 adds a small optimization to reduce repeated block-state cache lookups during section compilation.

## Requirements

- JDK 25
- IntelliJ IDEA or another Java IDE with Gradle support

## Build

On Windows, run `gradlew.bat build`. On macOS/Linux, run `./gradlew build`.

The built mod jar will be `build/libs/ping-mod-26.3-1.6.6.jar`.

## Project details

- Mod version: 1.6.6

- Mod ID: `pingmod`
- Minecraft: 26.3
- Fabric Loader: 0.20.1
- Fabric API: 0.166.2+26.3
- Java: 25
