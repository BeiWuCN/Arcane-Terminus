package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.golems.parts.GolemMaterial;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealType;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealPlacements;
import com.leclowndu93150.thaumaturge.content.golem.seals.behavior.*;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

import static com.leclowndu93150.thaumaturge.api.golems.seals.SealFilterMode.*;
import static com.leclowndu93150.thaumaturge.registry.TTGolemTraits.*;

public final class ATGolems {
    public static final int SEAL_SPAN = 5 * 16;

    public static boolean isOmniseal(ISealEntity seal) {
        return seal != null && seal.type().placer() == ATItems.OMNISEAL.get();
    }

    public static final DeferredRegister<GolemMaterial> MATERIALS =
            DeferredRegister.create(GolemMaterial.REGISTRY_KEY, ArcaneTerminus.MODID);
    public static final DeferredRegister<SealType> SEALS =
            DeferredRegister.create(SealType.REGISTRY_KEY, ArcaneTerminus.MODID);
    public static final DeferredHolder<GolemMaterial, GolemMaterial> BLAZE_CUBE;
    public static final DeferredHolder<GolemMaterial, GolemMaterial> CRYSTAL_MATRIX;
    public static final DeferredHolder<GolemMaterial, GolemMaterial> NEUTRON;
    public static final DeferredHolder<GolemMaterial, GolemMaterial> INFINITY;

    static {
        BLAZE_CUBE = MATERIALS.register("blaze_cube", () -> new GolemMaterial(
                List.of(ArcaneTerminus.identifier("blaze_cube_golem")), ArcaneTerminus.identifier("textures/entity/golem/blaze_cube.png"),
                0xFF872B, 32, 12, 6, () -> ModItems.blaze_cube.toStack(2), TTItems.MECHANISM_COMPLEX::toStack,
                List.of(FIREPROOF, BLASTPROOF, LIGHT, HAULER)));
        CRYSTAL_MATRIX = MATERIALS.register("crystal_matrix", () -> new GolemMaterial(
                List.of(ArcaneTerminus.identifier("crystal_matrix_golem")), ArcaneTerminus.identifier("textures/entity/golem/crystal_matrix.png"),
                0x71F7EE, 40, 16, 7, () -> ATItems.CRYSTAL_MATRIX_PLATE.toStack(3), TTItems.MECHANISM_COMPLEX::toStack,
                List.of(SMART, DEFT, SCOUT, LIGHT)));
        NEUTRON = MATERIALS.register("neutron", () -> new GolemMaterial(
                List.of(ArcaneTerminus.identifier("neutron_golem")), ArcaneTerminus.identifier("textures/entity/golem/neutron.png"),
                0x585262, 72, 24, 12, () -> ATItems.NEUTRON_PLATE.toStack(4), TTItems.MECHANISM_COMPLEX::toStack,
                List.of(HAULER, HEAVY, ARMORED, BREAKER, FIREPROOF, BLASTPROOF)));
        INFINITY = MATERIALS.register("infinity", () -> new GolemMaterial(
                List.of(ArcaneTerminus.identifier("infinity_golem")), ArcaneTerminus.identifier("textures/entity/golem/infinity.png"),
                0xD0BCFF, 150, 40, 24, () -> ATItems.INFINITY_PLATE.toStack(5), TTItems.MECHANISM_COMPLEX::toStack,
                List.of(SMART, DEFT, FIGHTER, BREAKER, HAULER, REPAIR, ARMORED, FIREPROOF, BLASTPROOF, SCOUT, FLYER)));
        for (Work work : Work.values()) SEALS.register(work.id(), () -> work.build());
    }

    public enum Work {
        PICKUP("pickup_advanced"), FILL("fill_advanced"), EMPTY("empty_advanced"), PROVIDER("provider"),
        STOCK("stock"), HARVEST("harvest"), LUMBER("lumber"), MINE("breaker_advanced"), USE("use"),
        GUARD("guard_advanced"), BUTCHER("butcher");

        private final String job;

        Work(String job) {
            this.job = job;
        }

        public String id() { return "omniseal_" + job; }
        public String label() { return "item.thaumaturge.seal_" + job; }

        private SealType build() {
            SealType.Builder builder = switch (this) {
                case PICKUP -> SealType.builder(CollectBehavior::new).area().filter(9, PLAIN)
                        .settings(ItemMatchSettings.ALL).forbids(CLUMSY);
                case FILL -> SealType.builder(StoreBehavior::new).filter(9, LIMITS_WHEN_WHITELIST)
                        .settings(ItemMatchSettings.ALL).settings(StoreBehavior.ONLY_EXISTING).forbids(CLUMSY);
                case EMPTY -> SealType.builder(EmptyBehavior::new).filter(9, PLAIN).placement(SealPlacements.CONTAINER)
                        .settings(ItemMatchSettings.ALL).settings(EmptyBehavior.CYCLE, EmptyBehavior.LEAVE_ONE).forbids(CLUMSY);
                case PROVIDER -> SealType.builder(ProvideBehavior::new).filter(9, PLAIN).placement(SealPlacements.CONTAINER)
                        .settings(ItemMatchSettings.ALL).settings(ProvideBehavior.SINGLE_ITEM, ProvideBehavior.LEAVE_ONE).forbids(CLUMSY);
                case STOCK -> SealType.builder(StockBehavior::new).filter(9, WHITELIST_WITH_LIMITS)
                        .settings(ItemMatchSettings.ALL).placement(SealPlacements.CONTAINER).forbids(CLUMSY);
                case HARVEST -> SealType.builder(HarvestBehavior::new).persistent(HarvestBehavior.CODEC, HarvestBehavior.class)
                        .area().settings(HarvestBehavior.REPLANT, HarvestBehavior.REQUEST_SEEDS).requires(DEFT, SMART);
                case LUMBER -> SealType.builder(FellBehavior::new).area().requires(BREAKER, SMART);
                case MINE -> SealType.builder(BreakBehavior::new).filter(9, PLAIN).area()
                        .settings(ItemMatchSettings.MATCH_DAMAGE, BreakBehavior.SILK_TOUCH).requires(BREAKER);
                case USE -> SealType.builder(UseBehavior::new).filter(1, PLAIN).settings(ItemMatchSettings.ALL)
                        .settings(UseBehavior.LEFT_CLICK, UseBehavior.INTO_AIR, UseBehavior.BARE_HANDED,
                                UseBehavior.SNEAKING, UseBehavior.REQUEST_ITEMS).placement(SealPlacements.ANYWHERE).requires(DEFT, SMART);
                case GUARD -> SealType.builder(GuardBehavior::new).area()
                        .settings(GuardBehavior.MONSTERS, GuardBehavior.ANIMALS, GuardBehavior.PLAYERS).requires(FIGHTER);
                case BUTCHER -> SealType.builder(ButcherBehavior::new).area().requires(FIGHTER, SMART);
            };
            if (this != LUMBER && this != BUTCHER) builder.showSettings();
            return builder.placer(ATItems.OMNISEAL)
                    .icon(com.leclowndu93150.thaumaturge.TTIds.rl("textures/item/seal_" + job + ".png")).build();
        }
    }

    public static ItemStack basicGolem(ResourceLocation material) {
        var stack = TTItems.GOLEM_PLACER.toStack();
        var parts = GolemProperties.createDefault().withMaterial(TTGolemParts.materials().get(material));
        stack.set(TTDataComponents.GOLEM_PROPERTIES.get(), parts);
        return stack;
    }

    private ATGolems() {}
}
