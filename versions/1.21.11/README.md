# Ping Mod 1.1.5 for Minecraft 1.21.11

This is the Fabric build for Minecraft 1.21.11. It hides blocks directly below full, solid blocks while rendering chunks. Transparent blocks do not cover blocks, and spectator mode always shows them.

The setting is available in **Options → Video Settings**, in Sodium's video settings when Sodium is installed, and from the **HCB** title-screen button. The setting is stored in `config/pingmod.properties`.

Build with JDK 25 and Gradle 9.8.2. The mod itself targets Java 21 by running `gradle -p versions/1.21.11 build` from the repository root.
