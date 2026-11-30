# Ping Mod 1.6.4 for Minecraft 1.21.11

This is the Fabric build for Minecraft 1.21.11. It hides a block only when full solid blocks enclose it on all six sides, preserving side-visible blocks. Transparent blocks do not count as covers. This block optimization also works in spectator mode. Fully enclosed block entities, including monster spawners and Trial Chamber spawners, are also skipped. Mobs fully hidden behind solid blocks are skipped in normal play and remain visible in spectator mode.

The setting is available in **Options → Video Settings**, in Sodium's video settings when Sodium is installed, and from the **HCB** title-screen button. The setting is stored in `config/pingmod.properties`.

Performance work reuses block-state reads during each section build, skips duplicate block-occlusion checks, and reuses block-entity visibility results within a game tick.

Build with JDK 25 and Gradle 9.8.2. The mod itself targets Java 21 by running `gradle -p versions/1.21.11 build` from the repository root. The built mod jar will be `versions/1.21.11/build/libs/ping-mod-1.21.11-1.6.4.jar`.
