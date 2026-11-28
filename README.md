# Ping Mod

A Java Fabric client mod for Minecraft 26.3.

## Covered block visibility

During chunk rendering, blocks directly below a full solid block are omitted from the render mesh. The client caches each visibility result briefly, clears the cache when the player changes block position, changes spectator state, or changes world, and expires entries so world edits are picked up. Spectator mode bypasses the rule and renders covered blocks.

Minecraft retains the actual block data; the cache stores only whether each position is covered.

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
