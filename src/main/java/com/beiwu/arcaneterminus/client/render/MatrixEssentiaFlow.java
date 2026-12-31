package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.mixin.client.EssentiaStreamManagerAccessor;
import com.beiwu.arcaneterminus.mixin.client.MatrixCraftTimeAccessor;
import com.beiwu.arcaneterminus.mixin.client.MatrixStreamAccessor;
import com.beiwu.arcaneterminus.network.MatrixFlowPayload;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.client.effect.geometry.TubeMesh;
import com.leclowndu93150.thaumaturge.client.effect.instance.EssentiaStreamInstance;
import com.leclowndu93150.thaumaturge.client.effect.instance.StreamInstance;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.client.render.blockentity.LegacyItemLift;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionCraftJob;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class MatrixEssentiaFlow {
    private record Key(BlockEntityInfusionMatrix matrix, long startedAt, Holder<IAspect> aspect) {}

    private static final Map<Key, MatrixEssentiaFlow> ACTIVE = new HashMap<>();
    private static final Map<Key, Vec3> ARRIVALS = new HashMap<>();
    private static final ResourceLocation TEXTURE = TTIds.rl("textures/misc/white.png");
    private static final int ORBIT_TICKS = 60;
    private static final int WAVE_TICKS = 84;
    private static final int RIPPLE_TICKS = 46;
    private static final int BLEND_TICKS = 16;
    private static final int TRAIL_POINTS = 20;
    private static final double ENTRY_RADIUS = 1.55;
    private static final float SCALE = 0.078F;

    private final Vec3 center;
    private final Vec3 origin;
    private final Vec3 bend;
    private static EssentiaStreamInstance advancing;
    private final EssentiaStreamInstance stream;
    private final MatrixStreamAccessor motion;
    private final double tailLength;
    private final Vec3 normal;
    private final double phase;
    private final int flightSteps;
    private final int period;
    private final int samplesPerTick;
    private final double orbitRadius;
    private final Vec3 radial;
    private final Vec3 tangent;
    private final long initialCraftAge;
    private double approachAngle;
    private double approachWave;
    private Vec3 entry;
    private Vec3 entryTangent;
    private Vec3 join;
    private Vec3 joinTangent;
    private final int waveSeed;
    private int age;
    private int orbitAge;
    private int elapsed;
    private Vec3 destination;
    private int finishing;
    private int finishDelay;
    private int finishDuration;
    private StreamInstance.Snapshot previousSnapshot;
    private StreamInstance.Snapshot snapshot;
    private final double[][] framePoints = new double[TRAIL_POINTS][3];
    private final float[][] frameColours = new float[TRAIL_POINTS][4];
    private final double[] frameRadii = new double[TRAIL_POINTS];

    private MatrixEssentiaFlow(ClientLevel level, Key key, Vec3 from, int index, int aspectCount) {
        boolean upper = index % 3 == 1;
        boolean outer = index % 3 == 2;
        tailLength = Mth.clamp(1.34 - aspectCount * 0.045, 0.74, 1.18);
        waveSeed = index;
        samplesPerTick = upper ? 2 : 1;
        center = Vec3.atBottomCenterOf(key.matrix().getBlockPos()).add(0, upper ? 0.8 : -0.61, 0);
        var random = RandomSource.create(key.matrix().getBlockPos().asLong() ^ key.startedAt()
                ^ ((long) key.aspect().value().tag().hashCode() << 16));
        normal = upper ? randomNormal(random) : new Vec3(0, random.nextBoolean() ? 1 : -1, 0);
        orbitRadius = upper ? 1.08 : outer ? 0.83 : 0.59;
        initialCraftAge = level.getGameTime() - key.startedAt();
        tangent = normal.cross(Math.abs(normal.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize();
        radial = tangent.cross(normal);
        phase = random.nextDouble() * Math.TAU;
        period = ORBIT_TICKS + random.nextInt(9) - 4;
        flightSteps = from == null ? 0 : Mth.clamp(Mth.ceil(from.distanceTo(center) / 1.45), 2, 8);
        int color = key.aspect().value().color();
        stream = from == null
                ? new EssentiaStreamInstance(center, List.of(center), null, 1, color, index, SCALE, 0, 0)
                : EssentiaStreamManagerAccessor.arcaneTerminus$route(level, from, center, color, index, SCALE, 0, 0);
        motion = (MatrixStreamAccessor) (Object) stream;
        origin = motion.arcaneTerminus$position();
        Vec3 direction = center.subtract(origin).normalize();
        Vec3 side = direction.cross(Math.abs(direction.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize();
        double angle = phase + index * 2.4;
        bend = side.scale(Math.cos(angle)).add(direction.cross(side).scale(Math.sin(angle)));
        if (from == null) {
            entry = Vec3.ZERO;
            orbitAge = BLEND_TICKS;
            for (int t = 1 - TRAIL_POINTS; t <= 0; t++) {
                double lag = (double) t / samplesPerTick;
                appendOrbit(initialCraftAge + lag, orbitAge, lag);
            }
        }
    }

    private static Vec3 randomNormal(RandomSource random) {
        double y = random.nextDouble() * 2 - 1;
        double r = Math.sqrt(1 - y * y);
        double azimuth = random.nextDouble() * Math.TAU;
        return new Vec3(r * Math.cos(azimuth), y, r * Math.sin(azimuth));
    }

    public static boolean isAdvancing(EssentiaStreamInstance stream) {
        return advancing == stream;
    }

    private void gather(Vec3 item, int count, int ingredients) {
        destination = item.subtract(origin);
        // Three cycles per ingredient, two cycles per tick on the standard altar.
        int window = Mth.clamp(ingredients * 3 / 2 - 1, 2, 24);
        int stagger = Math.min(window / 2, (count - 1) * 2);
        finishDelay = count > 1 ? Math.round((float) stagger * waveSeed / (count - 1)) : 0;
        finishDuration = window - stagger;
    }

    private boolean advance() {
        if (destination != null && ++finishing > finishDelay + finishDuration) return true;
        // Seed from server time on entry, then keep adjacent samples one client tick apart.
        long tick = initialCraftAge + ++elapsed;
        if (entry == null) {
            double distance = motion.arcaneTerminus$position().distanceTo(center);
            double boost = ease((distance - ENTRY_RADIUS) / 1.6);
            int steps = flightSteps + (int) Math.round(flightSteps * 0.55 * boost);
            for (int step = 0; step < steps; step++) {
                Vec3 before = motion.arcaneTerminus$position();
                advancing = stream;
                try {
                    stream.tick();
                } finally {
                    advancing = null;
                }
                age++;
                Vec3 head = motion.arcaneTerminus$position();
                if (stream.isExpired() || (step == steps - 1
                        && head.distanceToSqr(center) <= ENTRY_RADIUS * ENTRY_RADIUS)) {
                    beginOrbit(tick, head, head.subtract(before).scale(steps));
                    break;
                }
            }
        } else {
            orbitAge++;
            motion.arcaneTerminus$age(++age);
            for (int i = samplesPerTick - 1; i >= 0; i--) {
                double lag = (double) i / samplesPerTick;
                appendOrbit(tick - lag, orbitAge - lag, age - lag);
            }
        }
        var trail = stream.snapshot(0);
        if (trail != null) {
            var next = previousSnapshot;
            previousSnapshot = snapshot;
            snapshot = next != null ? next : new StreamInstance.Snapshot(
                    new double[TRAIL_POINTS][3], new float[TRAIL_POINTS][4], new double[TRAIL_POINTS],
                    origin.x, origin.y, origin.z, trail.texSlice(), trail.start());
            prepareTrail(tick, trail);
        }
        return false;
    }

    private void prepareTrail(long tick, StreamInstance.Snapshot trail) {
        double[][] points = trail.points();
        double wave = phase + (tick % RIPPLE_TICKS) * Math.TAU / RIPPLE_TICKS;
        double progress = destination == null ? 0 : Math.max(0, (double) (finishing - finishDelay) / finishDuration);
        double opacity = ease(elapsed / 2.0) * (1 - ease((progress - 0.68) / 0.32));
        // Advance the tip only. Each following cross-section travels along the previous trail.
        double[] head = points[0];
        Vec3 tip = new Vec3(head[0], head[1], head[2]);
        double launch = ease(tip.length() / 1.2);
        double settled = ease(orbitAge / (double) BLEND_TICKS);
        double spread = launch * (1 - settled);
        double ripple = 0.11 * settled * Math.sin(wave);
        tip = tip.add(bend.scale(0.46 * spread)).add(normal.scale(ripple));
        if (progress > 0) tip = tip.lerp(destination, ease(progress));
        head[0] = tip.x;
        head[1] = tip.y;
        head[2] = tip.z;
        if (previousSnapshot != null) {
            System.arraycopy(previousSnapshot.points(), 1, points, 1, points.length - 1);
        }
        double reach = Mth.lerp(settled, Math.min(7.6, tip.length()), tailLength);
        sampleTrail(points, trail, opacity, reach * (1 - ease((progress - 0.55) / 0.45)));
    }

    private void sampleTrail(double[][] path, StreamInstance.Snapshot trail, double opacity, double reach) {
        double[][] points = snapshot.points();
        double[] arcLengths = new double[path.length];
        for (int i = 1; i < path.length; i++) {
            arcLengths[i] = arcLengths[i - 1] + distance(path[i - 1], path[i]);
        }
        double available = Math.min(reach, arcLengths[path.length - 1]);
        int segment = 1;
        for (int i = 1; i < TRAIL_POINTS; i++) {
            double along = Math.min(1, (double) (i - 1) / (TRAIL_POINTS - 3));
            double length = along * available;
            while (length > arcLengths[segment] && segment < path.length - 1) {
                segment++;
            }
            double start = arcLengths[segment - 1];
            double end = arcLengths[segment];
            double t = end > start ? Math.min(1, (length - start) / (end - start)) : 0;
            for (int axis = 0; axis < 3; axis++) {
                points[i][axis] = Mth.lerp(t, path[segment - 1][axis], path[segment][axis]);
            }
            double crestRange = Mth.clamp(Math.max(0.48, available * 0.34), 0.48, 1.65);
            double crest = 1 - ease(length / crestRange);
            int slot = Math.min(i, trail.radii().length - 1);
            double width = Mth.lerp(0.84, SCALE * (0.20 + 0.80 * crest), trail.radii()[slot]);
            double tip = Math.sqrt(Math.min(1, length / 0.08));
            snapshot.radii()[i] = tip * width * (1 - along * along) * opacity;
            float light = (float) (0.035 + 0.36 * crest);
            for (int c = 0; c < 3; c++) {
                float tint = trail.colours()[slot][c];
                snapshot.colours()[i][c] = Mth.lerp(light, tint, 1F);
            }
            snapshot.colours()[i][3] = (float) (0.74 * (1 - along * along) * opacity);
        }
        // Round the joints while keeping the actual tip on its route.
        for (int axis = 0; axis < 3; axis++) {
            double last = points[1][axis];
            for (int i = 2; i < TRAIL_POINTS - 1; i++) {
                double current = points[i][axis];
                points[i][axis] = (last + 2 * current + points[i + 1][axis]) * 0.25;
                last = current;
            }
        }
        // The first sample supplies only the tangent for TubeMesh.
        for (int axis = 0; axis < 3; axis++) points[0][axis] = 2 * points[1][axis] - points[2][axis];
    }

    private static double distance(double[] a, double[] b) {
        return Mth.length(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
    }

    private static double ease(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private double turnAt(double tick) {
        return phase + (tick % period) * Math.TAU / period;
    }

    private double waveAt(double tick) {
        return phase + (tick % WAVE_TICKS) * Math.TAU / WAVE_TICKS;
    }

    private void beginOrbit(long tick, Vec3 head, Vec3 velocity) {
        entry = head.subtract(center);
        double heading = Math.atan2(entry.dot(tangent), entry.dot(radial));
        double joinTick = tick + BLEND_TICKS;
        approachAngle = Math.IEEEremainder(heading + Math.PI / 2 - turnAt(joinTick), Math.TAU);
        // Enter the wave on the near side of the orbital plane, moving towards it.
        double height = entry.dot(normal);
        double slope = Math.asin(Mth.clamp(height / ENTRY_RADIUS, -1, 1));
        double entryWave = height > 0 ? Math.PI - slope : slope;
        approachWave = Math.IEEEremainder(entryWave - waveAt(joinTick), Math.TAU);
        join = orbitAt(joinTick, BLEND_TICKS);
        double reach = Math.min(velocity.length() * BLEND_TICKS, entry.distanceTo(join) * 1.8);
        entryTangent = velocity.normalize().scale(reach);
        joinTangent = orbitAt(joinTick + 0.5, BLEND_TICKS + 0.5)
                .subtract(orbitAt(joinTick - 0.5, BLEND_TICKS - 0.5)).scale(BLEND_TICKS);
    }

    private Vec3 orbitAt(double tick, double progress) {
        // Spread phase correction over three turns so even a half-turn offset cannot stall the trail.
        double correction = 1 - ease((progress - BLEND_TICKS) / (3 * period));
        double turn = turnAt(tick) + approachAngle * correction;
        double wave = waveAt(tick) + approachWave * correction;
        double radius = orbitRadius + 0.035 * Math.cos(wave);
        return radial.scale(radius * Math.cos(turn)).add(tangent.scale(radius * Math.sin(turn)))
                .add(normal.scale(0.51 * Math.sin(wave)));
    }

    private Vec3 approach(double t) {
        // Cubic Hermite interpolation matches the incoming velocity and orbital tangent.
        double u = 1 - t;
        return entry.lerp(join, ease(t)).add(entryTangent.scale(t * u * u)).subtract(joinTangent.scale(t * t * u));
    }

    private void appendOrbit(double tick, double progress, double sampleAge) {
        Vec3 offset = progress < BLEND_TICKS ? approach(progress / BLEND_TICKS) : orbitAt(tick, progress);
        Vec3 relative = center.subtract(origin).add(offset);
        // Continue StreamInstance.tick's pulse. Its snapshot already applies the moving radius variation.
        double width = motion.arcaneTerminus$radiusBase() * (0.75 + 0.25 * Math.sin((waveSeed + sampleAge - 1) * 0.5));
        var trail = motion.arcaneTerminus$trail();
        trail.add(new StreamInstance.TrailPoint(width, relative.x, relative.y, relative.z));
        while (trail.size() > TRAIL_POINTS) trail.removeFirst();
    }

    public static void spawn(MatrixFlowPayload pulse) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.isLoaded(pulse.matrix())
                || !(level.getBlockEntity(pulse.matrix()) instanceof BlockEntityInfusionMatrix matrix)
                || !matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get()) || !nearby(matrix)) return;
        var key = new Key(matrix, pulse.startedAt(), pulse.aspect());
        if (!ACTIVE.containsKey(key)) ARRIVALS.putIfAbsent(key, pulse.from());
    }

    public static void update(BlockEntityInfusionMatrix matrix, long startedAt, InfusionCraftJob job, boolean pulling) {
        if (!nearby(matrix) || !(matrix.getLevel() instanceof ClientLevel level)) return;
        var costs = job.cost().entries();
        Vec3 item = null;
        for (int i = 0; i < costs.size(); i++) {
            var cost = costs.get(i);
            var key = new Key(matrix, startedAt, cost.aspect());
            var flow = ACTIVE.get(key);
            if (flow == null) {
                Vec3 from = ARRIVALS.remove(key);
                if (from == null && (pulling || job.essentia().isEmpty()
                        || job.essentia().amountOf(cost.aspect()) >= cost.amount())) continue;
                flow = new MatrixEssentiaFlow(level, key, from, i, costs.size());
                ACTIVE.put(key, flow);
            }
            if (pulling && flow.destination == null) {
                if (item == null) item = itemCenter(matrix, job);
                flow.gather(item, costs.size(), job.ingredients().size());
            }
        }
    }

    private static Vec3 itemCenter(BlockEntityInfusionMatrix matrix, InfusionCraftJob job) {
        var pos = matrix.getBlockPos().below(2);
        var pedestal = matrix.getLevel().getBlockState(pos);
        double height = pedestal.is(TTBlocks.PEDESTAL_ANCIENT.get()) || pedestal.is(TTBlocks.PEDESTAL_ELDRITCH.get())
                ? 0.75 : 1;
        var bounds = LegacyItemLift.modelBounds(job.catalyst(), ItemDisplayContext.GROUND);
        double halfHeight = bounds == null ? 0.25 : bounds.sizeY() / 2;
        return Vec3.atBottomCenterOf(pos).add(0, height + (halfHeight + 1.0 / 16) * 1.25, 0);
    }

    private static boolean nearby(BlockEntityInfusionMatrix matrix) {
        return matrix.getBlockPos().closerToCenterThan(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), 64);
    }

    private static boolean expired(Key key) {
        var matrix = key.matrix();
        return matrix.isRemoved() || matrix.getLevel() != Minecraft.getInstance().level || !matrix.isActive()
                || !matrix.isCrafting() || !nearby(matrix) || !matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get())
                || ((MatrixCraftTimeAccessor) (Object) matrix).arcaneTerminus$craftStartedAt() != key.startedAt();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        ARRIVALS.keySet().removeIf(MatrixEssentiaFlow::expired);
        boolean paused = Minecraft.getInstance().isPaused();
        ACTIVE.entrySet().removeIf(active -> expired(active.getKey()) || (!paused && active.getValue().advance()));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty()) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        if (WorldGlowPass.enqueue(TEXTURE, false,
                (vertices, camera) -> drawAll(camera, new PoseStack(), vertices, partial))) return;
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        var type = TTRenderTypes.translucentTextured(TEXTURE);
        drawAll(event.getCamera(), event.getPoseStack(), buffers.getBuffer(type), partial);
        buffers.endBatch(type);
    }

    private static void drawAll(Camera camera, PoseStack pose, VertexConsumer vertices, float partial) {
        for (var flow : ACTIVE.values()) {
            if (flow.snapshot != null) flow.draw(camera, pose, vertices, partial);
        }
    }

    private void draw(Camera camera, PoseStack pose, VertexConsumer vertices, float partial) {
        Vec3 base = origin.subtract(camera.getPosition());
        float[][] colours = snapshot.colours();
        double[][] points = snapshot.points();
        double[] radii = snapshot.radii();
        if (previousSnapshot != null) {
            for (int i = 0; i < points.length; i++) {
                for (int axis = 0; axis < 3; axis++) {
                    framePoints[i][axis] = Mth.lerp(partial, previousSnapshot.points()[i][axis], points[i][axis]);
                }
                for (int c = 0; c < 4; c++) {
                    frameColours[i][c] = Mth.lerp(partial, previousSnapshot.colours()[i][c], colours[i][c]);
                }
                frameRadii[i] = Mth.lerp(partial, previousSnapshot.radii()[i], radii[i]);
            }
            colours = frameColours;
            points = framePoints;
            radii = frameRadii;
        }
        pose.pushPose();
        try {
            pose.translate(base.x, base.y, base.z);
            TubeMesh.draw(pose, vertices, points, colours, radii,
                    LightTexture.FULL_BRIGHT, snapshot.texSlice(), snapshot.start(), 6);
        } finally {
            pose.popPose();
        }
    }
}
