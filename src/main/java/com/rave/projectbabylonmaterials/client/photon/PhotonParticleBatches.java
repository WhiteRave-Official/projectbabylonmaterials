package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.fx.IEffect;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class PhotonParticleBatches {
    private static ClientLevel level;
    private static Batch batch;
    private static final Map<BlockPos, Integer> LIGHT = new HashMap<>();
    private static long lightTick = Long.MIN_VALUE;

    private PhotonParticleBatches() { }

    static boolean add(PhotonSharedEmitter source, IEffect effect, Vector3f position,
                       Quaternionf rotation, Vector3f scale) {
        if (!(effect.getLevel() instanceof ClientLevel clientLevel)
                || clientLevel != Minecraft.getInstance().level) return false;
        changeLevel(clientLevel);
        if (batch == null || !batch.isAlive()) {
            batch = new Batch();
            batch.emmit(new PhotonMath.StaticLevelEffect(clientLevel));
        }
        if (batch.pending.size() + batch.getParticleAmount() >= 16384) return false;
        source.setEffect(effect);
        if (position != null) source.updatePos(position);
        if (rotation != null) source.updateRotation(rotation);
        if (scale != null) source.updateScale(scale);
        source.setLevel(clientLevel);
        source.markBatched();
        batch.pending.add(source);
        return true;
    }

    static int light(Level world, BlockPos position) {
        if (!(world instanceof ClientLevel clientLevel)) return 0;
        changeLevel(clientLevel);
        long tick = world.getGameTime();
        if (tick != lightTick) {
            LIGHT.clear();
            lightTick = tick;
        }
        Integer cached = LIGHT.get(position);
        if (cached != null) return cached;
        int value = world.hasChunkAt(position) ? LevelRenderer.getLightColor(world, position) : 0;
        if (LIGHT.size() < 4096) LIGHT.put(position.immutable(), value);
        return value;
    }

    private static void changeLevel(ClientLevel current) {
        if (level == current) return;
        if (batch != null) batch.remove(true);
        batch = null;
        level = current;
        LIGHT.clear();
        lightTick = Long.MIN_VALUE;
        PhotonRenderPolicy.clearVisibilityCache();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) changeLevel(Minecraft.getInstance().level);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        changeLevel(null);
        PhotonBatchRenderTypes.clear();
    }

    private static final class Batch extends ParticleEmitter {
        private final ArrayDeque<PhotonSharedEmitter> pending = new ArrayDeque<>();

        @Override
        public String name() {
            return "particle";
        }

        private Batch() {
            config.setDuration(1);
            config.setLooping(false);
            config.setMaxParticles(0);
            config.emission.getBursts().clear();
            config.emission.setEmissionRate(com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction.constant(0));
        }

        @Override
        public void update() {
            while (!pending.isEmpty()) {
                var source = pending.removeFirst();
                var particle = source.createBatchedParticle();
                if (particle != null) emitParticle(particle);
            }
            super.update();
        }

        @Override
        public boolean isAlive() {
            return !pending.isEmpty() || super.isAlive();
        }

        @Override
        public void remove(boolean force) {
            if (force) {
                for (var source : pending) source.remove(true);
                for (var queue : getParticles().values()) {
                    for (var particle : queue) {
                        if (particle instanceof com.lowdragmc.photon.client.gameobject.particle.TileParticle tile) tile.setRemoved(true);
                    }
                }
                for (var particle : waitToAdded) {
                    if (particle instanceof com.lowdragmc.photon.client.gameobject.particle.TileParticle tile) tile.setRemoved(true);
                }
            }
            super.remove(force);
            if (force) {
                pending.clear();
                waitToAdded.clear();
            }
        }
    }
}
