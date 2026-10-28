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

final class SchoolIcePhotonEffects {
    private SchoolIcePhotonEffects() { }

    static void spawn(ClientLevel level, int kind, Vec3 center, float radius, int lifetime) {
        if (!shouldRenderPointEffect(level, center)) return;
        if (kind == 5) wave(level, center, radius, lifetime);
        else if (kind == 6) charge(level, center, radius, lifetime);
        else if (kind == 3) zone(level, center, radius, lifetime);
        else burst(level, center, radius, lifetime, kind == 1 || kind == 4);
    }

    private static void wave(ClientLevel level, Vec3 center, float radius, int lifetime) {
        var effect = new StaticLevelEffect(level);
        int count = photonCount(32);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2 / count;
            double speed = radius / lifetime;
            var emitter = createTrailEmitterNoBloom(i % 3 == 0 ? snowflakeParticle(i + (int)level.getGameTime()) : snowParticle(i + (int)level.getGameTime()),
                    i % 3 == 0 ? .13F : .18F, lifetime, 0xD6DDF6FF,
                    Math.cos(angle) * speed, 0, Math.sin(angle) * speed, i % 2 == 0 ? 14 : -14);
            emitter.setName("ice_spear_wave");
            emitter.config.sizeOverLifetime.setEnable(true);
            var size = LightBreachPhotonTimeline.size(1, 1, Math.max(1, lifetime - 3), 0);
            emitter.config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
            emitter.emmit(effect, toVector(center.add(0, .2, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }

    private static void charge(ClientLevel level, Vec3 center, float radius, int lifetime) {
        var effect = new StaticLevelEffect(level);
        int count = photonCount(6);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2 / count;
            double x = Math.cos(angle) * radius, z = Math.sin(angle) * radius;
            var emitter = createTrailEmitterNoBloom(snowflakeParticle(i + (int)level.getGameTime()), .1F, lifetime, 0xFFDFF9FF,
                    -x / lifetime, .005, -z / lifetime, 12);
            emitter.setName("ice_spear_charge");
            emitter.emmit(effect, toVector(center.add(x, 0, z)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }

    private static void burst(ClientLevel level, Vec3 center, float radius, int lifetime, boolean ground) {
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 2; layer++) {
            int totalCount = photonCount(layer == 0 ? 24 : 16);
            for (int variant = 0; variant < 3; variant++) {
                int count = paletteCount(totalCount, variant);
                if (count == 0) continue;
                var emitter = createTrailEmitterNoBloom(layer == 0 ? snowflakeParticle(variant * 3) : snowParticle(variant * 3),
                        layer == 0 ? .13F : .22F, Math.min(lifetime, 18), layer == 0 ? 0xFFE1F7FF : 0xFF89C8EE,
                        0, ground ? .005 : .015, 0, layer == 0 ? 12 : -8);
                emitter.setName("school_ice_burst");
                var config = emitter.config;
                config.setMaxParticles(count);
                config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
                var cone = new Cone();
                cone.setRadius(ground ? radius : .15F);
                cone.setRadiusThickness(ground ? .15F : 1);
                cone.setAngle(ground ? 0 : 85);
                cone.setArc(360);
                config.shape.setShape(cone);
                config.setStartSpeed(NumberFunction.constant(ground ? 0 : radius * 2.2F));
                config.sizeOverLifetime.setEnable(true);
                var size = LightBreachPhotonTimeline.size(2, 1, 10, 0);
                config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
                config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(2, 1, 10));
                emitter.emmit(effect, toVector(center.add(0, .1, 0)), IDENTITY_ROTATION, UNIT_SCALE);
            }
        }
    }

    private static void zone(ClientLevel level, Vec3 center, float radius, int lifetime) {
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 2; layer++) {
            int count = photonCount(layer == 0 ? 48 : 32);
            int particleLifetime = layer == 0 ? 20 : 16;
            var emitter = createTrailEmitterNoBloom(layer == 0 ? snowflakeParticle(layer + (int)level.getGameTime()) : snowParticle(layer + (int)level.getGameTime()),
                    layer == 0 ? .12F : .21F, particleLifetime, layer == 0 ? 0xFFDFF8FF : 0xFF90D4F6,
                    0, .008, 0, layer == 0 ? 8 : -6);
            emitter.setName(layer == 0 ? "school_ice_zone_edge" : "school_ice_zone_snow");
            var config = emitter.config;
            config.setDuration(Math.max(1, lifetime - particleLifetime));
            config.setMaxParticles(count);
            config.emission.getBursts().clear();
            config.emission.setEmissionRate(NumberFunction.constant(count / (float)particleLifetime));
            var cone = new Cone();
            cone.setRadius(radius);
            cone.setRadiusThickness(layer == 0 ? .025F : 1);
            cone.setAngle(0);
            cone.setArc(360);
            config.shape.setShape(cone);
            config.setStartSpeed(NumberFunction.constant(0));
            config.sizeOverLifetime.setEnable(true);
            var size = LightBreachPhotonTimeline.size(3, 1, particleLifetime - 5, 0);
            config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
            config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(3, 1, particleLifetime - 5));
            emitter = mixedEmitter(emitter, layer == 0 ? PhotonTextures::snowflakeParticle : PhotonTextures::snowParticle);
            emitter.emmit(effect, toVector(center.add(0, .1, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
