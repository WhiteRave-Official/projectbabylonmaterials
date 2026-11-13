package com.rave.projectbabylonmaterials.client.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class PBMRenderProfiler {
    private static Capture capture;

    private static final class Material {
        long nanos;
        long flushes;
        long draws;
        long instances;
    }

    private static final class Capture {
        final long started = System.nanoTime();
        final long duration;
        final Map<Object, Boolean> frameMeshes = new IdentityHashMap<>();
        final Map<Object, Boolean> frameMaterials = new IdentityHashMap<>();
        final Map<ResourceLocation, Material> materials = new HashMap<>();
        final int[] queries = new int[8];
        final boolean[] waiting = new boolean[8];
        final boolean gpuSupported;
        int querySlot;
        int activeQuery = -1;
        long frameStart;
        long previousFrame;
        long frames;
        long intervalSamples;
        long intervals;
        long maxInterval;
        long cpuFrame;
        long maxCpuFrame;
        long gpuFrame;
        long maxGpuFrame;
        long gpuSamples;
        long submit;
        long flush;
        long draws;
        long instances;
        long maxBatch;
        long triangles;
        long fallbackVertices;
        long meshSamples;
        long materialSamples;
        long maxMeshes;
        long maxMaterials;
        long uploads;
        long uploadBytes;
        long uploadNanos;
        long bakes;
        long bakeNanos;
        long poseHits;
        long poseMisses;
        long nextReport = started + 5_000_000_000L;

        Capture(int seconds) {
            duration = seconds * 1_000_000_000L;
            var capabilities = GL.getCapabilities();
            gpuSupported = capabilities.OpenGL33 || capabilities.GL_ARB_timer_query;
            if (gpuSupported) {
                for (int i = 0; i < queries.length; i++) queries[i] = GL15.glGenQueries();
            }
        }

        void pollGpu() {
            for (int i = 0; i < queries.length; i++) {
                if (waiting[i] && GL15.glGetQueryObjecti(queries[i], GL15.GL_QUERY_RESULT_AVAILABLE) != 0) {
                    long nanos = GL33.glGetQueryObjectui64(queries[i], GL15.GL_QUERY_RESULT);
                    gpuFrame += nanos;
                    maxGpuFrame = Math.max(maxGpuFrame, nanos);
                    gpuSamples++;
                    waiting[i] = false;
                }
            }
        }

        void startFrame() {
            frameStart = System.nanoTime();
            if (previousFrame != 0) {
                long interval = frameStart - previousFrame;
                intervals += interval;
                maxInterval = Math.max(maxInterval, interval);
                intervalSamples++;
            }
            previousFrame = frameStart;
            frameMeshes.clear();
            frameMaterials.clear();
            if (!gpuSupported) return;
            pollGpu();
            if (!waiting[querySlot] && GL15.glGetQueryi(GL33.GL_TIME_ELAPSED, GL15.GL_CURRENT_QUERY) == 0) {
                GL15.glBeginQuery(GL33.GL_TIME_ELAPSED, queries[querySlot]);
                activeQuery = querySlot;
                querySlot = (querySlot + 1) % queries.length;
            }
        }

        void endFrame() {
            if (frameStart == 0) return;
            if (activeQuery >= 0) {
                GL15.glEndQuery(GL33.GL_TIME_ELAPSED);
                waiting[activeQuery] = true;
                activeQuery = -1;
            }
            long elapsed = System.nanoTime() - frameStart;
            cpuFrame += elapsed;
            maxCpuFrame = Math.max(maxCpuFrame, elapsed);
            frames++;
            meshSamples += frameMeshes.size();
            materialSamples += frameMaterials.size();
            maxMeshes = Math.max(maxMeshes, frameMeshes.size());
            maxMaterials = Math.max(maxMaterials, frameMaterials.size());
            frameStart = 0;
        }

        void close() {
            if (activeQuery >= 0) {
                GL15.glEndQuery(GL33.GL_TIME_ELAPSED);
                activeQuery = -1;
            }
            if (gpuSupported) {
                pollGpu();
                for (int query : queries) GL15.glDeleteQueries(query);
            }
        }

        void report(String reason) {
            double seconds = (System.nanoTime() - started) / 1_000_000_000D;
            double count = Math.max(1, frames);
            ProjectBabylonMaterials.LOGGER.info(String.format(Locale.ROOT,
                    "[PB Render Profile] %s seconds=%.1f frames=%d fps=%.1f frame_interval_ms=%.3f/max=%.3f "
                            + "cpu_frame_ms=%.3f/max=%.3f gpu_frame_ms=%.3f/max=%.3f gpu_samples=%d gpu_supported=%s "
                            + "armor_submit_ms=%.3f armor_flush_ms=%.3f draw_calls/frame=%.2f instances/frame=%.2f "
                            + "instances/draw=%.2f max_batch=%d triangles/frame=%.0f fallback_vertices/frame=%.0f "
                            + "unique_meshes/frame=%.2f/max=%d materials/frame=%.2f/max=%d "
                            + "uploads=%d upload_MiB=%.3f upload_ms=%.3f bakes=%d bake_ms=%.3f pose_hits=%d pose_misses=%d",
                    reason, seconds, frames, frames / Math.max(.001, seconds),
                    intervals / Math.max(1D, intervalSamples) / 1_000_000D, maxInterval / 1_000_000D,
                    cpuFrame / count / 1_000_000D, maxCpuFrame / 1_000_000D,
                    gpuFrame / Math.max(1D, gpuSamples) / 1_000_000D, maxGpuFrame / 1_000_000D,
                    gpuSamples, gpuSupported, submit / count / 1_000_000D, flush / count / 1_000_000D,
                    draws / count, instances / count, instances / Math.max(1D, draws), maxBatch,
                    triangles / count, fallbackVertices / count, meshSamples / count, maxMeshes,
                    materialSamples / count, maxMaterials, uploads, uploadBytes / 1048576D,
                    uploadNanos / 1_000_000D, bakes, bakeNanos / 1_000_000D, poseHits, poseMisses));
            if (!reason.equals("final") && !reason.equals("stopped")) return;
            materials.entrySet().stream().sorted(Comparator.comparingLong(
                    (Map.Entry<ResourceLocation, Material> entry) -> entry.getValue().nanos).reversed()).limit(8)
                    .forEach(entry -> ProjectBabylonMaterials.LOGGER.info(String.format(Locale.ROOT,
                            "[PB Render Profile] material=%s flush_ms/frame=%.3f flushes/frame=%.2f draws/frame=%.2f instances/frame=%.2f",
                            entry.getKey(), entry.getValue().nanos / count / 1_000_000D,
                            entry.getValue().flushes / count, entry.getValue().draws / count, entry.getValue().instances / count)));
        }
    }

    private PBMRenderProfiler() { }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("pba_render_profile")
                .then(Commands.literal("start").executes(context -> start(20))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(5, 60))
                                .executes(context -> start(IntegerArgumentType.getInteger(context, "seconds")))))
                .then(Commands.literal("jfr").executes(context -> start(30, true))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(5, 60))
                                .executes(context -> start(IntegerArgumentType.getInteger(context, "seconds"), true))))
                .then(Commands.literal("stop").executes(context -> { stop("stopped"); return 1; })));
    }

    private static int start(int seconds) {
        return start(seconds, false);
    }

    private static int start(int seconds, boolean jfr) {
        if (capture != null) stop("stopped");
        var minecraft = Minecraft.getInstance();
        if (jfr) {
            var path = PBMJfrRecorder.start(minecraft.gameDirectory.toPath(), seconds, saved -> minecraft.execute(() -> {
                if (minecraft.player != null) minecraft.player.displayClientMessage(
                        Component.literal("JFR saved: " + saved), false);
            }));
            if (path == null) {
                if (minecraft.player != null) minecraft.player.displayClientMessage(
                        Component.literal("Unable to start JFR. Check latest.log [PB JFR]"), false);
                return 0;
            }
        }
        try {
            capture = new Capture(seconds);
        } catch (RuntimeException exception) {
            PBMJfrRecorder.finish();
            throw exception;
        }
        ProjectBabylonMaterials.LOGGER.info("[PB Render Profile] started seconds={} GPU elapsed timer covers the entire render frame including possible gaps/waits, not armor alone or GPU utilization; CPU timings include driver calls; no glFinish",
                seconds);
        ProjectBabylonMaterials.LOGGER.info("[PB Render Profile] settings vsync={} fps_limit={} framebuffer={}x{} render_distance={}",
                minecraft.options.enableVsync().get(), minecraft.options.framerateLimit().get(),
                minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(), minecraft.options.renderDistance().get());
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.displayClientMessage(
                Component.literal("Render profiling: " + seconds + "s. Results: latest.log [PB Render Profile]"), false);
        return 1;
    }

    private static void stop(String reason) {
        Capture current = capture;
        capture = null;
        if (current == null) return;
        current.close();
        PBMJfrRecorder.finish();
        current.report(reason);
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.displayClientMessage(
                Component.literal("Render profiling finished: latest.log [PB Render Profile]"), false);
    }

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        Capture current = capture;
        if (current == null) return;
        if (event.phase == TickEvent.Phase.START) {
            current.startFrame();
        } else {
            current.endFrame();
            long now = System.nanoTime();
            if (now - current.started >= current.duration) stop("final");
            else if (now >= current.nextReport) {
                current.report("progress");
                current.nextReport = now + 5_000_000_000L;
            }
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (RenderSystem.isOnRenderThread()) stop("stopped");
        else RenderSystem.recordRenderCall(() -> stop("stopped"));
    }

    public static long begin() {
        return capture == null ? 0 : System.nanoTime();
    }

    public static void submitted(long started) {
        if (started != 0 && capture != null) capture.submit += System.nanoTime() - started;
    }

    public static void flushed(ResourceLocation texture, long started) {
        if (started == 0 || capture == null) return;
        long elapsed = System.nanoTime() - started;
        capture.flush += elapsed;
        Material material = capture.materials.computeIfAbsent(texture, key -> new Material());
        material.nanos += elapsed;
        material.flushes++;
    }

    public static void batch(ResourceLocation texture, Object mesh, int count, int triangleCount) {
        if (capture == null) return;
        capture.frameMeshes.put(mesh, Boolean.TRUE);
        capture.frameMaterials.put(texture, Boolean.TRUE);
        capture.draws++;
        capture.instances += count;
        capture.maxBatch = Math.max(capture.maxBatch, count);
        capture.triangles += (long) triangleCount * count;
        Material material = capture.materials.computeIfAbsent(texture, key -> new Material());
        material.draws++;
        material.instances += count;
    }

    public static void fallback(int vertices) {
        if (capture != null) capture.fallbackVertices += vertices;
    }

    public static void uploaded(long started, int bytes) {
        if (started == 0 || capture == null) return;
        capture.uploads++;
        capture.uploadBytes += bytes;
        capture.uploadNanos += System.nanoTime() - started;
    }

    public static void baked(long started) {
        if (started == 0 || capture == null) return;
        capture.bakes++;
        capture.bakeNanos += System.nanoTime() - started;
    }

    public static void pose(boolean hit) {
        if (capture == null) return;
        if (hit) capture.poseHits++;
        else capture.poseMisses++;
    }
}
