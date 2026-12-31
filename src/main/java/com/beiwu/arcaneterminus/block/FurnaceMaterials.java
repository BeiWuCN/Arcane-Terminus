package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import committee.nova.mods.avaritia.core.singularity.Singularity;
import committee.nova.mods.avaritia.core.singularity.SingularityEvent;
import committee.nova.mods.avaritia.core.singularity.SingularityReloadListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class FurnaceMaterials {
    private static final String STORAGE = "storage_blocks/";
    private static final Material NONE = new Material(ItemStack.EMPTY, null);
    private static volatile Index index = new Index();

    private FurnaceMaterials() {}

    @SubscribeEvent
    public static void changed(SingularityEvent event) {
        index = new Index();
    }

    @SubscribeEvent
    public static void tagsChanged(TagsUpdatedEvent event) {
        index = new Index();
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        index = new Index();
    }

    static Material lookup(Level level, ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem)) return NONE;
        Index current = index;
        return current.blocks.computeIfAbsent(stack.getItem(), item -> current.resolve(level, item));
    }

    public record BlockExample(Item block, ResourceLocation singularity) {}

    public static List<BlockExample> blockExamples(Level level) {
        Index current = index;
        if (current.examples != null) return current.examples;
        var preview = new Index();
        var candidates = new LinkedHashSet<Item>();
        candidates.add(Items.DIAMOND_BLOCK);
        for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(Tags.Items.STORAGE_BLOCKS)) candidates.add(item.value());
        for (var type : preview.singularities()) {
            for (var stack : type.getIngredient().getItems()) {
                if (stack.getItem() instanceof BlockItem block && block.getBlock().defaultBlockState()
                        .isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) candidates.add(block);
            }
        }
        preview.packed = preview.packingRecipes(level);
        candidates.addAll(preview.packed.keySet());
        current.examples = candidates.stream().filter(BlockItem.class::isInstance)
                .map(item -> new BlockExample(item, preview.resolve(level, item).singularity()))
                .filter(pair -> pair.singularity() != null).toList();
        return current.examples;
    }

    static Smelt smelting(Level level, ItemStack stack) {
        var raw = lookup(level, stack).raw();
        if (!raw.isEmpty()) {
            var recipe = recipe(level, raw);
            if (recipe != null) return recipe;
        }
        return recipe(level, stack.copyWithCount(1));
    }

    private static Smelt recipe(Level level, ItemStack stack) {
        var input = new SingleRecipeInput(stack.copyWithCount(1));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
        return recipe.isEmpty() ? null : new Smelt(input, recipe.get().value(), stack.getCount());
    }

    record Smelt(SingleRecipeInput input, SmeltingRecipe recipe, int units) {}
    record Material(ItemStack raw, ResourceLocation singularity) {}

    private static final class Index {
        final Map<Item, Material> blocks = new HashMap<>();
        List<Singularity> singularities;
        Map<Item, ResourceLocation> packed;
        List<BlockExample> examples;

        List<Singularity> singularities() {
            if (singularities == null) {
                singularities = SingularityReloadListener.INSTANCE.getAllSingularities().values().stream()
                        .filter(s -> s.isEnabled() && s.isRecipeEnabled())
                        .sorted(Comparator.comparing(Singularity::getRegistryName)).toList();
            }
            return singularities;
        }

        Material resolve(Level level, Item item) {
            var singularities = singularities();
            var block = item.getDefaultInstance();
            var input = CraftingInput.of(1, 1, List.of(block));
            var parts = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                    .filter(r -> !r.value().isSpecial() && r.value().getRemainingItems(input).get(0).isEmpty())
                    .map(r -> r.value().assemble(input, level.registryAccess()))
                    .filter(result -> result.getCount() > 1).orElse(ItemStack.EMPTY);
            if (isRaw(parts)) return new Material(parts, null);

            var materials = block.getTags().map(tag -> tag.location())
                    .filter(id -> id.getNamespace().equals("c") && id.getPath().startsWith(STORAGE))
                    .map(id -> id.getPath().substring(STORAGE.length())).sorted().toList();
            for (String material : materials) {
                if (material.startsWith("raw_") && parts.isEmpty()) {
                    var tag = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "raw_materials/" + material.substring(4)));
                    for (var unit : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                        var raw = new ItemStack(unit, 9);
                        if (recipe(level, raw) != null) return new Material(raw, null);
                    }
                }
            }
            for (var singularity : singularities) {
                if (singularity.getIngredient().test(block)) return new Material(ItemStack.EMPTY, singularity.getRegistryName());
            }
            if (!parts.isEmpty()) {
                for (var singularity : singularities) {
                    if (singularity.getIngredient().test(parts)) return new Material(ItemStack.EMPTY, singularity.getRegistryName());
                }
            }
            if (packed == null) packed = packingRecipes(level);
            if (packed.containsKey(item)) return new Material(ItemStack.EMPTY, packed.get(item));
            if (materials.isEmpty()) return NONE;
            for (var singularity : singularities) {
                for (var unit : singularity.getIngredient().getItems()) {
                    if (unit.getTags().anyMatch(tag -> {
                        var id = tag.location();
                        var path = id.getPath();
                        return id.getNamespace().equals("c") && (path.startsWith("ingots/") || path.startsWith("gems/")
                                || path.startsWith("dusts/")) && materials.contains(path.substring(path.indexOf('/') + 1));
                    })) return new Material(ItemStack.EMPTY, singularity.getRegistryName());
                }
            }
            return NONE;
        }

        // Amethyst and glowstone blocks have a packing recipe but no unpacking recipe.
        private Map<Item, ResourceLocation> packingRecipes(Level level) {
            var outputs = new HashMap<Item, ResourceLocation>();
            for (var singularity : singularities) {
                for (var unit : singularity.getIngredient().getItems()) {
                    if (unit.isEmpty() || unit.getItem() instanceof BlockItem) continue;
                    for (int size = 2; size <= 3; size++) {
                        var grid = CraftingInput.of(size, size, Collections.nCopies(size * size, unit.copyWithCount(1)));
                        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
                        if (recipe.isEmpty() || recipe.get().value().isSpecial()) continue;
                        var result = recipe.get().value().assemble(grid, level.registryAccess());
                        if (result.getCount() == 1 && result.getItem() instanceof BlockItem) {
                            outputs.putIfAbsent(result.getItem(), singularity.getRegistryName());
                        }
                    }
                }
            }
            return outputs;
        }

        private static boolean isRaw(ItemStack stack) {
            return !stack.isEmpty() && (stack.is(Tags.Items.RAW_MATERIALS) || stack.getTags().anyMatch(tag ->
                    tag.location().getNamespace().equals("c") && tag.location().getPath().startsWith("raw_materials/")));
        }
    }
}
