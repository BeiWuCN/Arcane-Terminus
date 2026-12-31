package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.screen.ThaumatoriumScreen;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.MenuThaumatorium;
import com.leclowndu93150.thaumaturge.network.ClientboundThaumatoriumRecipesPayload.Entry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;

@Mixin(ThaumatoriumScreen.class)
public abstract class ThaumatoriumScreenMixin extends AbstractContainerScreen<MenuThaumatorium> {
    @Shadow private int index;
    @Unique private ResourceLocation arcaneTerminus$preview;
    @Unique private EditBox arcaneTerminus$search;
    @Unique private List<Entry> arcaneTerminus$source;
    @Unique private List<Entry> arcaneTerminus$matches = List.of();

    protected ThaumatoriumScreenMixin(MenuThaumatorium menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        String query = arcaneTerminus$search == null ? "" : arcaneTerminus$search.getValue();
        var hint = Component.translatable("gui.arcane_terminus.search_formula");
        arcaneTerminus$search = addRenderableWidget(new EditBox(font, leftPos + 39, topPos + 107, 98, 12, hint));
        arcaneTerminus$search.setHint(hint);
        arcaneTerminus$search.setMaxLength(100);
        arcaneTerminus$search.setValue(query);
        arcaneTerminus$search.setResponder(text -> {
            arcaneTerminus$source = null;
            index = 0;
        });
        arcaneTerminus$updateSearch();
    }

    @Unique
    private void arcaneTerminus$updateSearch() {
        boolean show = menu.blockEntity != null && menu.blockEntity.maxRecipes() >= 32;
        if (!show && arcaneTerminus$search.visible) {
            arcaneTerminus$search.setValue("");
            if (getFocused() == arcaneTerminus$search) setFocused(null);
        }
        arcaneTerminus$search.visible = show;
        arcaneTerminus$search.active = show;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void arcaneTerminus$refresh(GuiGraphics graphics, int x, int y, float partial, CallbackInfo ci) {
        arcaneTerminus$updateSearch();
        arcaneTerminus$preview = null;
        if (!arcaneTerminus$search.visible) return;
        var visible = arcaneTerminus$filtered(menu.clientRecipes);
        int first = index * 2;
        int column = x - leftPos - 48;
        int row = y - topPos - 56;
        int hovered = first + row / 16 * 2 + column / 16;
        if (column >= 0 && column < 32 && row >= 0 && row < 48 && hovered < visible.size()) {
            arcaneTerminus$preview = visible.get(hovered).id();
        } else if (!arcaneTerminus$search.getValue().isBlank() && first < visible.size()) {
            arcaneTerminus$preview = visible.get(first).id();
        }
    }

    @ModifyExpressionValue(method = "drawAspectBars", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/BlockEntityThaumatorium;queue()Ljava/util/List;"))
    private List<ResourceLocation> arcaneTerminus$previewFormula(List<ResourceLocation> queue) {
        if (!arcaneTerminus$search.visible) return queue;
        if (arcaneTerminus$preview != null) return List.of(arcaneTerminus$preview);
        if (!arcaneTerminus$search.getValue().isBlank()) return List.of();
        return queue.isEmpty() ? queue : List.of(queue.getFirst());
    }

    @ModifyExpressionValue(method = {"renderBackgroundOverlay", "mouseClicked"}, at = @At(value = "FIELD",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/MenuThaumatorium;clientRecipes:Ljava/util/List;"))
    private List<Entry> arcaneTerminus$filtered(List<Entry> entries) {
        if (!arcaneTerminus$search.visible) return entries;
        if (arcaneTerminus$source != entries) {
            arcaneTerminus$source = entries;
            String query = arcaneTerminus$search.getValue().strip().toLowerCase(Locale.ROOT);
            arcaneTerminus$matches = query.isEmpty() ? entries : entries.stream()
                    .filter(e -> e.id().toString().contains(query)
                            || e.output().getHoverName().getString().toLowerCase(Locale.ROOT).contains(query))
                    .toList();
            index = Math.min(index, Math.max(0, (arcaneTerminus$matches.size() + 1) / 2 - 3));
        }
        return arcaneTerminus$matches;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$focusSearch(double x, double y, int button,
            CallbackInfoReturnable<Boolean> result) {
        var search = arcaneTerminus$search;
        if (!search.visible) return;
        if (!search.isMouseOver(x, y)) {
            if (getFocused() == search) setFocused(null);
        } else if (button == 1) {
            search.setValue("");
            setFocused(search);
            result.setReturnValue(true);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (arcaneTerminus$search.visible && isHovering(44, 52, 49, 53, x, y) && vertical != 0) {
            int rows = (arcaneTerminus$filtered(menu.clientRecipes).size() + 1) / 2;
            index = Math.clamp(index + (vertical > 0 ? -3 : 3), 0, Math.max(0, rows - 3));
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }
}
