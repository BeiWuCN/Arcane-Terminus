# Arcane Terminus recipes

**Minecraft 1.21.1 · NeoForge**

These examples let you grow budding amethyst with Pulvis Philosophorum and infuse a recovery compass at a Transfinite Matrix. Choose one set of examples to avoid duplicate recipes.

- [KubeJS with KubeJS Thaumaturge](#with-kubejs-thaumaturge) can define everything in one script.
- [Data packs](#data-pack), [KubeJS alone](#without-kubejs-thaumaturge) and [CraftTweaker](#crafttweaker) use the [blueprint file](#blueprint) below.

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

### With KubeJS Thaumaturge

Install [KubeJS Thaumaturge](https://www.curseforge.com/minecraft/mc-mods/kubejs-thaumaturge) alongside KubeJS. Save this single script as `kubejs/server_scripts/terminus.js`. It creates the blueprint and both recipes, so you can skip the data pack.

```js
ServerEvents.registry('thaumaturge:blueprint', event => {
  event.create('example:budding_amethyst').json({
    x_size: 1, y_size: 2, z_size: 1,
    pattern: [['A'], ['C']],
    keys: {
      A: {
        source: { type: 'block', block: 'minecraft:amethyst_block' },
        target: { type: 'state', state: { Name: 'minecraft:budding_amethyst' } }
      },
      C: { source: { type: 'block', block: 'minecraft:calcite' } }
    }
  })
})

ServerEvents.recipes(event => {
  event.recipes.arcane_terminus.pulvis_dust_trigger_multiblock(
    Item.of('minecraft:budding_amethyst'),
    'example:budding_amethyst'
  ).id('example:budding_amethyst')

  event.recipes.arcane_terminus.limit_matrix_infusion(
    Item.of('minecraft:recovery_compass'),
    'minecraft:compass',
    ['minecraft:echo_shard', 'minecraft:echo_shard'],
    [
      { aspect: 'thaumaturge:ordo', amount: 16 },
      { aspect: 'arcane_terminus:spatiotempus', amount: 8 }
    ]
  ).instability(2).research({ entry: 'arcane_terminus:limit_matrix', stage: 1 })
   .id('example:recovery_compass')
})
```

The two methods take the same arguments as their Thaumaturge counterparts. Both accept `.research(...)`. The compass example requires stage 1 of the Transfinite Matrix research. Remove `.research(...)` to make it available to everyone.

| Method on `event.recipes.arcane_terminus` | Arguments in order |
| --- | --- |
| `pulvis_dust_trigger_multiblock` | Result stack, blueprint ID |
| `limit_matrix_infusion` | Result stack, central ingredient, outer ingredients, essentia |

After editing `ServerEvents.registry`, reopen the world or restart the server. Changes inside `ServerEvents.recipes` take effect on `/reload`.

### Without KubeJS Thaumaturge

Use `event.custom` in `kubejs/server_scripts/terminus.js` and supply the [blueprint](#blueprint) in a data pack.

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
