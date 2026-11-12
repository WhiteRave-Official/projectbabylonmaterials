package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class SchoolHolyPhotonEffects {
    private SchoolHolyPhotonEffects() { }
    static void fairyTrail(Entity entity, Vec3 from, Vec3 to) {
        if (!(entity.level() instanceof ClientLevel level) || entity.isRemoved() || !shouldRenderPointEffect(level, to)) return;
        double distance = from.distanceToSqr(to);
        if (!Double.isFinite(distance) || distance < .0001 || distance > 16) return;
        Vec3 movement = to.subtract(from);
        double horizontal = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
        var rotation = new org.joml.Quaternionf().rotateY((float)-Math.atan2(movement.z, movement.x));
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 2; layer++) {
            var emitter = createTrailEmitterNoBloom(layer == 0 ? HOLY_SMALL_TEXTURE : LIGHT_SMALL_TEXTURE,
                    layer == 0 ? .04F : .025F, 8, layer == 0 ? 0xFFFFE5A5 : 0xFFFFF7DA, 0, .004, 0, 8);
            emitter.setName("school_holy_fairy_trail");
            int count = photonCount(1);
            emitter.config.setMaxParticles(count);
            emitter.config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
            var shape = new Box();
            emitter.config.shape.setShape(shape);
            emitter.config.shape.setScale(new NumberFunction3(Math.max(.02, horizontal), .025, .025));
            emitter.config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(1, 3, 4));
            emitter.emmit(effect, toVector(from.lerp(to, .5)), rotation, UNIT_SCALE);
        }
    }
    static void spawn(Entity entity, int kind, float radius, int lifetime) {
        if (!(entity.level() instanceof ClientLevel level) || entity.isRemoved() || lifetime <= 0 || !shouldRenderPointEffect(level, entity.position())) return;
        Vec3 center = entity.position();
        var effect = new StaticLevelEffect(level);
        boolean burst = kind == 2 || kind == 3;
        int life = kind == 0 ? 20 : Math.max(4, Math.min(lifetime, burst ? 24 : 16));
        for (int layer = 0; layer < 3; layer++) {
            ResourceLocation texture = layer == 0 ? HOLY_MEDIUM_TEXTURE : layer == 1 ? HEAL_SMALL_TEXTURE : LIGHT_SMALL_TEXTURE;
            int color = layer == 0 ? 0xFFFFDC78 : layer == 1 ? 0xFFFFF4C2 : 0xFFFFFFFF;
            int count = photonCount(kind == 0 ? layer == 0 ? 24 : 12 : kind == 4 ? 5 : burst ? layer == 0 ? 56 : 36 : layer == 0 ? 32 : 16);
            float size = kind == 4 ? .065F : layer == 0 ? .16F : layer == 1 ? .1F : .055F;
            var emitter = createTrailEmitterNoBloom(texture, size, life, color, 0, kind == 4 ? .018 : layer == 0 ? .015 : .06, 0, layer == 1 ? -25 : 18);
            emitter.setName("school_holy_" + kind + "_" + layer);
            var config = emitter.config;
            config.setMaxParticles(count); config.setDuration(1);
            config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
            var shape = new Cone();
            shape.setRadius(burst ? .15F : kind == 4 ? .12F : layer == 0 ? radius : Math.max(.1F, radius - .25F));
            shape.setRadiusThickness(layer == 0 ? .02F : 1);
            shape.setAngle(burst ? 85 : 0); shape.setArc(360);
            config.shape.setShape(shape);
            config.setStartSpeed(NumberFunction.constant(burst ? radius * 1.2 : 0));
            int fadeIn = kind == 0 ? 6 : 2, fadeOut = kind == 0 ? 8 : 4;
            var sizeCurve = LightBreachPhotonTimeline.size(fadeIn, Math.max(0, life - fadeIn - fadeOut), fadeOut, 0);
            config.sizeOverLifetime.setEnable(true); config.sizeOverLifetime.setSize(new NumberFunction3(sizeCurve, sizeCurve, sizeCurve));
            config.colorOverLifetime.setEnable(true); config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(fadeIn, Math.max(0, life - fadeIn - fadeOut), fadeOut));
            emitter.emmit(effect, toVector(center.add(0, .08, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
        if (kind == 1 || kind == 2 || kind == 5) {
            int pillars = kind == 5 ? 4 : 8;
            for (int i = 0; i < pillars; i++) {
                double angle = i * Math.PI * 2 / pillars;
                Vec3 base = center.add(Math.cos(angle) * radius, .1, Math.sin(angle) * radius);
                int count = photonCount(kind == 5 ? 12 : 22);
                var emitter = createTrailEmitterNoBloom(LIGHT_SMALL_TEXTURE, .075F, life, 0xFFFFE7A0, 0, .16, 0, 0);
                emitter.setName("school_holy_temple_pillar");
                emitter.config.setMaxParticles(count);
                emitter.config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
                var shape = new Cone(); shape.setRadius(.12F); shape.setAngle(0); shape.setArc(360);
                emitter.config.shape.setShape(shape);
                emitter.emmit(effect, toVector(base), IDENTITY_ROTATION, UNIT_SCALE);
            }
            int points = photonCount(kind == 5 ? 20 : 48);
            var arch = createTrailEmitterNoBloom(HOLY_SMALL_TEXTURE, .085F, life, 0xFFFFEAB5, 0, .015, 0, 10);
            arch.setName("school_holy_temple_arch");
            arch.config.setMaxParticles(points);
            arch.config.emission.getBursts().get(0).setCount(NumberFunction.constant(points));
            arch.config.shape.setShape(new Cone() {
                private int sample;
                @Override public void nextPosVel(com.lowdragmc.photon.client.gameobject.particle.TileParticle particle,
                        com.lowdragmc.photon.client.gameobject.emitter.IParticleEmitter emitter, org.joml.Vector3f position,
                        org.joml.Vector3f rotation, org.joml.Vector3f scale) {
                    super.nextPosVel(particle, emitter, position, rotation, scale);
                    double angle = sample++ * Math.PI * 2 / Math.max(1, points);
                    double height = Math.sin(angle * 4 + entity.tickCount * .08) * .7 + 2;
                    particle.setLocalPos((float)(Math.cos(angle) * radius), (float)height, (float)(Math.sin(angle) * radius), true);
                }
            });
            arch.config.colorOverLifetime.setEnable(true);
            arch.config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(2, Math.max(0, life - 6), 4));
            arch.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
