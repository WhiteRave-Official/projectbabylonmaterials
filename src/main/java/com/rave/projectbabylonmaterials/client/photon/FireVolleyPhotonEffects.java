package com.rave.projectbabylonmaterials.client.photon;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class FireVolleyPhotonEffects {
    private FireVolleyPhotonEffects() { }
    static void form(ClientLevel level, Vec3 center) {
        if (!shouldRenderPointEffect(level, center)) return;
        var effect = new StaticLevelEffect(level);
        int count = photonCount(18);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            Vec3 radial = new Vec3(Math.cos(angle), Math.sin(angle), Math.sin(angle * 2) * .35).normalize();
            Vec3 from = center.add(radial.scale(.55));
            Vec3 tangent = new Vec3(-radial.y, radial.x, 0).scale(.015);
            Vec3 velocity = radial.scale(-.055).add(tangent);
            var emitter = createTrailEmitterNoBloom(fireParticle(i + (int)level.getGameTime()),
                    .3F, 11, (i & 1) == 0 ? 0xFFFFA53D : 0xFFFFD579, velocity.x, velocity.y, velocity.z, (i & 1) == 0 ? 18 : -18);
            emitter.setName("fire_volley_formation");
            emitter.emmit(effect, toVector(from), IDENTITY_ROTATION, UNIT_SCALE);
        }
        smoke(level, center, Vec3.ZERO, 4, .3F, 16);
    }
    static void orbit(Entity entity, Vec3 center, int slot) {
        if (!(entity.level() instanceof ClientLevel level) || (entity.tickCount + slot) % 3 != 0
                || !shouldRenderTransientEffect(entity, entity.tickCount)) return;
        var effect = new StaticLevelEffect(level);
        var emitter = createTrailEmitterNoBloom(fireParticle(entity.tickCount),
                .22F, 10, 0xE8FFAA48, 0, .018, 0, slot % 2 == 0 ? 12 : -12);
        emitter.setName("fire_volley_orbit_embers");
        emitter.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
        if ((entity.tickCount + slot) % 9 == 0) smoke(level, center, Vec3.ZERO, 1, .22F, 12);
    }
    static void launch(ClientLevel level, Vec3 center, Vec3 movement) {
        if (movement.lengthSqr() < .0001 || !shouldRenderPointEffect(level, center)) return;
        Vec3 forward = movement.normalize();
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < .0001) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = right.cross(forward).normalize();
        var effect = new StaticLevelEffect(level);
        int count = photonCount(14);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 velocity = radial.scale(.06).add(forward.scale(.035));
            var emitter = createTrailEmitterNoBloom(fireParticle(i + (int)level.getGameTime()),
                    .3F, 10, (i & 1) == 0 ? 0xFFFF8B31 : 0xFFFFD16C, velocity.x, velocity.y, velocity.z, i % 2 == 0 ? 20 : -20);
            emitter.setName("fire_volley_launch_ring");
            emitter.emmit(effect, toVector(center.add(radial.scale(.12))), IDENTITY_ROTATION, UNIT_SCALE);
        }
        smoke(level, center, forward.scale(-.025), 4, .35F, 16);
    }
    static void flight(Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        if (!(entity.level() instanceof ClientLevel level) || movement.lengthSqr() < .0001 || !shouldRenderTransientEffect(entity, entity.tickCount)) return;
        var effect = new StaticLevelEffect(level);
        int samples = Math.min(useLitePhotonEffects() ? 2 : 4, Math.max(1, (int)Math.ceil(movement.length() / .35)));
        Vec3 velocity = movement.scale(-.025).add(0, .008, 0);
        Vec3 tail = entity.position().add(0, entity.getBbHeight() * .5, 0);
        for (int i = 0; i < samples; i++) {
            var emitter = createTrailEmitterNoBloom(fireParticle(i + entity.tickCount),
                    .35F, 11, (i & 1) == 0 ? 0xE8FF8531 : 0xF8FFC45E, velocity.x, velocity.y, velocity.z, i % 2 == 0 ? 12 : -12);
            emitter.setName("fire_volley_flight_trail");
            emitter.emmit(effect, toVector(tail.subtract(movement.scale(i / (double)samples))), IDENTITY_ROTATION, UNIT_SCALE);
        }
        if (entity.tickCount % 3 == 0) {
            var wake = createTrailEmitterNoBloom(fireParticle(entity.tickCount), .25F, 8, 0xA8FF5D28, velocity.x, velocity.y, velocity.z, 16);
            wake.setName("fire_volley_flame_wake");
            wake.emmit(effect, toVector(tail.subtract(movement.scale(.4))), IDENTITY_ROTATION, UNIT_SCALE);
            smoke(level, tail.subtract(movement.scale(.5)), movement.scale(-.015), 1, .3F, 16);
        }
    }
    static void impact(ClientLevel level, Vec3 center) {
        if (!shouldRenderPointEffect(level, center)) return;
        var effect = new StaticLevelEffect(level);
        int count = photonCount(18);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            double height = (i % 3 - 1) * .025;
            Vec3 velocity = new Vec3(Math.cos(angle) * .065, .02 + height, Math.sin(angle) * .065);
            var emitter = createTrailEmitterNoBloom(fireParticle(i + (int)level.getGameTime()),
                    .35F, 12, (i & 1) == 0 ? 0xFFFF8B31 : 0xFFFFCF70, velocity.x, velocity.y, velocity.z, i % 2 == 0 ? 16 : -16);
            emitter.setName("fire_volley_impact_embers");
            emitter.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
        }
        smoke(level, center, Vec3.ZERO, 6, .4F, 20);
    }
    private static void smoke(ClientLevel level, Vec3 center, Vec3 velocity, int baseCount, float size, int lifetime) {
        var effect = new StaticLevelEffect(level);
        int count = photonCount(baseCount);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            double vx = velocity.x + Math.cos(angle) * .012;
            double vz = velocity.z + Math.sin(angle) * .012;
            var emitter = createTrailEmitterNoBloom(smokeParticle(i + (int)level.getGameTime()),
                    size, lifetime, 0x606B6360, vx, velocity.y + .02, vz, (i & 1) == 0 ? 4 : -4);
            emitter.setName("fire_volley_smoke");
            emitter.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
