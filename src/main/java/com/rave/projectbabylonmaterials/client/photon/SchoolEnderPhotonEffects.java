package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class SchoolEnderPhotonEffects {
    private SchoolEnderPhotonEffects() { }
    static void spawn(ClientLevel level, Vec3 center, Vec3 endpoint, int kind, float radius, int lifetime) {
        if (lifetime <= 0 || !shouldRenderPointEffect(level, center)) return;
        boolean line = kind == 1;
        boolean burst = kind == 0 || kind == 3;
        int life = Math.max(4, Math.min(30, lifetime));
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 3; layer++) {
            int count = photonCount(line ? 20 : burst ? 36 : 24);
            var emitter = createTrailEmitterNoBloom(layer == 0 ? SMOKE_SMALL_TEXTURE : layer == 1 ? LIGHT_SMALL_TEXTURE : DIAMOND_SMALL_TEXTURE,
                    layer == 0 ? .14F : layer == 1 ? .07F : .09F, life,
                    layer == 0 ? 0xFF623B91 : layer == 1 ? 0xFFD6ADFF : 0xFF9E5FE8, 0, burst ? .045 : .02, 0, layer == 1 ? 15 : -10);
            emitter.setName("school_ender_" + kind + "_" + layer);
            emitter.config.setMaxParticles(count);
            emitter.config.setDuration(1);
            emitter.config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
            final int phase = layer;
            var shape = new Cone() {
                private int sample;
                @Override public void nextPosVel(com.lowdragmc.photon.client.gameobject.particle.TileParticle particle,
                        com.lowdragmc.photon.client.gameobject.emitter.IParticleEmitter source, org.joml.Vector3f position,
                        org.joml.Vector3f rotation, org.joml.Vector3f scale) {
                    super.nextPosVel(particle, source, position, rotation, scale);
                    if (line) {
                        double progress = sample++ / (double)Math.max(1, count - 1), angle = progress * Math.PI * 12;
                        Vec3 offset = endpoint.subtract(center).scale(progress);
                        particle.setLocalPos((float)(offset.x + Math.cos(angle) * .08), (float)(offset.y + Math.sin(angle) * .08), (float)offset.z, true);
                    } else if (kind == 2) {
                        double angle = sample++ * Math.PI * 2 / Math.max(1, count), r = phase == 0 ? radius : radius * .65;
                        particle.setLocalPos((float)(Math.cos(angle) * r), phase * .35F, (float)(Math.sin(angle) * r), true);
                    }
                }
            };
            shape.setRadius(burst ? .12F : radius); shape.setRadiusThickness(.04F); shape.setAngle(burst ? 85 : 0); shape.setArc(360);
            emitter.config.shape.setShape(shape);
            emitter.config.setStartSpeed(NumberFunction.constant(burst ? radius * 1.5 : 0));
            var size = LightBreachPhotonTimeline.size(3, Math.max(0, life - 9), 6, 0);
            emitter.config.sizeOverLifetime.setEnable(true);
            emitter.config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
            emitter.config.colorOverLifetime.setEnable(true);
            emitter.config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(3, Math.max(0, life - 9), 6));
            emitter.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
