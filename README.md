# Ping Mod

A Java Fabric client mod for Minecraft 26.3.

## Graphics API support

Minecraft 26.3 includes its own experimental Vulkan renderer alongside OpenGL. Ping Mod uses Minecraft's rendering APIs and does not ship a separate renderer or replace either graphics backend. On 26.3, choose **Options → Video Settings → Graphics API** and select **Prefer Vulkan (Experimental)** or **Prefer OpenGL**; Ping Mod's visibility and particle-culling features are intended to work with either backend. The mod does not force a graphics API. Compatibility should still be checked in-game on both settings before treating Vulkan support as fully verified.

The separate Minecraft 1.21.11 project remains OpenGL-only; it does not add Vulkan support or Vulkan-specific dependencies.

## Rendering optimizations

During chunk rendering, a block model is omitted only when full solid blocks enclose it on all six sides. If any side is open, the block remains visible from that side. Glass and other non-solid blocks do not count as covers. This block optimization also works in spectator mode. Fully enclosed block entities are skipped, and mobs fully hidden behind solid blocks are skipped in normal play while remaining visible in spectator mode.

**Particle culling:** single-quad particles more than 96 blocks from the camera are skipped during render-state extraction. Particle ticking and simulation continue, so distant effects are not frozen or deleted. Vanilla frustum culling still applies. The option can be toggled in Ping Mod's settings or Sodium's mod options when Sodium is installed. It is enabled by default and stored separately in `config/pingmod-particles.properties`.

The covered-block setting remains available in **Options → Video Settings** and is saved in `config/pingmod.properties`.

## Performance work

The section compiler reuses block-state reads within each section build and avoids repeated cache-index calculations. Visibility checks are reused for the current block, block-entity visibility is cached within a game tick, and mob occlusion results are cached with age and movement invalidation. Version 1.8.2 includes the responsive settings-menu layout and updated rounded controls alongside the existing rendering optimizations. Performance impact varies by scene and hardware; FPS improvements must be measured in-game rather than assumed.

All optimizations retain normal rendering as a fallback if visibility checks fail.

## Requirements

- JDK 25
- IntelliJ IDEA or another Java IDE with Gradle support

## Build

On Windows, run `gradlew.bat build`. On macOS/Linux, run `./gradlew build`.

The built mod jar will be `build/libs/ping-mod-26.3-1.8.2.jar`.

## Project details

- Mod version: 1.8.2
- Mod ID: `pingmod`
- Minecraft: 26.3
- Fabric Loader: 0.20.1
- Fabric API: 0.166.2+26.3
- Java: 25

## Settings menu

Version 1.8.2 includes a responsive settings screen designed to adapt to Minecraft's scaled GUI dimensions, with rounded controls and a separate description panel. Existing visibility and particle-culling toggles remain available.
