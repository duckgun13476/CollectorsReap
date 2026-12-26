# [Collector's Reap](https://www.curseforge.com/minecraft/mc-mods/collectors-reap)
Farmer's Delight addon with foods scavenged from the wild.

<img src="https://i.imgur.com/PumpIKL.png" width="50%" height="auto" alt="Pescatarian Update Promo">

<a href="https://www.curseforge.com/minecraft/mc-mods/collectors-reap">
  <img src="https://cf.way2muchnoise.eu/full_807101_downloads.svg" alt="Curseforge Downloads">
</a>

[![NeoForge 1.21.1](https://github.com/duckgun13476/CollectorsReap/actions/workflows/build-1.21.1-neoforge.yml/badge.svg?branch=1.21.1-neoforge)](https://github.com/duckgun13476/CollectorsReap/actions/workflows/build-1.21.1-neoforge.yml)

### Building for NeoForge 1.21.1

Use JDK 21 and run `./gradlew clean build` (Windows: `gradlew.bat clean build`).
The wrapper resolves the pinned Modrinth and Team Abnormals artifacts in `build.gradle`.
For a local mirror, place the seven exact JARs listed in `modArtifacts` in one directory
and pass `-PmodDepsDir=/absolute/path/to/mods`. Filenames and SHA-256 must match.
Other files are ignored. Gradle, NeoForge and mapping caches must already be populated
before adding `--offline`. The mod JAR is written to `build/libs/`.
