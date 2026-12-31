package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock;
import com.beiwu.arcaneterminus.client.render.WorldGlowPass;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismWorldPass;
import com.beiwu.arcaneterminus.client.render.blackhole.OriginBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.StellarVolumeRenderer;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Quaternionf;

import java.util.EnumSet;

import static com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock.COLLAPSE_TICKS;

public final class NineRealmsFurnaceRenderer implements BlockEntityRenderer<BlockEntityInfernalFurnace> {
    private static final Material STAR = new Material(InventoryMenu.BLOCK_ATLAS,
            ArcaneTerminus.identifier("block/red_supergiant"));
    private static final Material CORONA = new Material(InventoryMenu.BLOCK_ATLAS,
            ArcaneTerminus.identifier("block/red_supergiant_corona"));
    private static final ResourceLocation JET = ArcaneTerminus.identifier("textures/effect/polar_jet.png");
    private static final float CORONA_SCALE = 1.09F;
    private static final ModelPart.Cube CORE = new ModelPart.Cube(0, 0, -8, -8, -8, 16, 16, 16,
            0, 0, 0, false, 64, 32, EnumSet.allOf(Direction.class));

    public NineRealmsFurnaceRenderer(BlockEntityRendererProvider.Context context) {}

    public static void install(ModelEvent.ModifyBakingResult event) {
        for (var state : ATBlocks.NINE_REALMS_FURNACE.get().getStateDefinition().getPossibleStates()) {
            event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(state),
                    (key, model) -> new BakedModelWrapper<BakedModel>(model) {
                        @Override
                        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
                            return IrisCompat.shadersActive() ? ChunkRenderTypeSet.none() : super.getRenderTypes(state, random, data);
                        }
                    });
        }
    }

    @Override
    public AABB getRenderBoundingBox(BlockEntityInfernalFurnace furnace) {
        return new AABB(furnace.getBlockPos()).inflate(1);
    }

    @Override
    public int getViewDistance() {
        return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 + 32;
    }

    @Override
    public boolean shouldRender(BlockEntityInfernalFurnace furnace, Vec3 camera) {
        return furnace.getBlockState().is(ATBlocks.NINE_REALMS_FURNACE.get())
                && BlockEntityRenderer.super.shouldRender(furnace, camera);
    }

    @Override
    public void render(BlockEntityInfernalFurnace furnace, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        var level = furnace.getLevel();
        if (level == null || !furnace.getBlockState().is(ATBlocks.NINE_REALMS_FURNACE.get())) return;
        // Shader packs can apply block-local parallax and light offsets to a 3x3 terrain quad.
        // Submit the complete housing with one origin instead.
        if (IrisCompat.shadersActive()) {
            var dispatcher = Minecraft.getInstance().getBlockRenderer();
            var state = furnace.getBlockState();
            dispatcher.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS)),
                    state, dispatcher.getBlockModel(state), 1, 1, 1, light, overlay, ModelData.EMPTY, null);
            if (IrisCompat.isShadowPass()) return;
        }
        long tick = level.getGameTime();
        float expansion = ATBlocks.NINE_REALMS_FURNACE.get().expansion(furnace, tick, partialTick);
        if (!furnace.getBlockState().getValue(NineRealmsFurnaceBlock.COLLAPSED)) {
            renderStar(tick, partialTick, expansion, pose, buffers);
            return;
        }
        float age = ATBlocks.NINE_REALMS_FURNACE.get().collapseAge(furnace, tick, partialTick);
        if (age < 15) {
            float contraction = Math.min(1, age / 11);
            float size = 0.40F + 0.095F * Mth.sin(contraction * Mth.PI) - 0.34F * contraction * contraction;
            if (age > 11) {
                float rebound = (age - 11) / 4;
                size = 0.06F * (1 - rebound) + 0.12F * Mth.sin(rebound * Mth.PI);
            }
            drawStar(tick, partialTick, size, pose, buffers);
        }
        if (age > 14) {
            float progress = Math.min(1, (age - 14) / (COLLAPSE_TICKS - 14));
            float scale = 1 - (1 - progress) * (1 - progress) * (1 - progress);
            float disk = scale * (0.49F + expansion * 0.04F);
            OriginBlackHoleRenderer.enqueueLens(furnace.getBlockPos().getCenter(), disk * 1.32F, 0.043F);
            Vec3 center = furnace.getBlockPos().getCenter();
            float tilt = (tick % 160 + partialTick) * Mth.TWO_PI / 160;
            var axis = new Quaternionf().rotationX(0.22F + 0.07F * Mth.sin(tilt))
                    .rotateZ(0.17F + 0.21F * Mth.cos(tilt));
            float spin = -(tick % 128 + partialTick) * Mth.TWO_PI / 128;
            float phase = (tick % 10 + partialTick) * 0.1F;
            float core = scale * (0.118F + expansion * 0.034F);
            boolean queued = PrismWorldPass.enqueue(InventoryMenu.BLOCK_ATLAS, center, (local, shell, arms) -> {
                local.mulPose(axis);
                RenderType solid = RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS);
                drawHole(local, type -> type == solid ? shell : arms, spin, core, disk);
            });
            boolean jetQueued = WorldGlowPass.enqueue(JET, false, (vertices, camera) -> {
                Vec3 delta = center.subtract(camera.getPosition());
                var local = new PoseStack();
                local.translate(delta.x, delta.y, delta.z);
                local.mulPose(axis);
                jets(local, vertices, scale, expansion, phase);
            });
            if (!queued || !jetQueued) {
                pose.pushPose();
                try {
                    pose.translate(0.5, 0.5, 0.5);
                    pose.mulPose(axis);
                    if (!queued) drawHole(pose, buffers, spin, core, disk);
                    if (!jetQueued) jets(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(JET, false)),
                            scale, expansion, phase);
                } finally {
                    pose.popPose();
                }
            }
        }
        if (age > 10 && age < COLLAPSE_TICKS) {
            float time = (age - 10) / (COLLAPSE_TICKS - 10);
            StellarVolumeRenderer.supernova(furnace.getBlockPos().getCenter(), time);
        }
    }

    private static void drawHole(PoseStack pose, MultiBufferSource buffers, float spin, float core, float disk) {
        var diskPose = pose.last();
        pose.pushPose();
        try {
            pose.mulPose(Axis.YP.rotation(spin));
            PrismBlackHoleRenderer.COLLAPSED_STAR.render(pose.last(), diskPose, buffers, core, disk,
                    disk * PrismBlackHoleRenderer.PRISM_DISK_HALF_HEIGHT, OverlayTexture.NO_OVERLAY, true);
        } finally {
            pose.popPose();
        }
    }

    private static void jets(PoseStack pose, VertexConsumer vertices, float scale, float expansion, float phase) {
        float base = 0.116F + 0.034F * expansion;
        float reach = 0.52F + 0.025F * expansion;
        float width = 0.097F + 0.014F * expansion;
        pose.pushPose();
        pose.scale(scale, scale, scale);
        for (int slice = 0; slice < 3; slice++) {
            float angle = slice * Mth.PI / 3;
            float dx = width * Mth.cos(angle);
            float dz = width * Mth.sin(angle);
            for (int pole = -1; pole <= 1; pole += 2) {
                float y = pole * base;
                int alpha = 255;
                for (int i = 1; i <= 8; i++) {
                    float t = i / 8F;
                    float nextY = pole * Mth.lerp(t, base, reach);
                    int nextAlpha = (int) (215 + 40 * Mth.sin((t - phase) * Mth.TWO_PI));
                    jetVertex(pose.last(), vertices, -dx, y, -dz, 0, t - 0.125F, alpha);
                    jetVertex(pose.last(), vertices, dx, y, dz, 1, t - 0.125F, alpha);
                    jetVertex(pose.last(), vertices, dx, nextY, dz, 1, t, nextAlpha);
                    jetVertex(pose.last(), vertices, -dx, nextY, -dz, 0, t, nextAlpha);
                    y = nextY;
                    alpha = nextAlpha;
                }
            }
        }
        pose.popPose();
    }

    private static void jetVertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float z,
                                  float u, float v, int alpha) {
        vertices.addVertex(pose, x, y, z).setColor(255, 255, 255, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    public static void renderStar(long tick, float partialTick, float expansion, PoseStack pose, MultiBufferSource buffers) {
        drawStar(tick, partialTick, 0.40F + 0.125F * expansion, pose, buffers);
    }

    private static void drawStar(long tick, float partialTick, float size, PoseStack pose, MultiBufferSource buffers) {
        float x = (tick % 460 + partialTick) * Mth.TWO_PI / 460;
        float y = (tick % 320 + partialTick) * Mth.TWO_PI / 320;
        float z = (tick % 700 + partialTick) * Mth.TWO_PI / 700;
        pose.pushPose();
        try {
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(new Quaternionf().rotationYXZ(y, x, -z));
            pose.scale(size, size, size);
            var vertices = buffers.getBuffer(RenderType.beaconBeam(InventoryMenu.BLOCK_ATLAS, false));
            CORE.compile(pose.last(), STAR.sprite().wrap(vertices), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);

            // Reverse the winding so only the corona beyond the star's silhouette is visible.
            pose.scale(-CORONA_SCALE, -CORONA_SCALE, -CORONA_SCALE);
            CORE.compile(pose.last(), CORONA.sprite().wrap(vertices), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        } finally {
            pose.popPose();
        }
    }
}
