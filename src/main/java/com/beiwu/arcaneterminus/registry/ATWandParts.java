package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.item.InfinityWands;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.wands.IWandVisStorage;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.wands.WandVis;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class ATWandParts {
    public static final int INFINITY_CAPACITY_VIS = 9_999_999;

    public static final DeferredRegister<WandCap> CAPS = DeferredRegister.create(WandCap.REGISTRY_KEY, ArcaneTerminus.MODID);
    public static final DeferredRegister<WandRod> RODS = DeferredRegister.create(WandRod.REGISTRY_KEY, ArcaneTerminus.MODID);

    public static final DeferredHolder<WandCap, WandCap> CRYSTAL_MATRIX = CAPS.register(
            "crystal_matrix",
            () -> new WandCap(0.2F, List.of(), 0.0F, 9,
                    ArcaneTerminus.identifier("textures/models/crystal_matrix_wand_cap.png")));

    public static final DeferredHolder<WandCap, WandCap> INFINITY = CAPS.register(
            "infinity",
            () -> new WandCap(0.01F, List.of(), 0.0F, 9,
                    ArcaneTerminus.identifier("textures/models/infinity_wand_cap.png")));

    public static final DeferredHolder<WandRod, WandRod> NEUTRONIUM = RODS.register(
            "neutronium",
            () -> new WandRod(
                    INFINITY_CAPACITY_VIS,
                    9,
                    ArcaneTerminus.identifier("textures/models/neutronium_wand_rod.png"),
                    null,
                    true,
                    false,
                    false,
                    null,
                    new NeutroniumVisStorage()));

    private ATWandParts() {
    }

    public static WandVis fullVis() {
        return NeutroniumVisStorage.FULL_VIS;
    }

    private static final class NeutroniumVisStorage implements IWandVisStorage {
        private static final WandVis FULL_VIS = createFullVis();

        private static WandVis createFullVis() {
            WandVis vis = WandVis.EMPTY;
            for (var primal : TTAspects.PRIMALS) vis = vis.with(primal, INFINITY_CAPACITY_VIS * 100);
            return vis;
        }

        @Override
        public WandVis getVis(ItemStack wand) {
            if (InfinityWands.hasInfinityCap(wand)) return FULL_VIS;
            return wand.getOrDefault(TTDataComponents.WAND_VIS.get(), WandVis.EMPTY);
        }

        @Override
        public void setVis(ItemStack wand, WandVis vis) {
            if (!InfinityWands.hasInfinityCap(wand)) wand.set(TTDataComponents.WAND_VIS.get(), vis);
        }
    }
}
