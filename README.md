# Ping Mod

A Java Fabric starter project for Minecraft 26.3.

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

The project separates common and client code so client rendering features can live under `src/client/java`.
