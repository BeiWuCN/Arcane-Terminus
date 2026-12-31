package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.research.ResearchIcon;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class WandResearchIcon {
    private WandResearchIcon() {
    }

    public static ItemStack resolve(IResearchEntry entry, List<ResearchIcon> icons) {
        if (icons.size() != 1 || !entry.category().is(ArcaneTerminus.identifier("arcane_terminus"))) return ItemStack.EMPTY;
        var icon = icons.getFirst().id();
        if (icon.equals(TTItems.GOLEM_PLACER.getId())) {
            return switch (entry.nameKey()) {
                case "research.arcane_terminus.blaze_cube_golem.title" -> ATGolems.basicGolem(ATGolems.BLAZE_CUBE.getId());
                case "research.arcane_terminus.crystal_matrix_golem.title" -> ATGolems.basicGolem(ATGolems.CRYSTAL_MATRIX.getId());
                case "research.arcane_terminus.neutron_golem.title" -> ATGolems.basicGolem(ATGolems.NEUTRON.getId());
                case "research.arcane_terminus.infinity_golem.title" -> ATGolems.basicGolem(ATGolems.INFINITY.getId());
                default -> ItemStack.EMPTY;
            };
        }
        if (!icon.equals(TTItems.WAND.getId())) return ItemStack.EMPTY;

        var level = Minecraft.getInstance().level;
        if (level == null || entry.stages().isEmpty()) return ItemStack.EMPTY;
        var recipes = entry.stages().getLast().recipes();
        if (recipes.isEmpty()) return ItemStack.EMPTY;
        var recipe = level.getRecipeManager().byKey(recipes.getFirst()).orElse(null);
        if (recipe == null) return ItemStack.EMPTY;
        var result = recipe.value().getResultItem(level.registryAccess());
        return result.is(TTItems.WAND.get()) ? result.copy() : ItemStack.EMPTY;
    }
}
