# Arcane Terminus recipes

**Minecraft 1.21.1 · NeoForge**

These examples let you grow budding amethyst with Pulvis Philosophorum and infuse a recovery compass at a Transfinite Matrix. Use a [data pack](#data-pack), [KubeJS](#kubejs) or [CraftTweaker](#crafttweaker). Pick one method to avoid duplicate recipes. All three use the same [blueprint](#blueprint) for the amethyst structure.

| Recipe type | What it requires |
| --- | --- |
| `arcane_terminus:pulvis_dust_trigger_multiblock` | Only Pulvis Philosophorum can activate this Thaumaturge multiblock. Salis Mundus cannot. |
| `arcane_terminus:limit_matrix_infusion` | A Transfinite Matrix. A standard Runic Matrix cannot start it. |

## Blueprint

Place an amethyst block on top of calcite. Use Pulvis Philosophorum on either block. The amethyst turns into budding amethyst. You keep the calcite and the dust.

Create a folder named `terminus_examples` in your world’s `datapacks` folder. Save the following two files inside it. For the compass alone, skip the blueprint file. Script users who only want the compass can skip the entire pack.

`pack.mcmeta`

```json
{
  "pack": {
    "pack_format": 48,
    "description": "Arcane Terminus recipe examples"
  }
}
```

`data/example/thaumaturge/blueprint/budding_amethyst.json`

```json
{
  "x_size": 1, "y_size": 2, "z_size": 1,
  "pattern": [["A"], ["C"]],
  "keys": {
    "A": {
      "source": {"type": "block", "block": "minecraft:amethyst_block"},
      "target": {"type": "state", "state": {"Name": "minecraft:budding_amethyst"}}
    },
    "C": {"source": {"type": "block", "block": "minecraft:calcite"}}
  }
}
```

The pattern reads from top to bottom. Each key describes a block to match. A key without a `target` leaves its block in place. The blueprint determines what changes in the world. The recipe’s `result` supplies the display item and crafting credit.

Reopen the world or restart the server after adding or changing a blueprint. For recipe edits alone, use `/reload`.

## Data pack

Save these files alongside the blueprint in the same pack. If you use a script below, leave out the two recipe files.

### Pulvis Philosophorum

Arcane Terminus uses this type to assemble the altar around a Transfinite Matrix. To make an existing Thaumaturge multiblock exclusive to Pulvis Philosophorum, replace its `thaumaturge:dust_trigger_multiblock` recipe under the same ID. Keep the blueprint and change the recipe type. A separate Salis Mundus recipe for the same structure would still work.

`data/example/recipe/budding_amethyst.json`

```json
{
  "type": "arcane_terminus:pulvis_dust_trigger_multiblock",
  "blueprint": "example:budding_amethyst",
  "result": {"id": "minecraft:budding_amethyst"}
}
```

### Transfinite Matrix

Place a compass on the central pedestal and one echo shard on each of two outer pedestals. Supply 16 Ordo and 8 Spatiotempus, then start the infusion.

`data/example/recipe/recovery_compass.json`

```json
{
  "type": "arcane_terminus:limit_matrix_infusion",
  "catalyst": {"item": "minecraft:compass"},
  "components": [
    {"item": "minecraft:echo_shard"},
    {"item": "minecraft:echo_shard"}
  ],
  "aspects": [
    {"aspect": "thaumaturge:ordo", "amount": 16},
    {"aspect": "arcane_terminus:spatiotempus", "amount": 8}
  ],
  "result": {"id": "minecraft:recovery_compass"}
}
```

Each entry in `components` takes one pedestal. Order is irrelevant. The recipe accepts 1–64 entries and requires at least one aspect. Use either `result` for a new stack or `catalyst_patch` to change components on the central item.

The Transfinite Matrix checks unlocked exclusive recipes first. It can still run regular Thaumaturge infusions. To restrict an existing infusion, replace it under its original recipe ID and change its `type`. Adding a second recipe under another ID leaves the original available.

## KubeJS

Save as `kubejs/server_scripts/terminus.js`. The amethyst recipe uses the [blueprint](#blueprint) above.

```js
ServerEvents.recipes(event => {
  event.custom({
    type: 'arcane_terminus:pulvis_dust_trigger_multiblock',
    blueprint: 'example:budding_amethyst',
    result: { id: 'minecraft:budding_amethyst' }
  }).id('example:budding_amethyst')

  event.custom({
    type: 'arcane_terminus:limit_matrix_infusion',
    catalyst: { item: 'minecraft:compass' },
    components: [
      { item: 'minecraft:echo_shard' },
      { item: 'minecraft:echo_shard' }
    ],
    aspects: [
      { aspect: 'thaumaturge:ordo', amount: 16 },
      { aspect: 'arcane_terminus:spatiotempus', amount: 8 }
    ],
    result: { id: 'minecraft:recovery_compass' }
  }).id('example:recovery_compass')
})
```

## CraftTweaker

Save as `scripts/terminus.zs`. The recipe manager supplies the type. The amethyst recipe uses the same [blueprint](#blueprint).

```zenscript
<recipetype:arcane_terminus:pulvis_dust_trigger_multiblock>.addJsonRecipe("budding_amethyst", {
    "blueprint": "example:budding_amethyst",
    "result": {"id": "minecraft:budding_amethyst"}
});

<recipetype:arcane_terminus:limit_matrix_infusion>.addJsonRecipe("recovery_compass", {
    "catalyst": {"item": "minecraft:compass"},
    "components": [
        {"item": "minecraft:echo_shard"},
        {"item": "minecraft:echo_shard"}
    ],
    "aspects": [
        {"aspect": "thaumaturge:ordo", "amount": 16},
        {"aspect": "arcane_terminus:spatiotempus", "amount": 8}
    ],
    "result": {"id": "minecraft:recovery_compass"}
});
```

## Research requirements

Both types accept Thaumaturge’s optional `research` field. Add it at the top level of the recipe to require completion of the Infusion research.

`"research": {"entry": "thaumaturge:infusion"}`

To unlock the recipe at a particular stage, include `stage` in the research object, for example `{"entry": "arcane_terminus:limit_matrix", "stage": 1}`. The gate controls crafting. To show a recipe in the Thaumonomicon, reference its ID in the research entry’s `recipes` list.
