package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.beiwu.arcaneterminus.item.InfinityWands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ATCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS;
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARCANE_TERMINUS;

    public static void addGauntlets(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(GauntletTier.TAB)) {
            GauntletTier.addToTab(event);
        }
    }

    static {
        CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcaneTerminus.MODID);
        ARCANE_TERMINUS = CREATIVE_MODE_TABS.register(ArcaneTerminus.MODID,
                () -> CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.arcane_terminus"))
                        .icon(() -> ATItems.AKASHIC_RECORDS.get().getDefaultInstance())
                          .displayItems((ignored, output) -> {
                              // 法杖，部件到成品
                              output.accept(ATItems.NEUTRONIUM_WAND_ROD.get());
                              output.accept(ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP.get());
                              output.accept(ATItems.CRYSTAL_MATRIX_WAND_CAP.get());
                              output.accept(InfinityWands.createCrystalMatrix());
                              output.accept(ATItems.INFINITY_WAND_CAP.get());
                              output.accept(InfinityWands.create());
                              // 材料，暗到亮
                              output.accept(ATItems.NEUTRON_PLATE.get());
                              output.accept(ATItems.CRYSTAL_MATRIX_PLATE.get());
                              output.accept(ATItems.INFINITY_PLATE.get());
                              // 研究物，按色系
                              output.accept(ATItems.CAUSALITY_COLLAPSER_PEARL.get());
                              output.accept(ATItems.AKASHIC_RECORDS.get());
                              output.accept(ATItems.LETHE_WATER.get());
                              output.accept(ATItems.SIBYL_LEAF.get());
                              output.accept(ATItems.PULVIS_PHILOSOPHORUM.get());
                              output.accept(ATItems.AEGIS_GIRDLE.get());
                              output.accept(ATItems.EXTREMELY_PRIMORDIAL_PEARL.get());
                              output.accept(ATItems.HALAHALA_URN.get());
                              output.accept(ATItems.INFINITUS_CRYSTAL.get());
                              output.accept(ATItems.INFINITY_SCRIBING_TOOLS.get());
                              output.accept(ATItems.ARCANE_SINGULARITY_FOCUS.get());
                              // 方块，从小到大
                              output.accept(ATItems.NODE_ANCHOR.get());
                              output.accept(ATItems.NEUTRONIUM_CRUCIBLE.get());
                              output.accept(ATItems.NEUTRONIUM_ALEMBIC.get());
                              output.accept(ATItems.LIMIT_MATRIX.get());
                              output.accept(ATItems.PRIMORDIAL_STONE.get());
                                output.accept(ATItems.PRIMORDIAL_INFUSION_PILLAR.get());
                              output.accept(ATItems.INFINITY_CHARGER.get());
                              output.accept(ATItems.CRYSTAL_MATRIX_JAR.get());
                              output.accept(ATItems.NEUTRONIUM_JAR.get());
                              output.accept(ATItems.INFINITY_JAR.get());
                              output.accept(ATItems.ORIGIN_JAR.get());
                              output.accept(ATItems.IRIDESCENT_WHITE_HOLE.get());
                              output.accept(ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get());
                              ATGolems.MATERIALS.getEntries().forEach(entry -> output.accept(ATGolems.basicGolem(entry.getId())));
                              output.accept(ATItems.OMNISEAL.get());
                              output.accept(ATItems.DEVOURER_CHEST.get());
                              output.accept(ATItems.ERUDITE_MATRIX.get());
                              output.accept(ATItems.MYRIAD_THAUMATORIUM.get());
                              output.accept(ATItems.NINE_REALMS_FURNACE.get());
                              output.accept(ATItems.LIMIT_FRAME.get());
                              output.accept(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT.get());
                              output.accept(ATItems.INFINITUS_COLLECTOR.get());
                              output.accept(ATItems.INFINITUS_COLLECTOR_COMPACT.get());
                              output.accept(ATItems.INFINITUS_COLLECTOR_DENSE.get());
                              output.accept(ATItems.INFINITUS_COLLECTOR_ENDLESS.get());
                          }).build());
    }
}
