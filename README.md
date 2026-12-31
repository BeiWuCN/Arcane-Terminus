# Arcane Terminus

[中文](README_ZH.md)

Endgame integration between Thaumaturge and Re:Avaritia: wand parts, essentia machines, node anchors and research.

Authors: **BeiWuCN, Black_Moss**

- Minecraft **1.21.1** · NeoForge **21.1.268+** · Java **21**
- Requires **Thaumaturge 1.2.0+** and **Re:Avaritia 1.4.5+** with their prerequisites.

Gradle resolves the optional development mods, including [Botania Revived 3.0.9](https://www.curseforge.com/minecraft/mc-mods/botania-revived/files/10478168), Forgotten Relics Plus, AE2, Thaumic Energistics CE and Caster's Gauntlet.

```powershell
./gradlew build     # JAR in build/libs
./gradlew runClient # Development client
./gradlew runData   # Data generation
```

Use `./gradlew runClient -PminimalRuntime -PclientDir=build/minimal-client` to run without optional dependencies or the mods in `run/mods`. Dependencies are not bundled.

[Research records](docs/RESEARCH_RECORDS_ZH.md) · [World lore](WORLD_LORE_ZH.md) · [Plans](todo.md)

[LGPL-3.0](LICENSE.md). Infinitus icon adapted from [Game-icons.net CC0 artwork](https://game-icons.net/1x1/various-artists/infinity.html/). Thanks to [Thaumaturge](https://github.com/Leclowndu93150/Thaumaturge) and [Re:Avaritia](https://github.com/Nova-Committee/Re-Avaritia).
[Time Trap](https://game-icons.net/1x1/lorc/time-trap.html) and [Concentric Crescents](https://game-icons.net/1x1/lorc/concentric-crescents.html) by Lorc, resized for the Spacetime and Cosmos aspects, [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
