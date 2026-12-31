package com.beiwu.arcaneterminus.compat;

import committee.nova.mods.avaritia.Const;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.fml.ModList;

public final class ClaimProtection {
    private static final String FTB_CHUNKS_MOD_ID = "ftbchunks";
    private static final String OPAC_MOD_ID = "openpartiesandclaims";
    private static volatile boolean initialized;
    private static volatile boolean unavailable;
    private static FtbProbe ftb;
    private static OpacProbe opac;

    private ClaimProtection() {}

    public static boolean canBreak(ServerLevel level, BlockPos pos, BlockState state) {
        var actor = FakePlayerFactory.get(level, Const.AVARITIA_FAKE_PLAYER);
        return level.mayInteract(actor, pos)
                && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, actor)).isCanceled()
                && level.getBlockState(pos) == state;
    }

    public static boolean isClaimed(ServerLevel level, ChunkPos chunk) {
        ensureInitialized();
        if (unavailable) return true;
        FtbProbe ftbProbe = ftb;
        if (ftbProbe != null) {
            try {
                if (ftbProbe.isClaimed(level, chunk)) return true;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError t) {
                unavailable = true;
                ArcaneTerminus.LOGGER.warn("Blocking destructive effects after failure of FTB Chunks claim protection", t);
            }
        }
        OpacProbe opacProbe = opac;
        if (opacProbe != null) {
            try {
                if (opacProbe.isClaimed(level, chunk)) return true;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError t) {
                unavailable = true;
                ArcaneTerminus.LOGGER.warn("Blocking destructive effects after failure of Open Parties and Claims protection", t);
            }
        }
        return unavailable;
    }

    private static void ensureInitialized() {
        if (initialized) return;
        synchronized (ClaimProtection.class) {
            if (initialized) return;

            try {
                ModList mods = ModList.get();

                if (mods.isLoaded(FTB_CHUNKS_MOD_ID)) ftb = FtbProbe.tryCreate();
                if (mods.isLoaded(OPAC_MOD_ID)) opac = OpacProbe.tryCreate();
                unavailable = (mods.isLoaded(FTB_CHUNKS_MOD_ID) && ftb == null)
                        || (mods.isLoaded(OPAC_MOD_ID) && opac == null);
            } catch (RuntimeException | LinkageError t) {
                unavailable = true;
                ArcaneTerminus.LOGGER.warn("Unable to initialize claim protection", t);
            } finally {
                initialized = true;
            }
        }
    }

    private static final class FtbProbe {
        private final Method apiMethod;
        private final Method managerLoadedMethod;
        private final Method managerMethod;
        private final Constructor<?> posConstructor;
        private final boolean twoArgPos;
        private final Method getChunkMethod;

        private FtbProbe(Method apiMethod, Method managerLoadedMethod, Method managerMethod,
                         Constructor<?> posConstructor, boolean twoArgPos, Method getChunkMethod) {
            this.apiMethod = apiMethod;
            this.managerLoadedMethod = managerLoadedMethod;
            this.managerMethod = managerMethod;
            this.posConstructor = posConstructor;
            this.twoArgPos = twoArgPos;
            this.getChunkMethod = getChunkMethod;
        }

        static FtbProbe tryCreate() {
            try {
                Class<?> apiClass = Class.forName("dev.ftb.mods.ftbchunks.api.FTBChunksAPI");
                Class<?> dimPosClass = Class.forName("dev.ftb.mods.ftblibrary.math.ChunkDimPos");
                Method apiMethod = apiClass.getMethod("api");
                Class<?> apiType = apiMethod.getReturnType();
                Method managerLoadedMethod = apiType.getMethod("isManagerLoaded");
                Method managerMethod = apiType.getMethod("getManager");
                Class<?> managerType = managerMethod.getReturnType();
                Method getChunkMethod = managerType.getMethod("getChunk", dimPosClass);
                Constructor<?> posConstructor;
                boolean twoArgPos = true;
                try {
                    posConstructor = dimPosClass.getConstructor(ResourceKey.class, ChunkPos.class);
                } catch (NoSuchMethodException e) {
                    posConstructor = dimPosClass.getConstructor(ResourceKey.class, int.class, int.class);
                    twoArgPos = false;
                }
                return new FtbProbe(apiMethod, managerLoadedMethod, managerMethod,
                        posConstructor, twoArgPos, getChunkMethod);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError t) {
                ArcaneTerminus.LOGGER.warn("FTB Chunks claim protection unavailable", t);
                return null;
            }
        }

        boolean isClaimed(ServerLevel level, ChunkPos chunk) throws ReflectiveOperationException {
            Object api = apiMethod.invoke(null);
            if (api == null || !(Boolean) managerLoadedMethod.invoke(api)) return true;
            Object manager = managerMethod.invoke(api);
            if (manager == null) return true;
            Object dimPos = twoArgPos
                    ? posConstructor.newInstance(level.dimension(), chunk)
                    : posConstructor.newInstance(level.dimension(), chunk.x, chunk.z);
            return getChunkMethod.invoke(manager, dimPos) != null;
        }
    }

    private static final class OpacProbe {
        private final Method getApiMethod;
        private final Method managerMethod;
        private final Method getClaimMethod;

        private OpacProbe(Method getApiMethod, Method managerMethod, Method getClaimMethod) {
            this.getApiMethod = getApiMethod;
            this.managerMethod = managerMethod;
            this.getClaimMethod = getClaimMethod;
        }

        static OpacProbe tryCreate() {
            try {
                Class<?> apiClass = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI");
                Method getApiMethod = apiClass.getMethod("get", MinecraftServer.class);
                Method managerMethod = apiClass.getMethod("getServerClaimsManager");
                Class<?> managerType = managerMethod.getReturnType();
                Method getClaimMethod = managerType.getMethod("get", ResourceLocation.class, int.class, int.class);
                return new OpacProbe(getApiMethod, managerMethod, getClaimMethod);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError t) {
                ArcaneTerminus.LOGGER.warn("Open Parties and Claims protection unavailable", t);
                return null;
            }
        }

        boolean isClaimed(ServerLevel level, ChunkPos chunk) throws ReflectiveOperationException {
            Object api = getApiMethod.invoke(null, level.getServer());
            if (api == null) return true;
            Object manager = managerMethod.invoke(api);
            if (manager == null) return true;
            return getClaimMethod.invoke(manager, level.dimension().location(), chunk.x, chunk.z) != null;
        }
    }
}
