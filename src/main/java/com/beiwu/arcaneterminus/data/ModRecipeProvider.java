package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.recipe.LimitMatrixInfusionRecipe;
import com.beiwu.arcaneterminus.registry.ATAspects;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaJar;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.item.PhialItem;
import com.leclowndu93150.thaumaturge.data.recipe.builders.InfusionRecipeBuilder;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.common.crafting.recipe.ShapedTableCraftingRecipe;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import committee.nova.mods.avaritia.init.registry.ModDataComponents;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends RecipeProvider {
    private HolderGetter<IAspect> aspects;

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output, HolderLookup.Provider provider) {
        aspects = provider.lookupOrThrow(IAspect.REGISTRY_KEY);
        materials(output);
        wandParts(output);
        relics(output);
        alchemy(output);
        nodesAndInfusion(output);
        workshop(output);
    }

    private void workshop(RecipeOutput output) {
        var exclusive = new LimitMatrixOutput(output);
        infusion(ATItems.DEVOURER_CHEST, TTItems.HUNGRY_CHEST)
                .component(Ingredient.of(TTItems.SEAL_PICKUP_ADVANCED))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(Items.ENDER_CHEST))
                .component(Ingredient.of(ModItems.neutron_gear))
                .component(Ingredient.of(ModItems.infinity_catalyst))
                .component(Ingredient.of(TTItems.SEAL_FILL_ADVANCED))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(Items.ENDER_CHEST))
                .component(Ingredient.of(ModItems.neutron_gear))
                .component(Ingredient.of(ModItems.endest_pearl))
                .aspect(TTAspects.VACUOS, jars(6)).aspect(TTAspects.DESIDERIUM, jars(6))
                .aspect(TTAspects.ORDO, jars(4)).aspect(TTAspects.MOTUS, jars(6))
                .aspect(ATAspects.SPATIOTEMPUS, 1500).aspect(ATAspects.INFINITAS, 500)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(10).gate(researchStage(ATItems.DEVOURER_CHEST, 1)).save(exclusive);

        infusion(ATItems.ERUDITE_MATRIX, TTItems.BRAIN_BOX)
                .component(Ingredient.of(ATItems.AKASHIC_RECORDS))
                .component(Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE))
                .component(Ingredient.of(TTItems.JAR_BRAIN))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE))
                .component(Ingredient.of(TTItems.MORPHIC_RESONATOR))
                .component(Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE))
                .component(Ingredient.of(TTItems.JAR_BRAIN))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE))
                .aspect(TTAspects.COGNITIO, 4096).aspect(TTAspects.ORDO, 2048)
                .aspect(TTAspects.MACHINA, 1024).aspect(TTAspects.ALKIMIA, 2048)
                .aspect(ATAspects.COSMOS, 1500).aspect(ATAspects.INFINITAS, 1000)
                .instability(12).gate(researchStage(ATItems.ERUDITE_MATRIX, 1)).save(exclusive);

        infusion(ATItems.OMNISEAL, TTItems.SEAL_PICKUP_ADVANCED)
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(TTItems.SEAL_FILL_ADVANCED))
                .component(Ingredient.of(TTItems.SEAL_EMPTY_ADVANCED))
                .component(Ingredient.of(TTItems.SEAL_PROVIDER))
                .component(Ingredient.of(TTItems.SEAL_STOCK))
                .component(Ingredient.of(TTItems.SEAL_HARVEST))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(TTItems.SEAL_LUMBER))
                .component(Ingredient.of(TTItems.SEAL_BREAKER_ADVANCED))
                .component(Ingredient.of(TTItems.SEAL_USE))
                .component(Ingredient.of(TTItems.SEAL_GUARD_ADVANCED))
                .component(Ingredient.of(TTItems.SEAL_BUTCHER))
                .aspect(TTAspects.MACHINA, 2048).aspect(TTAspects.COGNITIO, 2048)
                .aspect(TTAspects.ORDO, 1024).aspect(TTAspects.MOTUS, 2048)
                .aspect(ATAspects.SPATIOTEMPUS, 2500).aspect(ATAspects.INFINITAS, 1000)
                .instability(12).gate(researchStage(ATItems.OMNISEAL, 1)).save(exclusive);
    }

    private void materials(RecipeOutput output) {
        jarRecipe(output, ATItems.CRYSTAL_MATRIX_JAR, TTItems.JAR_NORMAL, ATItems.CRYSTAL_MATRIX_PLATE,
                Items.AMETHYST_SHARD, TTItems.TUBE_FILTER, 250);
        jarRecipe(output, ATItems.NEUTRONIUM_JAR, ATItems.CRYSTAL_MATRIX_JAR, ATItems.NEUTRON_PLATE,
                ModItems.neutron_gear, TTItems.TUBE_BUFFER, 1000);
        jarRecipe(new LimitMatrixOutput(output), ATItems.INFINITY_JAR, ATItems.NEUTRONIUM_JAR, ATItems.INFINITY_PLATE,
                ModItems.infinity_catalyst, ATItems.LIMIT_ALCHEMICAL_CONSTRUCT, 4000);
        plate(output, ModItems.crystal_matrix_ingot, ATItems.CRYSTAL_MATRIX_PLATE);
        plate(output, ModItems.neutron_ingot, ATItems.NEUTRON_PLATE);
        plate(output, ModItems.infinity_ingot, ATItems.INFINITY_PLATE);

        // 极元始珍珠
        infusion(ATItems.EXTREMELY_PRIMORDIAL_PEARL, TTItems.PRIMORDIAL_PEARL)
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .aspect(TTAspects.AURAM, jars(4))
                .aspect(ATAspects.TERMINUS, 250)
                .instability(10)
                .gate(researchStage(ATItems.EXTREMELY_PRIMORDIAL_PEARL, 1))
                .unlockedBy("has", has(TTItems.PRIMORDIAL_PEARL.get()))
                .save(output);

        // 阿卡西记录
        infusion(ATItems.AKASHIC_RECORDS, Items.PAPER)
                .component(Ingredient.of(TTItems.CURIO_RITES))
                .component(Ingredient.of(TTItems.CURIO_PRESERVED))
                .component(CompoundIngredient.of(
                        DataComponentIngredient.of(false, DataComponents.DAMAGE, 0, TTItems.PRIMORDIAL_PEARL.get()),
                        Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL)))
                .component(Ingredient.of(TTItems.CURIO_ARCANE))
                .component(Ingredient.of(TTItems.PECH_WAND))
                .component(Ingredient.of(TTItems.CURIO_ANCIENT))
                .component(Ingredient.of(ModItems.infinity_catalyst))
                .component(Ingredient.of(TTItems.CURIO_KNOWLEDGE))
                .aspect(TTAspects.AER, jars(4))
                .aspect(TTAspects.IGNIS, jars(4))
                .aspect(TTAspects.AQUA, jars(4))
                .aspect(TTAspects.TERRA, jars(4))
                .aspect(TTAspects.ORDO, jars(4))
                .aspect(TTAspects.PERDITIO, jars(4))
                .aspect(TTAspects.COGNITIO, jars(4))
                .instability(4)
                .gate(researchStage(ATItems.AKASHIC_RECORDS, 1))
                .unlockedBy("has", has(TTItems.CURIO_KNOWLEDGE.get()))
                .save(output);

        // 贤者之尘
        infusion(ATItems.PULVIS_PHILOSOPHORUM, TTItems.SALIS_MUNDUS)
                .component(Ingredient.of(TTItems.AMBER.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_AER.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_IGNIS.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_AQUA.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_TERRA.get()))
                .component(Ingredient.of(ModItems.infinity_catalyst.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_ORDO.get()))
                .component(Ingredient.of(TTBlocks.CRYSTAL_PERDITIO.get()))
                .aspect(TTAspects.AURAM, jars(20))
                .aspect(TTAspects.DESIDERIUM, jars(20))
                .aspect(TTAspects.ALKIMIA, jars(20))
                .aspect(TTAspects.ORDO, jars(20))
                .aspect(TTAspects.SPIRITUS, jars(20))
                .aspect(TTAspects.VITREUS, jars(20))
                .instability(10)
                .gate(researchStage(ATItems.PULVIS_PHILOSOPHORUM, 1))
                .unlockedBy("has", has(TTItems.SALIS_MUNDUS.get()))
                .save(output);

        // 极限框架
        ShapedRecipePattern limitFramePattern = ShapedRecipePattern.of(Map.of(
                        'N', Ingredient.of(Blocks.NETHERITE_BLOCK),
                        'P', Ingredient.of(ATItems.NEUTRON_PLATE.get()),
                        'B', Ingredient.of(Blocks.BEDROCK),
                        'D', Ingredient.of(Blocks.REINFORCED_DEEPSLATE),
                        'G', Ingredient.of(ModItems.neutron_gear.get()),
                        'S', Ingredient.of(ATItems.PRIMORDIAL_STONE.get())),
                "NNPNNNPNN",
                "N   G   N",
                "N GDDDG N",
                "P DDBDD P",
                "NGDBSBDGN",
                "P DDBDD P",
                "N GDDDG N",
                "N   G   N",
                "NNPNNNPNN");
        output.accept(ArcaneTerminus.identifier("limit_frame"),
                new ShapedTableCraftingRecipe(limitFramePattern,
                        new ItemStack(ATItems.LIMIT_FRAME.get()), 4, false), null);
    }

    private void wandParts(RecipeOutput output) {
        table(output, ATItems.NEUTRONIUM_WAND_ROD.getId(),
                ATItems.NEUTRONIUM_WAND_ROD.toStack(), Map.of(
                        'I', Ingredient.of(ModItems.neutron_ingot),
                        'P', Ingredient.of(ATItems.NEUTRON_PLATE),
                        'B', Ingredient.of(ModBlocks.neutron),
                        'E', Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL),
                        'R', Ingredient.of(TTItems.STAFF_ROD_PRIMAL)),
                "      II ",
                "     IPBI",
                "    IPEPI",
                "   IPBPI ",
                "  IPRPI  ",
                " IPBPI   ",
                "IPEPI    ",
                "IBPI     ",
                " II      ");

        table(output, ArcaneTerminus.identifier("crystal_inter_wand_cap"),
                ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP.toStack(), Map.of(
                        'P', Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE),
                        'C', Ingredient.of(ModItems.crystal_matrix_ingot),
                        'L', Ingredient.of(ModBlocks.diamond_lattice_block),
                        'B', Ingredient.of(ModBlocks.crystal_matrix),
                        'V', Ingredient.of(TTItems.WAND_CAP_VOID),
                        'Q', Ingredient.of(TTItems.QUICKSILVER),
                        'S', singularity("thaumium"),
                        'G', Ingredient.of(TTItems.MIRRORED_GLASS)),
                "BCCP     ",
                "CBGGCL   ",
                "CGGQQPL  ",
                "PGQSBGPL ",
                " CQBVGCPL",
                " LPGGGCPL",
                "  LPCCP  ",
                "   LPP   ",
                "    LL   ");

        infusion(ATItems.CRYSTAL_MATRIX_WAND_CAP, ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP)
                .component(Ingredient.of(TTItems.CRYSTAL_IGNIS))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(TTItems.CRYSTAL_AER))
                .component(Ingredient.of(TTItems.PRIMAL_CHARM))
                .component(Ingredient.of(TTItems.CRYSTAL_TERRA))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(TTItems.CRYSTAL_AQUA))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(TTItems.CRYSTAL_ORDO))
                .component(Ingredient.of(TTItems.PRIMAL_CHARM))
                .component(Ingredient.of(TTItems.CRYSTAL_PERDITIO))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .aspect(TTAspects.PRAECANTATIO, jars(24))
                .aspect(TTAspects.POTENTIA, jars(24))
                .aspect(TTAspects.AURAM, jars(8))
                .aspect(TTAspects.VITREUS, jars(6))
                .aspect(TTAspects.IGNIS, jars(4))
                .aspect(TTAspects.AER, jars(4))
                .aspect(TTAspects.TERRA, jars(4))
                .aspect(TTAspects.AQUA, jars(4))
                .aspect(TTAspects.ORDO, jars(4))
                .aspect(TTAspects.PERDITIO, jars(4))
                .aspect(ATAspects.COSMOS, 2000)
                .aspect(ATAspects.INFINITAS, 500)
                .instability(7)
                .gate(researchStage(ATItems.CRYSTAL_MATRIX_WAND_CAP, 2))
                .save(output);

        table(output, ATItems.INFINITY_WAND_CAP.getId(),
                ATItems.INFINITY_WAND_CAP.toStack(), Map.of(
                        'P', Ingredient.of(ATItems.INFINITY_PLATE),
                        'I', Ingredient.of(ModItems.infinity_ingot),
                        'B', Ingredient.of(ModBlocks.infinity),
                        'S', Ingredient.of(ModItems.eternal_singularity),
                        'C', Ingredient.of(ATItems.CRYSTAL_MATRIX_WAND_CAP),
                        'X', Ingredient.of(ATItems.INFINITUS_CRYSTAL)),
                "BPPP     ",
                "PBIIIP   ",
                "PIIXXIIP ",
                "PIXSXIIPP",
                " IXXXBIIP",
                " PIIBCIPP",
                "  IIIIP  ",
                "  PPIP   ",
                "   PPP   ");

        table(output, ATItems.ARCANE_SINGULARITY_FOCUS.getId(),
                ATItems.ARCANE_SINGULARITY_FOCUS.toStack(), Map.ofEntries(
                        Map.entry('I', Ingredient.of(TTItems.CRYSTAL_IGNIS)),
                        Map.entry('D', Ingredient.of(TTItems.CRYSTAL_PERDITIO)),
                        Map.entry('W', Ingredient.of(TTItems.CRYSTAL_AQUA)),
                        Map.entry('T', Ingredient.of(TTItems.CRYSTAL_TERRA)),
                        Map.entry('Y', Ingredient.of(TTItems.CRYSTAL_AER)),
                        Map.entry('O', Ingredient.of(TTItems.CRYSTAL_ORDO)),
                        Map.entry('A', Ingredient.of(TTItems.CAUSALITY_COLLAPSER)),
                        Map.entry('E', Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL)),
                        Map.entry('S', singularity("void")),
                        Map.entry('F', DataComponentIngredient.of(true, TTItems.FOCUS_3.toStack())),
                        Map.entry('P', Ingredient.of(ModItems.endest_pearl)),
                        Map.entry('L', Ingredient.of(ModItems.diamond_lattice)),
                        Map.entry('B', Ingredient.of(ModItems.infinity_ingot))),
                "  IILII  ",
                " DD   OO ",
                " D BLB O ",
                "D LEPSL O",
                "YALPFPLAW",
                "Y LSPEL W",
                " Y BLB W ",
                " Y     W ",
                "  TTLTT  ");
    }

    private void relics(RecipeOutput output) {
        infusion(ATItems.SIBYL_LEAF, Items.OAK_LEAVES)
                .component(Ingredient.of(TTBlocks.CRYSTAL_TERRA.get()))
                .component(Ingredient.of(TTItems.PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(TTBlocks.ETHEREAL_BLOOM.get()))
                .component(Ingredient.of(Items.SUGAR_CANE))
                .component(Ingredient.of(TTItems.CURIO_PRESERVED.get()))
                .component(Ingredient.of(ModItems.blaze_cube.get()))
                .component(Ingredient.of(ModItems.infinity_nugget.get()))
                .component(Ingredient.of(TTBlocks.PLANT_SHIMMERLEAF.get()))
                .component(Ingredient.of(Items.BONE_MEAL))
                .component(DataComponentIngredient.of(false, PhialItem.makeFilled(aspects.getOrThrow(TTAspects.LUX))))
                .aspect(ATAspects.INFINITAS, 500)
                .aspect(TTAspects.AURAM, jars(4))
                .aspect(TTAspects.LUX, jars(4))
                .aspect(TTAspects.HERBA, jars(4))
                .aspect(TTAspects.AER, jars(4))
                .instability(6)
                .gate(researchStage(ATItems.SIBYL_LEAF, 1))
                .unlockedBy("has", has(Items.OAK_LEAVES))
                .save(output);

        // 下笔如有神之笔与墨
        infusion(ATItems.INFINITY_SCRIBING_TOOLS, TTItems.SCRIBING_TOOLS)
                .component(Ingredient.of(Items.GLOW_INK_SAC))
                .component(Ingredient.of(ATItems.SIBYL_LEAF.get()))
                .component(Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL.get()))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL.get()))
                .component(Ingredient.of(ATItems.AKASHIC_RECORDS.get()))
                .aspect(TTAspects.PERMUTATIO, jars(8))
                .aspect(TTAspects.SENSUS, jars(8))
                .aspect(TTAspects.DESIDERIUM, jars(8))
                .aspect(TTAspects.VACUOS, jars(8))
                .instability(4)
                .gate(new ResearchGate(ArcaneTerminus.identifier("qalam"), Optional.of(1), false))
                .unlockedBy("has", has(ATItems.EXTREMELY_PRIMORDIAL_PEARL.get()))
                .save(output);

        infusion(ATItems.CAUSALITY_COLLAPSER_PEARL, ModItems.endest_pearl)
                .component(Ingredient.of(TTItems.CAUSALITY_COLLAPSER))
                .component(Ingredient.of(TTItems.MORPHIC_RESONATOR))
                .component(Ingredient.of(ModItems.neutron_ingot))
                .component(Ingredient.of(TTItems.VOID_SEED))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(TTItems.CAUSALITY_COLLAPSER))
                .component(Ingredient.of(TTItems.SALIS_MUNDUS))
                .component(Ingredient.of(ModItems.neutron_ingot))
                .component(Ingredient.of(TTItems.VOID_SEED))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .aspect(ATAspects.SPATIOTEMPUS, 2500)
                .aspect(TTAspects.VACUOS, jars(24))
                .aspect(TTAspects.PERDITIO, jars(8))
                .aspect(TTAspects.ALIENIS, jars(8))
                .aspect(ATAspects.COSMOS, 2000)
                .aspect(TTAspects.MOTUS, jars(6))
                .aspect(TTAspects.POTENTIA, jars(4))
                .aspect(ATAspects.TERMINUS, 1000)
                .instability(10)
                .gate(researchStage(ATItems.CAUSALITY_COLLAPSER_PEARL, 1))
                .save(new LimitMatrixOutput(output));

        var lethe = infusionWithEmptyContainer(ATItems.LETHE_WATER, TTItems.PHIAL);
        for (int half = 0; half < 2; half++) {
            lethe.component(Ingredient.of(TTItems.BUCKET_PURIFYING))
                    .component(Ingredient.of(TTItems.BATH_SALTS))
                    .component(Ingredient.of(TTItems.ETHEREAL_BLOOM))
                    .component(Ingredient.of(Items.ECHO_SHARD))
                    .component(Ingredient.of(Items.GHAST_TEAR))
                    .component(Ingredient.of(TTItems.SANITY_SOAP));
        }
        lethe.aspect(TTAspects.COGNITIO, jars(8))
                .aspect(TTAspects.AQUA, jars(8))
                .aspect(TTAspects.SPIRITUS, jars(6))
                .aspect(TTAspects.ORDO, jars(4))
                .aspect(TTAspects.ALIENIS, jars(4))
                .aspect(TTAspects.VACUOS, jars(4))
                .aspect(TTAspects.ALKIMIA, jars(4))
                .aspect(ATAspects.SPATIOTEMPUS, 500)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(6)
                .gate(researchStage(ATItems.LETHE_WATER, 1))
                .save(output);

        infusion(ATItems.AEGIS_GIRDLE, TTItems.GIRDLE_FANCY)
                .component(Ingredient.of(ModItems.infinity_shield))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ModItems.infinity_totem))
                .component(Ingredient.of(ModBlocks.neutron))
                .aspect(TTAspects.PRAEMUNIO, jars(48))
                .aspect(TTAspects.POTENTIA, jars(24))
                .aspect(TTAspects.VICTUS, jars(8))
                .aspect(TTAspects.ORDO, jars(8))
                .aspect(TTAspects.VINCULUM, jars(4))
                .aspect(TTAspects.PRAECANTATIO, jars(8))
                .aspect(ATAspects.COSMOS, 3000)
                .aspect(ATAspects.INFINITAS, 1000)
                .aspect(ATAspects.SPATIOTEMPUS, 1000)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(10)
                .gate(researchStage(ATItems.AEGIS_GIRDLE, 1))
                .save(new LimitMatrixOutput(output));

        var sponge = infusion(TTItems.CREATIVE_FLUX_SPONGE, Items.SPONGE);
        var urn = infusionWithEmptyContainer(ATItems.HALAHALA_URN, ModItems.infinity_bucket);
        urn.component(Ingredient.of(TTItems.CREATIVE_FLUX_SPONGE));
        for (int side = 0; side < 2; side++) {
            sponge.component(singularity("void"))
                    .component(Ingredient.of(TTItems.FLUX_SCRUBBER))
                    .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                    .component(Ingredient.of(ModItems.infinity_catalyst))
                    .component(Ingredient.of(TTItems.FLUX_SCRUBBER))
                    .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL));
            urn.component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                    .component(Ingredient.of(TTItems.ETHEREAL_BLOOM))
                    .component(Ingredient.of(ModBlocks.crystal_matrix))
                    .component(Ingredient.of(TTItems.VOID_SIPHON))
                    .component(Ingredient.of(TTItems.ETHEREAL_BLOOM))
                    .component(Ingredient.of(ModBlocks.crystal_matrix));
        }
        sponge.aspect(TTAspects.VACUOS, jars(32))
                .aspect(TTAspects.VITIUM, jars(24))
                .aspect(TTAspects.AURAM, jars(16))
                .aspect(TTAspects.ORDO, jars(8))
                .aspect(ATAspects.SPATIOTEMPUS, 2000)
                .aspect(ATAspects.INFINITAS, 1000)
                .aspect(ATAspects.TERMINUS, 1000)
                .instability(10)
                .gate(researchStage(ATItems.HALAHALA_URN, 2))
                .save(new LimitMatrixOutput(output));

        urn.aspect(TTAspects.ALKIMIA, jars(32))
                .aspect(TTAspects.VACUOS, jars(24))
                .aspect(TTAspects.VITIUM, jars(24))
                .aspect(TTAspects.PERMUTATIO, jars(8))
                .aspect(TTAspects.HERBA, jars(8))
                .aspect(TTAspects.AQUA, jars(8))
                .aspect(ATAspects.SPATIOTEMPUS, 1500)
                .aspect(ATAspects.INFINITAS, 1000)
                .aspect(ATAspects.TERMINUS, 1000)
                .instability(10)
                .gate(researchStage(ATItems.HALAHALA_URN, 2))
                .save(new LimitMatrixOutput(output));
    }

    private void alchemy(RecipeOutput output) {
        table(output, ATItems.LIMIT_ALCHEMICAL_CONSTRUCT.getId(),
                ATItems.LIMIT_ALCHEMICAL_CONSTRUCT.toStack(2), Map.of(
                        'N', Ingredient.of(ATItems.NEUTRON_PLATE),
                        'F', Ingredient.of(ATItems.LIMIT_FRAME),
                        'C', Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE),
                        'V', Ingredient.of(TTItems.TUBE_VALVE),
                        'T', Ingredient.of(TTItems.TUBE),
                        'G', Ingredient.of(ModItems.neutron_gear),
                        'A', Ingredient.of(TTItems.ADVANCED_ALCHEMICAL_CONSTRUCT),
                        'X', Ingredient.of(ATItems.INFINITUS_CRYSTAL),
                        'B', singularity("brass")),
                "GNNNVNNNG",
                "NCCCTCCCN",
                "NCTTATTCN",
                "NCTFXFTCN",
                "VTAXBXATV",
                "NCTFXFTCN",
                "NCTTATTCN",
                "NCCCTCCCN",
                "GNNNVNNNG");

        table(output, ATItems.NEUTRONIUM_CRUCIBLE.getId(),
                ATItems.NEUTRONIUM_CRUCIBLE.toStack(), Map.of(
                        'N', Ingredient.of(ModBlocks.neutron),
                        'P', Ingredient.of(ATItems.NEUTRON_PLATE),
                        'I', Ingredient.of(ModItems.neutron_ingot),
                        'U', Ingredient.of(TTItems.EVERFULL_URN),
                        'C', Ingredient.of(TTItems.CRUCIBLE),
                        'W', Ingredient.of(TTItems.CRYSTAL_AQUA),
                        'B', Ingredient.of(ModBlocks.blaze_cube_block),
                        'F', Ingredient.of(ModItems.star_fuel),
                        'T', Ingredient.of(TTItems.TUBE_VALVE),
                        'D', Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM)),
                "NPPPPPPPN",
                "IU     UI",
                " T W W T ",
                "IP BBB PI",
                "N DBCBD N",
                "IP F F PI",
                "NIIIBIIIN",
                "IP     PI",
                "NN     NN");

        infusion(ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, TTItems.SMELTER_VOID)
                .component(Ingredient.of(ModBlocks.dense_neutron_collector))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(ModBlocks.dense_neutron_compressor))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .component(Ingredient.of(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(ATItems.INFINITY_PLATE))
                .aspect(TTAspects.ALKIMIA, jars(32))
                .aspect(ATAspects.COSMOS, 5000)
                .aspect(TTAspects.IGNIS, jars(24))
                .aspect(TTAspects.MACHINA, jars(8))
                .aspect(TTAspects.VACUOS, jars(8))
                .aspect(TTAspects.PERDITIO, jars(8))
                .aspect(ATAspects.SPATIOTEMPUS, 1500)
                .aspect(TTAspects.METALLUM, jars(8))
                .aspect(ATAspects.INFINITAS, 500)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(9)
                .gate(researchStage(ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, 2))
                .save(new LimitMatrixOutput(output));

        table(output, ATItems.NEUTRONIUM_ALEMBIC.getId(),
                ATItems.NEUTRONIUM_ALEMBIC.toStack(), Map.of(
                        'N', Ingredient.of(ATItems.NEUTRON_PLATE),
                        'G', Ingredient.of(TTItems.MIRRORED_GLASS),
                        'A', Ingredient.of(TTItems.ALEMBIC),
                        'V', singularity("void"),
                        'L', Ingredient.of(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT),
                        'F', Ingredient.of(TTItems.TUBE_FILTER),
                        'R', Ingredient.of(TTItems.ESSENTIA_RESERVOIR),
                        'T', Ingredient.of(TTItems.TUBE_ONEWAY),
                        'B', Ingredient.of(ModBlocks.neutron),
                        'C', Ingredient.of(ATItems.CRYSTAL_MATRIX_PLATE)),
                "   NTN   ",
                " NNGFGNN ",
                "NN  A  NN",
                "NCCNGNCCN",
                "LCG V GCL",
                "NCCNGNCCN",
                "NN  R  NN",
                " NNGBGNN ",
                "   NTN   ");
    }

    private void nodesAndInfusion(RecipeOutput output) {
        infusion(ATItems.NODE_ANCHOR, TTItems.NODE_STABILIZER_ADVANCED)
                .component(singularity("brass"))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(Items.LODESTONE))
                .component(singularity("brass"))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(Items.LODESTONE))
                .component(singularity("brass"))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(Items.LODESTONE))
                .component(singularity("brass"))
                .component(Ingredient.of(ModBlocks.neutron))
                .component(Ingredient.of(Items.LODESTONE))
                .aspect(ATAspects.SPATIOTEMPUS, 4500)
                .aspect(TTAspects.VINCULUM, jars(32))
                .aspect(TTAspects.ORDO, jars(24))
                .aspect(TTAspects.AURAM, jars(24))
                .aspect(ATAspects.COSMOS, 2500)
                .aspect(TTAspects.MACHINA, jars(8))
                .aspect(TTAspects.METALLUM, jars(4))
                .aspect(ATAspects.TERMINUS, 500)
                .instability(8)
                .gate(researchStage(ATItems.NODE_ANCHOR, 2))
                .save(output);

        infusion(ATItems.INFINITY_CHARGER, TTItems.ARCANE_WORKBENCH_CHARGER)
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.infinity))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(TTItems.NODE_TRANSDUCER))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.infinity))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(TTItems.NODE_TRANSDUCER))
                .aspect(TTAspects.AURAM, jars(48))
                .aspect(TTAspects.POTENTIA, jars(48))
                .aspect(TTAspects.PRAECANTATIO, jars(24))
                .aspect(TTAspects.MOTUS, jars(24))
                .aspect(ATAspects.INFINITAS, 2000)
                .aspect(ATAspects.COSMOS, 5500)
                .aspect(ATAspects.SPATIOTEMPUS, 3500)
                .aspect(TTAspects.MACHINA, jars(8))
                .aspect(TTAspects.VINCULUM, jars(4))
                .instability(8)
                .gate(researchStage(ATItems.INFINITY_CHARGER, 1))
                .save(new LimitMatrixOutput(output));

        infusion(ATItems.LIMIT_MATRIX, TTItems.INFUSION_MATRIX)
                .component(Ingredient.of(ModBlocks.infinity))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModItems.full_matter_cluster))
                .component(singularity("thaumium"))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.infinity))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModItems.full_matter_cluster))
                .component(singularity("thaumium"))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .aspect(TTAspects.ORDO, jars(20))
                .aspect(ATAspects.SPATIOTEMPUS, 2000)
                .aspect(TTAspects.PRAECANTATIO, jars(8))
                .aspect(TTAspects.VINCULUM, jars(8))
                .aspect(TTAspects.AURAM, jars(6))
                .aspect(TTAspects.MOTUS, jars(6))
                .aspect(ATAspects.COSMOS, 2000)
                .aspect(ATAspects.INFINITAS, 500)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(10)
                .gate(researchStage(ATItems.LIMIT_MATRIX, 1))
                .save(output);

        // 创造之罐
        infusion(TTItems.JAR_CREATIVE, TTItems.JAR_VOID)
                .component(singularity("void"))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.crystal_matrix))
                .component(Ingredient.of(TTItems.ESSENTIA_RESERVOIR))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.crystal_matrix))
                .component(singularity("void"))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.crystal_matrix))
                .component(Ingredient.of(TTItems.ESSENTIA_RESERVOIR))
                .component(Ingredient.of(ATItems.INFINITUS_CRYSTAL))
                .component(Ingredient.of(ModBlocks.crystal_matrix))
                .aspect(TTAspects.VACUOS, jars(24))
                .aspect(TTAspects.PRAECANTATIO, jars(8))
                .aspect(TTAspects.ALKIMIA, jars(6))
                .aspect(TTAspects.ORDO, jars(4))
                .aspect(TTAspects.VITREUS, jars(4))
                .aspect(TTAspects.PERMUTATIO, jars(4))
                .aspect(ATAspects.SPATIOTEMPUS, 2500)
                .aspect(ATAspects.COSMOS, 2000)
                .aspect(ATAspects.INFINITAS, 1000)
                .aspect(ATAspects.TERMINUS, 500)
                .instability(8)
                .gate(researchStage(ATItems.ORIGIN_JAR, 2))
                .unlockedBy("has", has(TTItems.JAR_VOID.get()))
                .save(new LimitMatrixOutput(output));

        infusion(ATItems.ORIGIN_JAR, TTItems.JAR_CREATIVE)
                .component(Ingredient.of(TTItems.CRYSTAL_IGNIS))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(TTItems.CRYSTAL_AER))
                .component(Ingredient.of(ModItems.eternal_singularity))
                .component(Ingredient.of(TTItems.CRYSTAL_TERRA))
                .component(Ingredient.of(ATItems.EXTREMELY_PRIMORDIAL_PEARL))
                .component(Ingredient.of(TTItems.CRYSTAL_AQUA))
                .component(Ingredient.of(ATItems.PULVIS_PHILOSOPHORUM))
                .component(Ingredient.of(TTItems.CRYSTAL_ORDO))
                .component(Ingredient.of(ModItems.eternal_singularity))
                .component(Ingredient.of(TTItems.CRYSTAL_PERDITIO))
                .component(Ingredient.of(ModBlocks.infinity))
                .aspect(ATAspects.INFINITAS, 12000)
                .aspect(TTAspects.VACUOS, jars(48))
                .aspect(ATAspects.SPATIOTEMPUS, 8000)
                .aspect(ATAspects.COSMOS, 10000)
                .aspect(TTAspects.PRAECANTATIO, jars(32))
                .aspect(TTAspects.AURAM, jars(32))
                .aspect(TTAspects.ALKIMIA, jars(32))
                .aspect(TTAspects.PERMUTATIO, jars(32))
                .aspect(TTAspects.VINCULUM, jars(32))
                .aspect(ATAspects.TERMINUS, 12000)
                .instability(12)
                .gate(researchStage(ATItems.ORIGIN_JAR, 2))
                .save(new LimitMatrixOutput(output));
    }

    private record LimitMatrixOutput(RecipeOutput output) implements RecipeOutput {
        @Override
        public Advancement.Builder advancement() {
            return output.advancement();
        }

        @Override
        public void accept(ResourceLocation id, Recipe<?> recipe, AdvancementHolder advancement, ICondition... conditions) {
            output.accept(id, new LimitMatrixInfusionRecipe((InfusionRecipe) recipe), advancement, conditions);
        }
    }

    private static ResearchGate researchStage(DeferredItem<?> item, int stage) {
        return new ResearchGate(item.getId(), Optional.of(stage), false);
    }

    private static Ingredient singularity(String metal) {
        return DataComponentIngredient.of(false, ModDataComponents.SINGULARITY_ID.get(), ArcaneTerminus.identifier(metal), ModItems.singularity.get());
    }

    private void jarRecipe(RecipeOutput output, DeferredItem<?> result, ItemLike jar, ItemLike plate,
                           ItemLike lining, ItemLike fitting, int cost) {
        infusionWithEmptyContainer(result, jar)
                .gate(researchStage(result, 1))
                .component(Ingredient.of(fitting)).component(Ingredient.of(plate)).component(Ingredient.of(lining))
                .component(Ingredient.of(fitting)).component(Ingredient.of(plate)).component(Ingredient.of(lining))
                .aspect(TTAspects.VACUOS, cost * 2).aspect(TTAspects.VINCULUM, cost)
                .aspect(TTAspects.PRAECANTATIO, cost).instability(cost == 250 ? 3 : cost == 1000 ? 6 : 10)
                .save(output);
    }

    private void plate(RecipeOutput output, ItemLike ingot, DeferredItem<?> plate) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, plate.get(), 3)
                .pattern("III")
                .define('I', ingot)
                .unlockedBy("has_ingot", has(ingot))
                .save(output);
    }

    private static void table(RecipeOutput output, ResourceLocation id, ItemStack result,
                              Map<Character, Ingredient> key, String... rows) {
        var pattern = ShapedRecipePattern.of(key, rows);
        output.accept(id, new ShapedTableCraftingRecipe(pattern, result, 4, false), null);
    }

    private static int jars(int count) {
        return count * IEssentiaJar.DEFAULT_CAPACITY;
    }

    private InfusionRecipeBuilder infusion(ItemLike result, ItemLike catalyst) {
        return infusion(result, catalyst, Ingredient.of(catalyst));
    }

    private InfusionRecipeBuilder infusionWithEmptyContainer(ItemLike result, ItemLike container) {
        return infusion(result, container, DataComponentIngredient.of(true, new ItemStack(container)));
    }

    private InfusionRecipeBuilder infusion(ItemLike result, ItemLike catalyst, Ingredient ingredient) {
        return (InfusionRecipeBuilder) new InfusionRecipeBuilder(
                aspects, RecipeCategory.MISC, new ItemStack(result), ingredient)
                .unlockedBy("has", this.has(catalyst));
    }
}
