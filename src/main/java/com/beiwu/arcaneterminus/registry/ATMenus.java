package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.menu.CosmicNeutroniumEssentiaSmelteryMenu;
import com.beiwu.arcaneterminus.menu.InfinitusCollectorMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATMenus {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ArcaneTerminus.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<CosmicNeutroniumEssentiaSmelteryMenu>>
            COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY =
            MENUS.register(
                    "cosmic_neutronium_essentia_smeltery",
                    () -> IMenuTypeExtension.create(CosmicNeutroniumEssentiaSmelteryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<InfinitusCollectorMenu>>
            INFINITUS_COLLECTOR =
            MENUS.register(
                    "infinitus_collector",
                    () -> IMenuTypeExtension.create(InfinitusCollectorMenu::new));

    private ATMenus() {
    }
}
