# Arcane Terminus 1.0.2 Release — Minecraft 1.21.1

## English

### Added

- Add knockback immunity while wearing Aegis's Blessing.

### Fixed

- Fix the Iridescent White Hole only responding to interactions at its center block; the full 3×3×3 area now accepts interactions such as using items and placing blocks.
- Fix ghost blocks remaining on the client after an Origin Jar explosion until the world was rejoined.
- Fix Aegis's Blessing failing to block lethal damage when its last shield charge was about to be depleted.
- Fix completed Arcane Terminus research entries not showing all of their recipes in the Thaumonomicon.
- Fix the Never-Dry Crucible missing break particles and destruction effects when broken.
- Fix aura nodes attached to a Node Anchor losing an aspect permanently after it reached zero.
- Fix the Iridescent White Hole halo and nearby terrain lighting shifting or clipping at certain camera angles and block edges.
- Fix the Transfinite Infusion background in the Thaumonomicon not matching the background shown in JEI.

### Changed

- Changed the Iridescent White Hole immunity rule: wearing any single piece of Infinity Armor now protects you from its repulsion instead of requiring the full set.
- Changed the Iridescent White Hole's redstone activation: a redstone block placed two blocks below it now raises it as well.
- Changed the Iridescent White Hole so raised white holes illuminate nearby terrain when the lighting option is enabled.
- Changed the default of `infer_external_aspects` to enabled, allowing Spatiotempus and Cosmos to be inferred from external mod items out of the box.

### Adjusted

- Adjusted the Iridescent White Hole's placement so it snaps one block above the clicked position, matching its 3×3×3 footprint.
- Adjusted the Iridescent White Hole's frame outline to be thicker and easier to see.
- Adjusted Essentia Jar tooltips to show only the stored aspect name without a separate amount line.
- Adjusted the displayed item size and position on the Primordial Infusion Pillar.

## 中文

### 新增

- 新增穿戴埃癸斯之庇佑时的击退免疫。

### 修复

- 修复虹彩白洞只有中心方块可交互的问题；整个3×3×3范围现在都可以进行使用物品、放置方块等交互。
- 修复万物起源之罐爆炸后客户端残留幽灵方块、需要重进世界才恢复的问题。
- 修复埃癸斯之庇佑在最后一层护盾即将耗尽时无法挡住致命伤害的问题。
- 修复已完成的奥术终末研究条目在魔导手册中没有显示全部配方的问题。
- 修复不涸之鼎被破坏时没有破坏粒子和方块破坏效果的问题。
- 修复连接节点锚的灵气节点在某种要素降到0后永久失去该要素的问题。
- 修复虹彩白洞的光晕与周围地形照明在特定视角和方块边缘出现偏移或截断的问题。
- 修复魔导手册中超限注魔的背景与JEI中显示不一致的问题。

### 更改

- 更改虹彩白洞的免疫规则：现在穿戴任意一件无尽护甲即可免疫斥力，不再需要全套。
- 更改虹彩白洞的红石激活规则：在白洞下方第二格放置红石块也能将其升起。
- 更改虹彩白洞的表现：升起的白洞在开启照明选项时会照亮附近地形。
- 将`infer_external_aspects`的默认值改为开启，默认即可从外部模组物品推断时空和宇宙要素。

### 调整

- 调整虹彩白洞的放置位置：现在会吸附到点击位置上方一格，贴合其3×3×3范围。
- 调整虹彩白洞的边框：轮廓更粗、更清晰。
- 调整源质罐的物品提示：只显示存储的要素名称，不再单独显示数量行。
- 调整元始注魔柱上展示物品的大小和位置。
