package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import com.beiwu.arcaneterminus.network.UrnReleasePayload;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.content.particle.CurlyWispParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.FluxSwirlParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.StabilizerRuneParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.VisSparkleParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.WispFlameParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.WispyMoteParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class UrnVisFlow {
    private static final Map<BlockPos, UrnVisFlow> ACTIVE = new HashMap<>();
    private static final int WAVE = 8;
    private static final int TAIL = 14;
    private static final int SAMPLES = 20;
    private static final ResourceLocation TRAIL_TEXTURE = TTIds.rl("textures/effect/beaml.png");
    private static final ResourceLocation WISP_TEXTURE = TTIds.rl("textures/effect/auranodes.png");
    private final HalahalaUrnBlockEntity urn;
    private final Vec3 mouth;
    private final List<Wisp> wisps = new ArrayList<>();
    private int age;

    private static final class Wisp {
        private final int delay;
        private final int color;
        private final double strength;
        private final int visTint;
        private final int duration;
        private final Vec3[] path;

        Wisp(RandomSource random, int delay, int color, int sector, double strength) {
            this.delay = delay;
            this.color = color;
            this.strength = strength;
            visTint = FastColor.ARGB32.lerp(0.30F, color, 0xFFB8F5FF);
            duration = 118 + random.nextInt(29);
            path = new Vec3[2 * duration + 1];

            double angle = sector * Math.PI / 4 + (random.nextDouble() - 0.5) * 0.55;
            double reach = 80 + 48 * strength + random.nextDouble() * 16;
            double acceleration = 0.24 + random.nextDouble() * 0.48;
            double curl = (random.nextBoolean() ? 1 : -1) * (1.2 + 2.4 * random.nextDouble());
            double unwind = 1.4 + random.nextDouble() * 1.2;
            double bend = 0.06 + random.nextDouble() * 0.26;
            double turns = 5 + random.nextDouble() * 10;
            double phase = random.nextDouble() * Math.TAU;
            double lift = 2.4 + random.nextDouble() * (4 + 2.2 * strength);
            double climb = 1.25 + random.nextDouble() * 1.5;
            double slope = 0.055 + random.nextDouble() * 0.15;
            double swell = 9 + random.nextDouble() * 11;
            double offset = random.nextDouble() * Math.TAU;
            for (int i = 0; i < path.length; i++) {
                double t = (double) i / (path.length - 1);
                double travel = t * t * t / (acceleration + (1 - acceleration) * t * t);
                double radius = 0.09 + 2.4 * t + (reach - 2.49) * travel;
                double launch = curl * Math.pow(Math.max(0, 1 - unwind * t), 4);
                double drift = bend * Math.sin(turns * t + phase) * Math.sin(Math.PI * t);
                double turn = angle + launch + drift;
                double rise = 1 - Math.pow(Math.max(0, 1 - climb * t), 2);
                double wave = Math.sin(swell * t + offset);
                double height = 0.24 + lift * rise * (1 - 0.5 * rise * rise)
                        + radius * slope * (1 + 0.65 * wave) + 0.65 * rise * wave;
                path[i] = new Vec3(Math.cos(turn) * radius, height, Math.sin(turn) * radius);
            }
        }

        int tint(double t) {
            float blend = (float) Mth.smoothstep(Mth.clamp(t * 6.6, 0, 1));
            return FastColor.ARGB32.lerp(blend, 0xFFC17AF5, visTint);
        }

        Vec3 position(Vec3 origin, double t) {
            double sample = t * (path.length - 1);
            int index = Mth.clamp((int) sample, 0, path.length - 2);
            return origin.add(path[index].lerp(path[index + 1], sample - index));
        }
    }

    private UrnVisFlow(HalahalaUrnBlockEntity urn) {
        this.urn = urn;
        mouth = Vec3.atBottomCenterOf(urn.getBlockPos()).add(0, 1.04, 0);
    }

    private void release(ClientLevel level, int directions, int count) {
        count = Math.min(count, UrnReleasePayload.MAX_WISPS - wisps.size());
        if (count <= 0) return;
        var random = level.random;
        var aspects = level.registryAccess().lookupOrThrow(IAspect.REGISTRY_KEY);
        int available = directions == 0 ? 0xff : directions;
        int remaining = available;
        int previous = 0;
        int primal = random.nextInt(TTAspects.PRIMALS.size());
        int delay = wisps.isEmpty() ? age + 12 : Math.max(age + 4, wisps.getLast().delay + 3);
        int spacing = Math.max(2, 4 - (count - 1) / WAVE);
        double strength = Math.sqrt((double) count / UrnReleasePayload.MAX_WISPS);
        for (int i = 0; i < count; i++) {
            if (i > 0 && i % WAVE == 0) delay += 3 + random.nextInt(7);
            if (remaining == 0) remaining = available;
            previous = pickDirection(random, remaining, previous);
            remaining &= ~previous;
            int sector = Integer.numberOfTrailingZeros(previous);
            int color = aspects.get(TTAspects.PRIMALS.get(primal)).map(holder -> holder.value().color()).orElse(0xFFFFFF);
            wisps.add(new Wisp(random, delay, color, sector, strength));
            primal = (primal + 1) % TTAspects.PRIMALS.size();
            delay += spacing - 1 + random.nextInt(4);
        }
    }

    private static int pickDirection(RandomSource random, int remaining, int previous) {
        int choices = remaining & ~previous;
        if (choices == 0) return previous;
        int skip = random.nextInt(Integer.bitCount(choices));
        for (int i = 0; i < skip; i++) choices &= choices - 1;
        return Integer.lowestOneBit(choices);
    }

    public static void start(BlockPos pos, int directions, int count) {
        var level = Minecraft.getInstance().level;
        if (level == null || count <= 0 || !level.isLoaded(pos)
                || !(level.getBlockEntity(pos) instanceof HalahalaUrnBlockEntity urn)) return;
        var flow = ACTIVE.compute(pos, (key, current) -> current != null && current.urn == urn
                ? current : new UrnVisFlow(urn));
        flow.release(level, directions & 0xff, count);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        var mc = Minecraft.getInstance();
        ACTIVE.values().removeIf(flow -> mc.level == null || flow.urn.getLevel() != mc.level
                || flow.urn.isRemoved() || (!mc.isPaused() && flow.advance(mc.level)));
    }

    private boolean advance(ClientLevel level) {
        age++;
        wisps.removeIf(wisp -> age >= wisp.delay + wisp.duration);
        if (wisps.isEmpty()) return true;
        var random = level.random;
        if (age >= 6 && age <= 15 && age % 3 == 0) {
            var swirl = new FluxSwirlParticleOptions(0xB43BCB, 1.45F, 0.2F);
            level.addParticle(swirl, mouth.x, mouth.y, mouth.z,
                    random.nextGaussian() * 0.024, 0.06, random.nextGaussian() * 0.024);
        }
        if (age == 10) {
            level.addParticle(new StabilizerRuneParticleOptions(13), mouth.x, mouth.y + 0.26, mouth.z, 0, 0.018, 0);
        }
        if (age >= 8 && age <= wisps.getLast().delay && age % 2 == 0) {
            level.addParticle(new WispFlameParticleOptions(0xBA62FE, 0.72F, 2.8F, 0.05F, 0),
                    mouth.x, mouth.y + 0.15, mouth.z, 0, 0.018, 0);
        }
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (Wisp wisp : wisps) {
            int tick = age - wisp.delay;
            if (tick < 0 || tick >= wisp.duration || tick % 2 != 0) continue;
            double t = (double) tick / wisp.duration;
            Vec3 p = wisp.position(mouth, t);
            double distanceSquared = p.distanceToSqr(eye);
            if (distanceSquared < 2.25 || distanceSquared > 32 * 32) continue;
            if (tick == 0) {
                level.addParticle(new CurlyWispParticleOptions(0xC17AF5, 0.63F, 0.38F, 0, 0),
                        p.x, p.y, p.z, 0, 0.042, 0);
                Vec3 target = wisp.position(mouth, 0.21);
                var vis = new VisSparkleParticleOptions(target.x, target.y, target.z, wisp.color);
                level.addParticle(vis, p.x, p.y, p.z, 0, 0, 0);
            }
            int color = wisp.tint(t);
            Vec3 drift = wisp.position(mouth, t + 1.0 / wisp.duration).subtract(p).scale(0.48);
            float size = (float) (1.3 + 0.32 * Math.sin(0.52 * tick)) * Math.min(1, (wisp.duration - tick) / 9F);
            var flame = new WispFlameParticleOptions(color, 0.55F, size * (float) (1 + t), 0.02F, 0);
            level.addParticle(flame, p.x, p.y, p.z, drift.x, drift.y, drift.z);
            if (tick % 4 == 0) {
                var mote = new WispyMoteParticleOptions(color, 12, 0, WispyMoteParticleOptions.NO_ENTITY, true);
                level.addParticle(mote, p.x, p.y, p.z,
                        random.nextGaussian() * 0.02, random.nextDouble() * 0.04, random.nextGaussian() * 0.02);
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (ACTIVE.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        renderLayer(event, partial, TRAIL_TEXTURE);
        renderLayer(event, partial, WISP_TEXTURE);
    }

    private static void renderLayer(RenderLevelStageEvent event, float partial, ResourceLocation texture) {
        boolean heads = texture.equals(WISP_TEXTURE);
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        boolean drew = false;
        for (var flow : ACTIVE.values()) {
            if (flow.urn.isRemoved() || flow.urn.getLevel() != Minecraft.getInstance().level) continue;
            if (WorldGlowPass.enqueue(texture, false,
                    (vertices, camera) -> flow.draw(camera, new PoseStack(), vertices, partial, heads))) continue;
            flow.draw(event.getCamera(), event.getPoseStack(),
                    buffers.getBuffer(TTRenderTypes.additiveTextured(texture)), partial, heads);
            drew = true;
        }
        if (drew) buffers.endBatch(TTRenderTypes.additiveTextured(texture));
    }

    private void draw(Camera camera, PoseStack pose, VertexConsumer vertices, float partial, boolean heads) {
        Vec3 offset = mouth.subtract(camera.getPosition());
        for (var wisp : wisps) {
            double elapsed = age + partial - wisp.delay;
            if (elapsed <= 0 || elapsed >= wisp.duration) continue;
            double fade = Mth.smoothstep(Math.min(1, Math.min(elapsed / 5, (wisp.duration - elapsed) / 14)));
            if (heads) {
                double t = elapsed / wisp.duration;
                Vec3 p = wisp.position(offset, t);
                double distance = p.length();
                double brightness = fade * nearFade(distance);
                double size = (0.22 + 0.055 * wisp.strength + 0.018 * distance) * Math.sqrt(brightness);
                int frame = (int) elapsed % 16;
                drawWisp(camera, pose, vertices, p, frame, size, wisp.tint(t), brightness * 0.96);
                drawWisp(camera, pose, vertices, p, frame, size * 0.42, 0xFFFFFF, brightness * 0.80);
                continue;
            }
            Vec3 last = null;
            Vec3 lastSide = null;
            int lastColor = 0;
            var matrix = pose.last().pose();
            for (int i = 0; i <= SAMPLES; i++) {
                double along = (double) i / SAMPLES;
                double t = (elapsed - (1 - along) * Math.min(TAIL, elapsed)) / wisp.duration;
                Vec3 p = wisp.position(offset, t);
                int color = wisp.tint(t);
                color = FastColor.ARGB32.lerp((float) (0.35 * Math.pow(along, 5)), color, 0xFFFFFFFF);
                double tip = Math.min(1, (1 - along) * 8);
                double distance = p.length();
                double distanceFade = nearFade(distance);
                int alpha = (int) (210 * fade * along * Math.sqrt(tip) * distanceFade);
                color = (alpha << 24) | (color & 0xffffff);
                double width = (0.079 + 0.02 * wisp.strength + 0.006 * distance)
                        * Math.sqrt(along * tip * fade * distanceFade);
                Vec3 tangent = wisp.position(Vec3.ZERO, Math.min(1, t + 0.01))
                        .subtract(wisp.position(Vec3.ZERO, Math.max(0, t - 0.01)));
                Vec3 side = tangent.cross(p).normalize().scale(width);
                if (last != null) {
                    if (lastSide.dot(side) < 0) side = side.reverse();
                    vertex(vertices, matrix, last.subtract(lastSide), 0, lastColor);
                    vertex(vertices, matrix, last.add(lastSide), 1, lastColor);
                    vertex(vertices, matrix, p.add(side), 1, color);
                    vertex(vertices, matrix, p.subtract(side), 0, color);
                }
                last = p;
                lastSide = side;
                lastColor = color;
            }
        }
    }

    private static double nearFade(double distance) {
        return Mth.smoothstep(Mth.clamp((distance - 0.45) / 1.65, 0, 1));
    }

    private static void drawWisp(Camera camera, PoseStack pose, VertexConsumer vertices, Vec3 p, int frame,
                                 double radius, int color, double alpha) {
        if (radius <= 0) return;
        int tint = ((int) (alpha * 255) << 24) | (color & 0xffffff);
        // Thaumaturge's wisp animation occupies the first 16 tiles in row 25.
        float u = frame / 32F;
        float v = 25 / 32F;
        float span = 1 / 32F;
        pose.pushPose();
        try {
            pose.translate(p.x, p.y, p.z);
            pose.mulPose(camera.rotation());
            var matrix = pose.last().pose();
            float r = (float) radius;
            vertices.addVertex(matrix, -r, -r, 0).setUv(u, v + span).setColor(tint).setLight(LightTexture.FULL_BRIGHT);
            vertices.addVertex(matrix, -r, r, 0).setUv(u, v).setColor(tint).setLight(LightTexture.FULL_BRIGHT);
            vertices.addVertex(matrix, r, r, 0).setUv(u + span, v).setColor(tint).setLight(LightTexture.FULL_BRIGHT);
            vertices.addVertex(matrix, r, -r, 0).setUv(u + span, v + span).setColor(tint).setLight(LightTexture.FULL_BRIGHT);
        } finally {
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer vertices, Matrix4f matrix, Vec3 point, float v, int color) {
        vertices.addVertex(matrix, (float) point.x, (float) point.y, (float) point.z)
                .setUv(0.5F, v).setColor(color).setLight(LightTexture.FULL_BRIGHT);
    }
}
