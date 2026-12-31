package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.InfinitusCollectorBlockEntity;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorBlock;
import com.leclowndu93150.thaumaturge.client.effect.geometry.TubeMesh;
import com.leclowndu93150.thaumaturge.client.effect.rendertype.EssentiaStreamRenderType;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.effect.StreamPathfinder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class CollectorNodeFlow {
    private static final int[] PALETTE = {0x6DDCF5, 0x9389FF, 0xEB8FDB, 0xFFC483, 0xFFF0CF};
    private static final int RETRACT_TICKS = 14;
    private static final int ROUTE_INTERVAL = 10;
    private static final int ROUTE_TRANSITION_TICKS = 8;
    private static final Map<Endpoints, Flow> FLOWS = new HashMap<>();
    private static ClientLevel currentLevel;
    private static long tick;

    private record Endpoints(BlockPos node, BlockPos collector) {}

    private static final class Flow {
        private long lastPulse;
        private long nextRoute;
        private long startedAt;
        private long retractedAt = -1;
        private List<Vec3> route = List.of();
        private List<Vec3> previousRoute = List.of();
        private long routeChangedAt;
        private double previousGrowthTime;

        private Flow(long now) {
            lastPulse = now;
        }
    }

    private CollectorNodeFlow() {}

    private static void updateLevel(ClientLevel level) {
        if (currentLevel != level) {
            FLOWS.clear();
            currentLevel = level;
            tick = 0;
        }
    }

    public static void refresh(BlockPos node, BlockPos collector) {
        ClientLevel level = Minecraft.getInstance().level;
        updateLevel(level);
        if (level != null && level.getBlockEntity(collector) instanceof InfinitusCollectorBlockEntity) {
            Flow flow = FLOWS.computeIfAbsent(new Endpoints(node, collector), key -> new Flow(tick));
            flow.lastPulse = tick;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        updateLevel(level);
        if (level == null || Minecraft.getInstance().isPaused()) return;
        tick++;
        var iterator = FLOWS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Endpoints ends = entry.getKey();
            Flow flow = entry.getValue();
            boolean active = tick - flow.lastPulse <= 22
                    && level.getBlockEntity(ends.node()) instanceof BlockEntityNode
                    && level.getBlockEntity(ends.collector()) instanceof InfinitusCollectorBlockEntity collector
                    && collector.isNodeInletOpen()
                    && collector.getBlockState().getValue(InfinitusCollectorBlock.LIT);
            if (active && tick >= flow.nextRoute) {
                flow.nextRoute = tick + ROUTE_INTERVAL;
                List<Vec3> route = route(level, ends);
                if (route.isEmpty()) {
                    active = false;
                } else {
                    if (flow.route.isEmpty()) {
                        flow.startedAt = tick;
                        flow.route = route;
                    } else if (!flow.route.equals(route)) {
                        long growthEnd = flow.retractedAt < 0 ? tick : flow.retractedAt;
                        flow.previousGrowthTime = Math.max(0, growthEnd - flow.startedAt);
                        flow.previousRoute = flow.route;
                        flow.routeChangedAt = tick;
                        flow.route = route;
                    }
                    flow.retractedAt = -1;
                }
            }
            if (tick - flow.routeChangedAt >= ROUTE_TRANSITION_TICKS) flow.previousRoute = List.of();
            if (!active && flow.retractedAt < 0) {
                flow.retractedAt = tick;
            }
            if (flow.retractedAt >= 0 && tick - flow.retractedAt >= RETRACT_TICKS) {
                iterator.remove();
            }
        }
    }

    private static List<Vec3> route(ClientLevel level, Endpoints ends) {
        Vec3 start = Vec3.atCenterOf(ends.node());
        Vec3 end = Vec3.atBottomCenterOf(ends.collector()).add(0, 1.02, 0);
        var obstruction = clip(level, start, end);
        if (obstruction.getType() == HitResult.Type.MISS) {
            double horizontal = Math.hypot(start.x - end.x, start.z - end.z);
            Vec3 control = start.lerp(end, 0.5).add(0, Math.min(horizontal * 0.22, 0.55), 0);
            List<Vec3> arc = new ArrayList<>();
            arc.add(start);
            if (appendBend(level, arc, start, control, end)) return arc;
            return List.of(start, end);
        }

        List<Vec3> waypoints = StreamPathfinder.findRoute(level, start, end);
        if (waypoints == null || waypoints.isEmpty()) {
            // The upstream search treats partial blocks as passable. Try their exposed sides as well.
            Vec3 center = Vec3.atCenterOf(obstruction.getBlockPos());
            Vec3 shortest = null;
            double length = Double.POSITIVE_INFINITY;
            for (Direction direction : Direction.values()) {
                Vec3 candidate = center.add(Vec3.atLowerCornerOf(direction.getNormal()).scale(0.64));
                double distance = start.distanceTo(candidate) + candidate.distanceTo(end);
                if (distance < length && clear(level, start, candidate) && clear(level, candidate, end)) {
                    shortest = candidate;
                    length = distance;
                }
            }
            if (shortest == null) return List.of();
            waypoints = List.of(shortest);
        }
        List<Vec3> points = new ArrayList<>();
        points.add(start);
        points.addAll(waypoints);
        points.add(end);

        List<Vec3> rounded = new ArrayList<>();
        rounded.add(start);
        for (int i = 1; i < points.size() - 1; i++) {
            Vec3 corner = points.get(i);
            Vec3 incoming = points.get(i - 1).subtract(corner);
            Vec3 outgoing = points.get(i + 1).subtract(corner);
            double radius = Math.min(0.75, 0.43 * Math.min(incoming.length(), outgoing.length()));
            boolean smoothed = false;
            for (double trim = radius; trim > 0.035; trim *= 0.55) {
                Vec3 before = corner.add(incoming.normalize().scale(trim));
                Vec3 after = corner.add(outgoing.normalize().scale(trim));
                if (appendBend(level, rounded, before, corner, after)) {
                    smoothed = true;
                    break;
                }
            }
            if (!smoothed) rounded.add(corner);
        }
        rounded.add(end);
        for (int i = 1; i < rounded.size(); i++) {
            if (!clear(level, rounded.get(i - 1), rounded.get(i))) return List.of();
        }
        return rounded;
    }

    private static boolean appendBend(ClientLevel level, List<Vec3> points, Vec3 start, Vec3 control, Vec3 end) {
        List<Vec3> bend = new ArrayList<>(9);
        Vec3 previous = points.getLast();
        for (int i = 0; i <= 8; i++) {
            double t = i / 8.0;
            Vec3 point = start.lerp(control, t).lerp(control.lerp(end, t), t);
            if (point.distanceToSqr(previous) < 1.0E-8) continue;
            if (!clear(level, previous, point)) return false;
            bend.add(point);
            previous = point;
        }
        points.addAll(bend);
        return true;
    }

    private static boolean clear(ClientLevel level, Vec3 start, Vec3 end) {
        return clip(level, start, end).getType() == HitResult.Type.MISS;
    }

    private static net.minecraft.world.phys.BlockHitResult clip(ClientLevel level, Vec3 start, Vec3 end) {
        return level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, CollisionContext.empty()));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || FLOWS.isEmpty()) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        boolean drew = false;
        for (Flow flow : FLOWS.values()) {
            double remaining = flow.retractedAt < 0 ? 1 : 1 - (tick - flow.retractedAt + partial) / RETRACT_TICKS;
            if (remaining <= 0 || flow.route.size() < 2) continue;
            double time = tick + partial;
            double growthTime = flow.retractedAt < 0 ? time : flow.retractedAt;
            double grownFor = Math.max(0, growthTime - flow.startedAt);
            double blend = 1;
            if (!flow.previousRoute.isEmpty()) {
                double transition = Mth.clamp((time - flow.routeChangedAt) / ROUTE_TRANSITION_TICKS, 0, 1);
                blend = transition * transition * (3 - 2 * transition);
                drew |= renderRoute(event, buffers, flow.previousRoute, remaining * (1 - blend),
                        flow.previousGrowthTime, time, 1, 1);
            }
            drew |= renderRoute(event, buffers, flow.route, remaining, grownFor, time, blend, blend);
        }
        if (drew) buffers.endBatch(EssentiaStreamRenderType.RENDER_TYPE);
    }

    private static boolean renderRoute(RenderLevelStageEvent event,
                                       MultiBufferSource.BufferSource buffers,
                                       List<Vec3> route, double remaining, double grownFor, double time,
                                       double opacity, double reveal) {
        if (opacity <= 0) return false;
        if (WorldGlowPass.enqueue(EssentiaStreamRenderType.TEXTURE, false,
                (vertices, camera) -> draw(route, remaining, grownFor, time, opacity, reveal,
                        camera.getPosition(), new PoseStack(), vertices))) return false;
        draw(route, remaining, grownFor, time, opacity, reveal,
                event.getCamera().getPosition(), event.getPoseStack(),
                buffers.getBuffer(EssentiaStreamRenderType.RENDER_TYPE));
        return true;
    }

    private static void draw(List<Vec3> route, double remaining, double grownFor, double time,
                             double opacity, double reveal, Vec3 eye, PoseStack pose, VertexConsumer vertices) {
        double[] distances = new double[route.size()];
        for (int i = 1; i < distances.length; i++) {
            distances[i] = distances[i - 1] + route.get(i - 1).distanceTo(route.get(i));
        }
        double length = distances[distances.length - 1];
        if (length < 1.0E-4) return;
        double growth = Mth.clamp(grownFor / Mth.clamp(length * 2.3, 5, 22), 0, 1);
        double head = length * growth * growth * (3 - 2 * growth) * reveal;
        double from = head * (1 - remaining);
        if (head - from < 0.01) return;
        List<Double> sampleDistances = new ArrayList<>();
        sampleDistances.add(from);
        for (int i = 1; i < distances.length; i++) {
            double begin = Math.max(from, distances[i - 1]);
            double end = Math.min(head, distances[i]);
            if (end <= begin) continue;
            int steps = Math.max(1, (int) Math.ceil((end - begin) * 12));
            for (int step = 1; step <= steps; step++) {
                sampleDistances.add(Mth.lerp((double) step / steps, begin, end));
            }
        }
        int samples = sampleDistances.size();
        double[][] points = new double[samples][3];
        float[][] colors = new float[samples][4];
        double[] radii = new double[samples];
        int leg = 1;
        for (int i = 0; i < samples; i++) {
            double distance = sampleDistances.get(i);
            double along = (distance - from) / (head - from);
            while (leg < distances.length - 1 && distances[leg] < distance) leg++;
            double span = distances[leg] - distances[leg - 1];
            Vec3 point = route.get(leg - 1).lerp(route.get(leg), span < 1.0E-6 ? 1 : (distance - distances[leg - 1]) / span);
            points[i][0] = point.x - eye.x;
            points[i][1] = point.y - eye.y;
            points[i][2] = point.z - eye.z;
            double phase = (time / 40 - distance / length) * PALETTE.length;
            int segment = Mth.floor(phase);
            int first = PALETTE[Math.floorMod(segment, PALETTE.length)];
            int second = PALETTE[Math.floorMod(segment + 1, PALETTE.length)];
            for (int channel = 0; channel < 3; channel++) {
                int shift = 16 - channel * 8;
                colors[i][channel] = (float) Mth.lerp(phase - segment, first >> shift & 255, second >> shift & 255) / 255;
            }
            double taper = Math.min(1, Math.min(along * 5, (1 - along) * 3));
            double wave = 0.84 + 0.16 * Math.sin(time * 0.42 - distance * 2.6);
            colors[i][3] = (float) (0.76 * opacity * remaining * Math.min(1, growth * 4));
            radii[i] = 0.095 * Math.sqrt(remaining) * (0.04 + 0.96 * taper) * wave;
        }
        TubeMesh.draw(pose, vertices, points, colors, radii, LightTexture.FULL_BRIGHT, 0.075F, 0);
    }
}
