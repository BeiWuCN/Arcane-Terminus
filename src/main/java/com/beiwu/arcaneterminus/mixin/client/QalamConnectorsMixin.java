package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.research.ResearchParent;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.render.research.ConnectorRenderer;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ThaumonomiconBrowserScreen.class)
public abstract class QalamConnectorsMixin {
    @Unique
    private static final ResourceKey<IResearchEntry> arcaneTerminus$QALAM = ResourceKey.create(
            IResearchEntry.REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath(ArcaneTerminus.MODID, "qalam"));
    @Unique
    private static final ResourceLocation arcaneTerminus$LEAF =
            ResourceLocation.fromNamespaceAndPath(ArcaneTerminus.MODID, "sibyl_leaf");
    @Unique
    private static final ResourceLocation arcaneTerminus$PEARL =
            ResourceLocation.fromNamespaceAndPath(ArcaneTerminus.MODID, "extremely_primordial_pearl");
    @Unique
    private static final int arcaneTerminus$NODE_CENTER = 8;

    @WrapOperation(method = "renderConnectors",
            slice = @Slice(to = @At(value = "INVOKE", ordinal = 1,
                    target = "Lcom/leclowndu93150/thaumaturge/api/research/IResearchEntry;siblings()Ljava/util/Set;")),
            at = @At(value = "INVOKE",
                    target = "Lcom/leclowndu93150/thaumaturge/client/render/research/ConnectorRenderer;draw(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIFZZ)V"),
            require = 2)
    private void arcaneTerminus$routeQalamParent(GuiGraphics graphics, int column, int row, int parentColumn,
            int parentRow, int originX, int originY, int color, float layer, boolean arrow, boolean flipped,
            Operation<Void> original, @Local ResearchParent parent) {
        if (!flipped && parentRow > row && Math.abs(parentColumn - column) == 1
                && (parent.id().equals(arcaneTerminus$LEAF) || parent.id().equals(arcaneTerminus$PEARL))) {
            var level = Minecraft.getInstance().level;
            var qalam = level == null ? null : level.registryAccess().registryOrThrow(IResearchEntry.REGISTRY_KEY)
                    .get(arcaneTerminus$QALAM);
            if (qalam != null && column == qalam.column() && row == qalam.row()) {
                arcaneTerminus$drawSideArrow(graphics, column, row, parentColumn, parentRow, originX, originY, color);
                return;
            }
        }
        original.call(graphics, column, row, parentColumn, parentRow, originX, originY, color, layer, arrow, flipped);
    }

    @Unique
    private static void arcaneTerminus$drawSideArrow(GuiGraphics graphics, int column, int row, int parentColumn,
            int parentRow, int originX, int originY, int color) {
        int centerX = originX + column * ConnectorRenderer.CELL_SIZE + arcaneTerminus$NODE_CENTER;
        int centerY = originY + row * ConnectorRenderer.CELL_SIZE + arcaneTerminus$NODE_CENTER;
        int parentX = originX + parentColumn * ConnectorRenderer.CELL_SIZE + arcaneTerminus$NODE_CENTER;
        boolean fromLeft = parentColumn < column;
        for (int nextRow = row + 1; nextRow < parentRow; nextRow++) {
            int segmentY = originY + nextRow * ConnectorRenderer.CELL_SIZE + arcaneTerminus$NODE_CENTER;
            GuiBlend.blitTinted(graphics, TTScreenTextures.RESEARCH_BROWSER, parentX - 12, segmentY - 12,
                    0.0F, 228.0F, 24, 24, 256, 256, color);
        }
        GuiBlend.blitTinted(graphics, TTScreenTextures.RESEARCH_BROWSER, parentX - 12, centerY - 12,
                fromLeft ? 120.0F : 96.0F, 228.0F, 24, 24, 256, 256, color);
        GuiBlend.blitTinted(graphics, TTScreenTextures.RESEARCH_BROWSER, centerX - 16, centerY - 16,
                fromLeft ? 128.0F : 160.0F, 112.0F, 32, 32, 256, 256, color);
    }
}
