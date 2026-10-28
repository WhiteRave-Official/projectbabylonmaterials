package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class FirePuddlePhotonEffects {
    private static final class Puddle {
        final ClientLevel level;
        final Vec3 center;
        final List<ParticleEmitter> emitters = new ArrayList<>();
        long until;
        Puddle(ClientLevel level, Vec3 center) { this.level = level; this.center = center; }
        void close() { emitters.forEach(emitter -> emitter.remove(true)); }
    }
    private static final Map<UUID, Puddle> ACTIVE = new LinkedHashMap<>();
    private FirePuddlePhotonEffects() { }
    static void refresh(ClientLevel level, Vec3 center, float radius, int lifetime) {
        refresh(level, new UUID(Double.doubleToLongBits(center.x) ^ Long.rotateLeft(Double.doubleToLongBits(center.y), 21), Double.doubleToLongBits(center.z)), center, radius, lifetime);
    }
    static void refresh(ClientLevel level, UUID id, Vec3 center, float radius, int lifetime) {
        if (lifetime <= 0) {
            Puddle old = ACTIVE.remove(id);
            if (old != null) old.close();
            return;
        }
        Puddle puddle = ACTIVE.get(id);
        if (puddle != null && (puddle.level != level || !puddle.center.equals(center))) { puddle.close(); ACTIVE.remove(id); puddle = null; }
        if (puddle == null) {
            if (!shouldRenderPointEffect(level, center)) return;
            if (ACTIVE.size() >= 256) {
                var oldest = ACTIVE.entrySet().iterator();
                oldest.next().getValue().close(); oldest.remove();
            }
            puddle = new Puddle(level, center);
            var effect = new StaticLevelEffect(level);
            for (int layer = 0; layer < 4; layer++) {
                int totalCount = photonCount(layer == 0 ? 84 : layer == 1 ? 54 : layer == 2 ? 24 : 18);
                for (int variant = 0; variant < 3; variant++) {
                    int count = paletteCount(totalCount, variant);
                    if (count == 0) continue;
                    int life = layer == 0 ? 16 : layer == 1 ? 22 : layer == 2 ? 18 : 26;
                    var texture = layer == 3 ? smokeParticle(variant * 3) : fireParticle(variant * 3 + layer * 7);
                    float size = layer == 0 ? .38F : layer == 1 ? .46F : layer == 2 ? .24F : .6F;
                    int color = layer == 0 ? 0xFFFFAF45 : layer == 1 ? 0xE8FF6C29 : layer == 2 ? 0xFFFFD986 : 0x686C6460;
                    var emitter = createTrailEmitterNoBloom(texture, size, life, color,
                            0, layer == 0 ? .018 : layer == 1 ? .022 : layer == 2 ? .036 : .023, 0, layer == 2 ? -12 : layer == 3 ? 3 : 10);
                    emitter.setName(layer == 0 ? "school_fire_puddle_edge" : layer == 3 ? "school_fire_puddle_smoke" : "school_fire_puddle_embers");
                    var config = emitter.config;
                    config.setLooping(true);
                    config.setDuration(20);
                    config.setMaxParticles(count);
                    config.emission.getBursts().get(0).setCount(NumberFunction.constant(Math.max(1, count * 3 / 4)));
                    config.emission.setEmissionRate(NumberFunction.constant(count / (float)life));
                    var cone = new Cone();
                    cone.setRadius(layer == 0 ? radius : Math.max(.1F, radius - .2F));
                    cone.setRadiusThickness(layer == 0 ? .02F : 1);
                    cone.setAngle(0); cone.setArc(360);
                    config.shape.setShape(cone);
                    config.setStartSpeed(NumberFunction.constant(0));
                    config.sizeOverLifetime.setEnable(true);
                    var sizeCurve = LightBreachPhotonTimeline.size(2, life - 6, 4, 0);
                    config.sizeOverLifetime.setSize(new NumberFunction3(sizeCurve, sizeCurve, sizeCurve));
                    config.colorOverLifetime.setEnable(true);
                    config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(2, life - 6, 4));
                    emitter.emmit(effect, toVector(center.add(0, .1, 0)), IDENTITY_ROTATION, UNIT_SCALE);
                    puddle.emitters.add(emitter);
                }
            }
            ACTIVE.put(id, puddle);
        }
        puddle.until = Math.max(puddle.until, level.getGameTime() + lifetime);
    }
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        var level = Minecraft.getInstance().level;
        var iterator = ACTIVE.values().iterator();
        while (iterator.hasNext()) {
            Puddle puddle = iterator.next();
            if (puddle.level != level || level == null || level.getGameTime() >= puddle.until) { puddle.close(); iterator.remove(); continue; }
            if (level.getGameTime() % 4 == 0) {
                boolean visible = shouldRenderPointEffect(level, puddle.center);
                puddle.emitters.forEach(emitter -> emitter.setVisible(visible));
            }
        }
    }
    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { ACTIVE.values().forEach(Puddle::close); ACTIVE.clear(); }
}
