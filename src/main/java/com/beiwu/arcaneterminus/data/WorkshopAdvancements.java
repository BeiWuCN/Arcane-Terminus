package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.advancement.GolemMaterialPredicate;
import com.beiwu.arcaneterminus.advancement.InfinityGolemPredicate;
import com.beiwu.arcaneterminus.item.InfinityWands;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.PlayerPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.RecipeCraftedTrigger;
import net.minecraft.advancements.critereon.UsingItemTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Optional;
import java.util.function.Consumer;

import static net.minecraft.advancements.AdvancementType.*;

public final class WorkshopAdvancements implements AdvancementProvider.AdvancementGenerator {
    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper files) {
        var tree = new Tree(saver, files);
        var root = tree.obtain(null, ATItems.AKASHIC_RECORDS, TASK);
        var leaf = tree.obtain(root, ATItems.SIBYL_LEAF, TASK);
        var writing = tree.add(leaf, "writing", ATItems.INFINITY_SCRIBING_TOOLS.toStack(), GOAL,
                "supplies", InventoryChangeTrigger.TriggerInstance.hasItems(ATItems.SIBYL_LEAF, ATItems.INFINITY_SCRIBING_TOOLS));
        tree.add(writing, "lethe_water", ATItems.LETHE_WATER.toStack(), TASK, "drink",
                ConsumeItemTrigger.TriggerInstance.usedItem(ATItems.LETHE_WATER));
        var pearl = tree.obtain(root, ATItems.EXTREMELY_PRIMORDIAL_PEARL, GOAL);
        var stone = tree.obtain(pearl, ATItems.PRIMORDIAL_STONE, TASK);
        var dust = tree.obtain(root, ATItems.PULVIS_PHILOSOPHORUM, TASK);
        tree.obtain(pearl, ATItems.AEGIS_GIRDLE, GOAL);
        var plate = tree.obtain(root, ATItems.CRYSTAL_MATRIX_PLATE, TASK);
        var neutronPlate = tree.obtain(plate, ATItems.NEUTRON_PLATE, TASK);
        tree.obtain(neutronPlate, ATItems.INFINITY_PLATE, GOAL);
        tree.construction(plate);
        tree.infusion(stone);
        tree.alchemy(dust);
        tree.stars(dust);
        tree.collectors(stone);
        tree.wands(pearl);
        tree.golems(root);
    }

    private record Tree(Consumer<AdvancementHolder> saver, ExistingFileHelper files) {
        void construction(AdvancementHolder plate) {
            entry(plate, "construction", ATItems.LIMIT_FRAME.toStack(), TASK)
                    .addCriterion("frame", InventoryChangeTrigger.TriggerInstance.hasItems(ATItems.LIMIT_FRAME))
                    .addCriterion("construct", InventoryChangeTrigger.TriggerInstance.hasItems(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT))
                    .save(saver, ArcaneTerminus.identifier("terminus/construction"), files);
        }

        void infusion(AdvancementHolder stone) {
            var matrix = obtain(stone, ATItems.LIMIT_MATRIX, TASK);
            var altar = form(matrix, "limit_infusion_altar", ATItems.LIMIT_MATRIX, GOAL);
            var jar = obtain(altar, ATItems.ORIGIN_JAR, GOAL);
            var release = action(jar, "release", ATItems.IRIDESCENT_WHITE_HOLE.toStack(), ATCriteria.RELEASE.get(), CHALLENGE);
            action(release, "spyglass_white_hole", Items.SPYGLASS.getDefaultInstance(), ATCriteria.SPYGLASS_WHITE_HOLE.get(), GOAL);
            var urn = place(altar, ATItems.HALAHALA_URN, TASK);
            action(urn, "restore_aura", ATItems.PULVIS_PHILOSOPHORUM.toStack(), ATCriteria.RESTORE_AURA.get(), GOAL);
        }

        void alchemy(AdvancementHolder dust) {
            var crucible = place(dust, ATItems.NEUTRONIUM_CRUCIBLE, TASK);
            var tower = form(crucible, "myriad_thaumatorium", ATItems.MYRIAD_THAUMATORIUM, GOAL);
            place(tower, ATItems.ERUDITE_MATRIX, TASK);
            var jar = place(dust, ATItems.CRYSTAL_MATRIX_JAR, TASK);
            var neutron = place(jar, ATItems.NEUTRONIUM_JAR, TASK);
            place(neutron, ATItems.INFINITY_JAR, GOAL);
            var smeltery = place(dust, ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, TASK);
            place(smeltery, ATItems.NEUTRONIUM_ALEMBIC, GOAL);
        }

        void stars(AdvancementHolder dust) {
            var furnace = form(dust, "nine_realms_furnace", ATItems.NINE_REALMS_FURNACE, GOAL);
            var pearl = obtain(furnace, ATItems.CAUSALITY_COLLAPSER_PEARL, TASK);
            action(pearl, "rift_impact", ATItems.CAUSALITY_COLLAPSER_PEARL.toStack(), ATCriteria.RIFT_IMPACT.get(), GOAL);
            action(pearl, "rebound", ATItems.IRIDESCENT_WHITE_HOLE.toStack(), ATCriteria.REBOUND.get(), GOAL);
            action(pearl, "collapse", ATItems.CAUSALITY_COLLAPSER_PEARL.toStack(), ATCriteria.COLLAPSE.get(), CHALLENGE);
            observe(pearl, "spyglass_black_hole", EntityPredicate.Builder.entity().of(ATEntities.PARADOX_BLACK_HOLE.get()));
        }

        void collectors(AdvancementHolder stone) {
            var collector = place(stone, ATItems.INFINITUS_COLLECTOR, TASK);
            var crystal = obtain(collector, ATItems.INFINITUS_CRYSTAL, GOAL);
            var compact = place(crystal, ATItems.INFINITUS_COLLECTOR_COMPACT, TASK);
            var dense = place(compact, ATItems.INFINITUS_COLLECTOR_DENSE, TASK);
            place(dense, ATItems.INFINITUS_COLLECTOR_ENDLESS, CHALLENGE);
            var anchor = place(crystal, ATItems.NODE_ANCHOR, TASK);
            place(anchor, ATItems.INFINITY_CHARGER, GOAL);
        }

        void wands(AdvancementHolder pearl) {
            var cap = obtain(pearl, ATItems.CRYSTAL_MATRIX_WAND_CAP, TASK);
            var rod = obtain(cap, ATItems.NEUTRONIUM_WAND_ROD, TASK);
            wand(rod, "crystal_matrix_neutronium_wand", InfinityWands.createCrystalMatrix(), GOAL);
            var infinity = obtain(rod, ATItems.INFINITY_WAND_CAP, GOAL);
            wand(infinity, "infinity_neutronium_wand", InfinityWands.create(), CHALLENGE);
            obtain(rod, ATItems.ARCANE_SINGULARITY_FOCUS, GOAL);
        }

        private void wand(AdvancementHolder parent, String path, ItemStack wand, AdvancementType type) {
            var parts = TTDataComponents.WAND_PARTS.get();
            var predicate = ItemPredicate.Builder.item().of(TTItems.WAND)
                    .hasComponents(DataComponentPredicate.builder().expect(parts, wand.get(parts)).build()).build();
            add(parent, path, wand, type, "assemble", InventoryChangeTrigger.TriggerInstance.hasItems(predicate));
        }

        void golems(AdvancementHolder root) {
            var seal = obtain(root, ATItems.OMNISEAL, TASK);
            var blaze = golem(seal, "blaze_cube", TASK);
            var crystal = golem(blaze, "crystal_matrix", TASK);
            var neutron = golem(crystal, "neutron", TASK);
            var infinity = golem(neutron, "infinity", CHALLENGE);
            observe(infinity, "spyglass_infinity_golem", EntityPredicate.Builder.entity().subPredicate(InfinityGolemPredicate.INSTANCE));
            place(seal, ATItems.DEVOURER_CHEST, GOAL);
        }

        private AdvancementHolder golem(AdvancementHolder parent, String material, AdvancementType type) {
            var id = ArcaneTerminus.identifier(material);
            var predicate = ItemPredicate.Builder.item().of(TTItems.GOLEM_PLACER)
                    .withSubPredicate(GolemMaterialPredicate.TYPE.get(), new GolemMaterialPredicate(id)).build();
            return add(parent, material + "_golem", ATGolems.basicGolem(id), type,
                    "obtain", InventoryChangeTrigger.TriggerInstance.hasItems(predicate));
        }

        private void observe(AdvancementHolder parent, String path, EntityPredicate.Builder target) {
            var player = EntityPredicate.Builder.entity().subPredicate(PlayerPredicate.Builder.player().setLookingAt(target).build());
            add(parent, path, Items.SPYGLASS.getDefaultInstance(), GOAL, "observe",
                    UsingItemTrigger.TriggerInstance.lookingAt(player, ItemPredicate.Builder.item().of(Items.SPYGLASS)));
        }

        private AdvancementHolder action(AdvancementHolder parent, String path, ItemStack icon, PlayerTrigger trigger, AdvancementType type) {
            return add(parent, path, icon, type, path, trigger.createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())));
        }

        private AdvancementHolder form(AdvancementHolder parent, String path, DeferredItem<?> item, AdvancementType type) {
            return add(parent, path, item.toStack(), type, "form",
                    RecipeCraftedTrigger.TriggerInstance.craftedItem(ArcaneTerminus.identifier("dust_trigger/" + path)));
        }

        private AdvancementHolder place(AdvancementHolder parent, DeferredItem<? extends BlockItem> item, AdvancementType type) {
            // Keep the original criterion key so existing worlds retain their progress.
            return add(parent, item.getId().getPath(), item.toStack(), type, "obtain",
                    ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(item.get().getBlock()));
        }

        private AdvancementHolder obtain(AdvancementHolder parent, DeferredItem<?> item, AdvancementType type) {
            return add(parent, item.getId().getPath(), item.toStack(), type, "obtain",
                    InventoryChangeTrigger.TriggerInstance.hasItems(item));
        }

        private AdvancementHolder add(AdvancementHolder parent, String path, ItemStack icon, AdvancementType type,
                                      String criterion, Criterion<?> trigger) {
            return entry(parent, path, icon, type).addCriterion(criterion, trigger)
                    .save(saver, ArcaneTerminus.identifier("terminus/" + path), files);
        }

        private Advancement.Builder entry(AdvancementHolder parent, String path, ItemStack icon, AdvancementType type) {
            String key = "advancement.arcane_terminus." + path;
            var builder = Advancement.Builder.advancement().display(icon, Component.translatable(key),
                    Component.translatable(key + ".desc"),
                    parent == null ? ArcaneTerminus.identifier("textures/block/neutron.png") : null,
                    type, parent != null, type == CHALLENGE, false);
            if (parent != null) builder.parent(parent);
            return builder;
        }
    }
}
