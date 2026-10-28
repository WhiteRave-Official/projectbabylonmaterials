package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class SchoolFirePhotonEffects {
    private SchoolFirePhotonEffects() { }

    static void spawn(ClientLevel level, int kind, Vec3 from, Vec3 to, float radius, int lifetime) {
        if (!shouldRenderPointEffect(level, from)) return;
        if (kind == 0) burst(level, from, radius);
        else if (kind == 1) area(level, from, radius, lifetime);
        else if (kind == 2) spark(level, from, to, lifetime);
        else if (kind == 3) trail(level, from, to, lifetime);
        else if (kind == 4) BengalFirePhotonEffects.impact(level, from, radius);
        else if (kind == 5) FirePuddlePhotonEffects.refresh(level, from, radius, lifetime);
        else if (kind == 6) FireVolleyPhotonEffects.form(level, from);
        else if (kind == 7) FireVolleyPhotonEffects.launch(level, from, to.subtract(from));
        else if (kind == 8) FireVolleyPhotonEffects.impact(level, from);
    }

    private static void burst(ClientLevel level, Vec3 center, float radius) {
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 3; layer++) {
            int totalCount = photonCount(layer == 2 ? 12 : 22);
            for (int variant = 0; variant < (layer == 2 ? 1 : 3); variant++) {
                int count = layer == 2 ? totalCount : paletteCount(totalCount, variant);
                if (count == 0) continue;
                var emitter = createTrailEmitterNoBloom(layer == 2 ? LIGHT_SMALL_TEXTURE : fireParticle(variant * 3 + layer * 7),
                        layer == 2 ? .12F : .32F, layer == 2 ? 16 : 12, layer == 0 ? 0xFFFFCC64 : layer == 1 ? 0xFFFF6329 : 0xFFFFE8AE,
                        0, .018, 0, layer == 1 ? -20 : 16);
                emitter.setName("school_fire_burst");
                var config = emitter.config;
                config.setMaxParticles(count);
                config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
                var cone = new Cone();
                cone.setRadius(.15F);
                cone.setAngle(layer == 2 ? 70 : 85);
                cone.setArc(360);
                config.shape.setShape(cone);
                config.setStartSpeed(NumberFunction.constant(radius * (layer == 2 ? 5 : 4)));
                config.sizeOverLifetime.setEnable(true);
                var size = LightBreachPhotonTimeline.size(2, 4, 6, .1F);
                config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
                emitter.emmit(effect, toVector(center.add(0, .1, 0)), IDENTITY_ROTATION, UNIT_SCALE);
            }
        }
    }

    private static void area(ClientLevel level, Vec3 center, float radius, int lifetime) {
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 3; layer++) {
            int count = photonCount(Math.max(4, Math.min(18, (int)(radius * radius * 10))));
            int particleLifetime = Math.min(lifetime, 8 + layer * 2);
            var emitter = createTrailEmitterNoBloom(layer == 0 ? fireParticle(layer + (int)level.getGameTime()) : layer == 1 ? fireParticle(layer + (int)level.getGameTime()) : LIGHT_SMALL_TEXTURE,
                    layer == 2 ? .08F : layer == 0 ? .3F : .23F, particleLifetime,
                    layer == 0 ? 0xFFFFB742 : layer == 1 ? 0xFFFF5828 : 0xFFFFDE90, 0, layer == 2 ? .025 : .018, 0,
                    layer == 1 ? -12 : 10);
            emitter.setName("school_fire_ground");
            var config = emitter.config;
            config.setDuration(Math.max(1, lifetime - particleLifetime));
            config.setMaxParticles(count);
            config.emission.getBursts().clear();
            config.emission.setEmissionRate(NumberFunction.constant(count / (float)particleLifetime));
            config.shape.setShape(new Box());
            config.shape.setScale(new NumberFunction3(radius * 1.4, .05, radius * 1.4));
            config.sizeOverLifetime.setEnable(true);
            var size = LightBreachPhotonTimeline.size(2, 1, particleLifetime - 3, 0);
            config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
            config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(2, 1, particleLifetime - 3));
            if (layer < 2) emitter = mixedEmitter(emitter, PhotonTextures::fireParticle);
            emitter.emmit(effect, toVector(center.add(0, .09 + layer * .04, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }

    private static void trail(ClientLevel level, Vec3 from, Vec3 to, int lifetime) {
        if (from.distanceToSqr(to) > 64) return;
        int segments = 1 + (int)(from.distanceTo(to) / 4);
        for (int i = 0; i < segments; i++) {
            ManaStepPhotonEffects.spawn(level, from.lerp(to, i / (double)segments), from.lerp(to, (i + 1) / (double)segments),
                    fireParticle(i + (int)level.getGameTime()), fireParticle(i + (int)level.getGameTime() + 3), LIGHT_SMALL_TEXTURE, 0xFFFFB742, 0xFFFF5828, 0xFFFFDE90, lifetime);
        }
    }

    private static void spark(ClientLevel level, Vec3 from, Vec3 to, int lifetime) {
        var effect = new StaticLevelEffect(level);
        Vec3 movement = to.subtract(from);
        var rotation = new Quaternionf().rotateY((float)-Math.atan2(movement.z, movement.x));
        for (int layer = 0; layer < 2; layer++) {
            var emitter = createTrailEmitterNoBloom(layer == 0 ? fireParticle(layer + (int)level.getGameTime()) : LIGHT_SMALL_TEXTURE,
                    layer == 0 ? .2F : .09F, lifetime, layer == 0 ? 0xFFFF882E : 0xFFFFE2A0, 0, .005, 0, 12);
            emitter.setName("school_fire_spark");
            emitter.config.shape.setShape(new Box());
            emitter.config.shape.setScale(new NumberFunction3(Math.max(.03, movement.horizontalDistance()), .06, .06));
            emitter.emmit(effect, toVector(from.lerp(to, .5)), rotation, UNIT_SCALE);
        }
    }
}
