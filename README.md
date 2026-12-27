# [Collector's Reap](https://www.curseforge.com/minecraft/mc-mods/collectors-reap)
Farmer's Delight addon with foods scavenged from the wild.

<img src="https://i.imgur.com/PumpIKL.png" width="50%" height="auto" alt="Pescatarian Update Promo">

<a href="https://www.curseforge.com/minecraft/mc-mods/collectors-reap">
  <img src="https://cf.way2muchnoise.eu/full_807101_downloads.svg" alt="Curseforge Downloads">
</a>

[![NeoForge 1.21.1](https://github.com/duckgun13476/CollectorsReap/actions/workflows/build-1.21.1-neoforge.yml/badge.svg?branch=1.21.1-neoforge)](https://github.com/duckgun13476/CollectorsReap/actions/workflows/build-1.21.1-neoforge.yml)

### Building for NeoForge 1.21.1

Collector's Reap 1.5.40 requires NeoForge 21.1.235 or newer for Minecraft 1.21.1.
Install Farmer's Delight 1.3.1 or newer and Blueprint (tested with 8.0.8) on both the client and server.
The dragon fruit models and vines use Farmer's Delight crop templates and rope tags.

Use JDK 21 and run `./gradlew clean build` (Windows: `gradlew.bat clean build`).
The wrapper resolves the pinned Modrinth, Team Abnormals and CurseMaven artifacts in `build.gradle`.
For a local mirror, place all JARs listed in `modArtifacts` and `compileOnlyMods` in one directory
and pass `-PmodDepsDir=/absolute/path/to/mods`. Filenames and SHA-256 must match.
Other files are ignored. Gradle, NeoForge and mapping caches must already be populated
before adding `--offline`. The mod JAR is written to `build/libs/`.

### Optional integrations and existing worlds

Install the optional mods on both the server and the client. They are not bundled in the mod JAR.

- Boatload is optional. If installed, use exactly 6.0.2 (tested with Blueprint 8.0.8).
  NeoForge rejects other versions at startup. The 6.1.x boat registration API differs.
  Boatload enables the Lucuma furnace boat and large boat.
  Existing items keep their IDs and can be placed directly. Regular Lucuma boats and chest boats work without Boatload.
- Let Fish Love Reborn is optional. If installed, use [1.1.1 for NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/let-fish-love-reborn/files/8315689)
  (`1.1.1-mc1.21.1-neoforge`). NeoForge rejects other versions of `letfishlove` at startup.
  This integration enables breeding and hatching for platinum bass and tiger prawns.
  Feed platinum bass with tiger prawns and tiger prawns with seagrass.
  Existing roe items keep their IDs. For inert roe blocks placed before 1.5.36 or without
  Let Fish Love, use a shovel to collect the roe. Breaking them by hand loses the roe.
  Place the recovered roe back on open, still water to start the hatch timer.
