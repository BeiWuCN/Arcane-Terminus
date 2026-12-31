package com.beiwu.arcaneterminus.compat.jei;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.CollectorPage;
import com.beiwu.arcaneterminus.client.CollapsePage;
import com.beiwu.arcaneterminus.recipe.LimitMatrixInfusionRecipe;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import com.leclowndu93150.thaumaturge.compat.jei.category.InfusionCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.MultiblockCategory;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

@JeiPlugin
public final class CollectorJeiPlugin implements IModPlugin {
    private static final RecipeType<RecipeHolder<LimitMatrixInfusionRecipe>> LIMIT_INFUSION =
            RecipeType.createRecipeHolderType(ATRecipeSerializers.LIMIT_INFUSION.getId());
    private static final RecipeType<CollapsePage> COLLAPSE =
            RecipeType.create(ArcaneTerminus.MODID, "collapse", CollapsePage.class);
    private static final RecipeType<CollectorPage> TYPE =
            RecipeType.create(ArcaneTerminus.MODID, "collection", CollectorPage.class);

    @Override
    public ResourceLocation getPluginUid() {
        return ArcaneTerminus.identifier("collector_jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui), new CollapseCategory(gui), new LimitInfusionCategory(gui));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(COLLAPSE, ATItems.NINE_REALMS_FURNACE.get(), ATItems.CAUSALITY_COLLAPSER_PEARL.get());
        registration.addRecipeCatalysts(LIMIT_INFUSION, ATItems.LIMIT_MATRIX.get());
        registration.addRecipeCatalysts(InfusionCategory.RECIPE_TYPE, ATItems.LIMIT_MATRIX.get());
        registration.addRecipeCatalysts(InfusionCategory.ENCHANTMENT_RECIPE_TYPE, ATItems.LIMIT_MATRIX.get());
        registration.addRecipeCatalysts(InfusionCategory.RUNIC_RECIPE_TYPE, ATItems.LIMIT_MATRIX.get());
        registration.addRecipeCatalysts(MultiblockCategory.RECIPE_TYPE, ATItems.PULVIS_PHILOSOPHORUM.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            var recipes = level.getRecipeManager();
            registration.addRecipes(LIMIT_INFUSION, recipes.getAllRecipesFor(ATRecipeSerializers.LIMIT_INFUSION.get()));
            registration.addRecipes(MultiblockCategory.RECIPE_TYPE, recipes.getAllRecipesFor(ATRecipeSerializers.PULVIS.get())
                    .stream().map(holder -> new RecipeHolder<DustTrigger>(holder.id(), holder.value().delegate())).toList());
        }
        registration.addRecipes(COLLAPSE, List.of(CollapsePage.MATTER, CollapsePage.CRYSTAL, CollapsePage.SINGULARITY));
        registration.addRecipes(TYPE, List.of(CollectorPage.values()));
        registration.addItemStackInfo(ATItems.PRIMORDIAL_INFUSION_PILLAR.toStack(),
                Component.translatable("jei.arcane_terminus.primordial_infusion_pillar"));
        registration.addItemStackInfo(ATItems.IRIDESCENT_WHITE_HOLE.toStack(),
                Component.translatable("jei.arcane_terminus.iridescent_white_hole"));
    }

    private static final class LimitInfusionCategory implements IRecipeCategory<RecipeHolder<LimitMatrixInfusionRecipe>> {
        private static final ResourceLocation STARS = ArcaneTerminus.identifier("textures/gui/limit_infusion.png");
        private static final ChatFormatting[] RISK_COLORS = {ChatFormatting.DARK_BLUE, ChatFormatting.BLUE,
                ChatFormatting.DARK_PURPLE, ChatFormatting.YELLOW, ChatFormatting.GOLD, ChatFormatting.DARK_RED};
        private final InfusionCategory<LimitMatrixInfusionRecipe> infusion;
        private final IDrawable icon;

        LimitInfusionCategory(IGuiHelper gui) {
            infusion = new InfusionCategory<>(gui, LIMIT_INFUSION, "gui.arcane_terminus.limit_matrix_infusion");
            icon = gui.createDrawableItemStack(ATItems.LIMIT_MATRIX.toStack());
        }

        @Override public RecipeType<RecipeHolder<LimitMatrixInfusionRecipe>> getRecipeType() { return LIMIT_INFUSION; }
        @Override public Component getTitle() { return infusion.getTitle(); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return infusion.getWidth(); }
        @Override public int getHeight() { return 190; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<LimitMatrixInfusionRecipe> recipe, IFocusGroup focuses) {
            infusion.setRecipe(builder, recipe, focuses);
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<LimitMatrixInfusionRecipe> recipe,
                                       IFocusGroup focuses) {
            var aspects = builder.getRecipeSlots().getSlots(RecipeIngredientRole.INPUT).stream()
                    .filter(slot -> slot.getIngredients(AspectIngredientType.INSTANCE).findAny().isPresent()).toList();
            int count = aspects.size();
            if (count > 12) {
                var grid = builder.addScrollGridWidget(aspects, 6, 2);
                grid.setPosition((getWidth() - grid.getWidth()) / 2, InfusionCategory.ASPECT_Y);
                return;
            }
            int columns = count <= 6 ? count : Math.ceilDiv(count, 2);
            for (int i = 0; i < count; i++) {
                int row = i / columns;
                int size = Math.min(columns, count - row * columns);
                int left = (getWidth() - 16 - (size - 1) * 23) / 2;
                int y = InfusionCategory.ASPECT_Y + (count <= 6 ? 10 : row * 21);
                aspects.get(i).setPosition(left + i % columns * 23, y);
            }
        }

        @Override
        public void draw(RecipeHolder<LimitMatrixInfusionRecipe> recipe, IRecipeSlotsView slots,
                         GuiGraphics graphics, double mouseX, double mouseY) {
            GuiBlend.withAlphaBlend(graphics, () -> {
                graphics.blit(STARS, 0, 0, 0, 0, getWidth(), getHeight(), getWidth(), getHeight());
                graphics.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, 30, 40, 413, 154, 86, 86, 512, 512);
                graphics.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, 57, 0, 40, 6, 32, 32, 512, 512);
            });
            var client = Minecraft.getInstance();
            if (!recipe.value().doesPassGate(client.player)) {
                graphics.renderItem(Items.BARRIER.getDefaultInstance(), 92, 9);
            }
            int risk = Math.min(recipe.value().instability() / 2, RISK_COLORS.length - 1);
            var level = Component.translatable("gui.thaumaturge.infusion.instability." + risk).withStyle(RISK_COLORS[risk]);
            var text = Component.translatable("gui.thaumaturge.infusion.instability", level);
            graphics.drawString(client.font, text, (getWidth() - client.font.width(text)) / 2, 178, 0xFF504030, false);
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<LimitMatrixInfusionRecipe> recipe,
                               IRecipeSlotsView slots, double mouseX, double mouseY) {
            infusion.getTooltip(tooltip, recipe, slots, mouseX, mouseY);
        }
    }

    private static final class CollapseCategory implements IRecipeCategory<CollapsePage> {
        private final IDrawable icon;

        CollapseCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(ATItems.NINE_REALMS_FURNACE.toStack());
        }

        @Override public RecipeType<CollapsePage> getRecipeType() { return COLLAPSE; }
        @Override public Component getTitle() { return Component.translatable("gui.arcane_terminus.collapse"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 144; }
        @Override public int getHeight() { return 96; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CollapsePage page, IFocusGroup focuses) {
            builder.addInputSlot(CollapsePage.INPUT_X, CollapsePage.INPUT_Y).addItemStacks(page.inputs());
            builder.addOutputSlot(CollapsePage.OUTPUT_X, CollapsePage.OUTPUT_Y).addItemStack(page.result());
        }

        @Override
        public void draw(CollapsePage page, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            page.draw(graphics, 0, 0);
        }
    }

    private static final class Category implements IRecipeCategory<CollectorPage> {
        private final IDrawable icon;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(CollectorPage.BASIC.collector());
        }

        @Override public RecipeType<CollectorPage> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("gui.arcane_terminus.collection"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 164; }
        @Override public int getHeight() { return 88; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CollectorPage page, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 38, 26).addItemStack(page.collector());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 115, 25).addItemStack(page.crystal());
        }

        @Override
        public void draw(CollectorPage page, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            page.renderJei(graphics);
        }
    }
}
