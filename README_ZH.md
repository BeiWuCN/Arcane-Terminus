# Arcane Terminus

[English](README.md)

Thaumaturge 与 Re:Avaritia 的终局联动：法杖部件、源质设备、节点锚和研究。

作者：**BeiWuCN、Black_Moss**

- Minecraft **1.21.1** · NeoForge **21.1.268+** · Java **21**
- 需要**Thaumaturge 1.2.0+**、**Re:Avaritia 1.4.5+**及其各自的前置。

Gradle会自动获取开发用的可选模组，包括[Botania Revived 3.0.9](https://www.curseforge.com/minecraft/mc-mods/botania-revived/files/10478168)、Forgotten Relics Plus、AE2、神秘能源CE和Caster's Gauntlet。

```powershell
./gradlew build     # 构建，成品在 build/libs
./gradlew runClient # 开发客户端
./gradlew runData   # 生成数据
```

用`./gradlew runClient -PminimalRuntime -PclientDir=build/minimal-client`在独立目录启动，可跳过可选依赖和`run/mods`中的额外模组。前置均需单独安装。

[研究记录](docs/RESEARCH_RECORDS_ZH.md) · [世界观 · 终焉学手记](WORLD_LORE_ZH.md) · [后续计划](todo.md)

[LGPL-3.0](LICENSE.md)。无限要素图标改编自 [Game-icons.net 的 CC0 素材](https://game-icons.net/1x1/various-artists/infinity.html/)。感谢 [Thaumaturge](https://github.com/Leclowndu93150/Thaumaturge) 与 [Re:Avaritia](https://github.com/Nova-Committee/Re-Avaritia)。
