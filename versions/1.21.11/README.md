# Ping Mod 1.3.1 for Minecraft 1.21.11

This is the Fabric build for Minecraft 1.21.11. It hides a block only when full solid blocks enclose it on all six sides, preserving side-visible blocks. It also skips rendering mobs fully hidden behind solid blocks. Mob checks are cached for each game tick and cleared when leaving a world. Transparent blocks do not count as covers, and spectator mode always shows blocks and mobs.

The setting is available in **Options → Video Settings**, in Sodium's video settings when Sodium is installed, and from the **HCB** title-screen button. The setting is stored in `config/pingmod.properties`.

Build with JDK 25 and Gradle 9.8.2. The mod itself targets Java 21 by running `gradle -p versions/1.21.11 build` from the repository root. The built mod jar will be `versions/1.21.11/build/libs/ping-mod-1.21.11-1.3.1.jar`.
