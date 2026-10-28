package com.rave.projectbabylonmaterials.client.photon;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class IceSpearPhotonEffects {
    private IceSpearPhotonEffects() { }

    static void launch(ClientLevel level, Vec3 center, Vec3 movement) {
        if (!shouldRenderPointEffect(level, center) || movement.lengthSqr() < .0001) return;
        var effect = new StaticLevelEffect(level);
        Vec3 forward = movement.normalize();
        Vec3 right = horizontalRight(forward), up = verticalAxis(forward, right);
        Vec3 origin = center.add(forward.scale(.8));
        int count = photonCount(24);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2 / count;
            Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 velocity = radial.scale(.075).add(forward.scale(.025));
            var emitter = createTrailEmitterNoBloom(i % 4 == 0 ? snowflakeParticle(i + (int)level.getGameTime()) : snowParticle(i + (int)level.getGameTime()),
                    i % 4 == 0 ? .11F : .16F, 12, 0xE0DBF7FF,
                    velocity.x, velocity.y, velocity.z, i % 2 == 0 ? 16 : -16);
            emitter.setName("ice_spear_air_ring");
            emitter.emmit(effect, toVector(origin.add(radial.scale(.16))), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }

    static void flight(Entity entity, Vec3 movement) {
        if (!(entity.level() instanceof ClientLevel level) || movement.lengthSqr() < .0001
                || !shouldRenderTransientEffect(entity, entity.tickCount)) return;
        var effect = new StaticLevelEffect(level);
        Vec3 forward = movement.normalize();
        Vec3 right = horizontalRight(forward), up = verticalAxis(forward, right);
        Vec3 tail = entity.position().subtract(forward.scale(1.1));
        int samples = Math.max(1, Math.min(4, (int)Math.ceil(movement.length() / .4)));
        for (int i = 0; i < samples; i++) {
            Vec3 point = tail.subtract(movement.scale(i / (double)samples));
            var emitter = createTrailEmitterNoBloom(snowParticle(i + entity.tickCount), .14F, 8, 0xDCB9EFFF, 0, .002, 0, 8);
            emitter.setName("ice_spear_trail");
            emitter.emmit(effect, toVector(point), IDENTITY_ROTATION, UNIT_SCALE);
        }
        for (int side = -1; side <= 1; side += 2) {
            double angle = entity.tickCount * .5;
            Vec3 offset = right.scale(Math.cos(angle) * .14 * side).add(up.scale(Math.sin(angle) * .14 * side));
            Vec3 velocity = offset.scale(.06).subtract(forward.scale(.015));
            var emitter = createTrailEmitterNoBloom(snowflakeParticle(side + entity.tickCount), .1F, 12, 0xFFE4FAFF,
                    velocity.x, velocity.y, velocity.z, side * 18);
            emitter.setName("ice_spear_frost_ribbon");
            emitter.emmit(effect, toVector(tail.add(offset)), IDENTITY_ROTATION, UNIT_SCALE);
        }
        if (entity.tickCount % 2 == 0) {
            Vec3 velocity = forward.scale(-.015);
            var mist = createTrailEmitterNoBloom(smokeParticle(entity.tickCount), .23F, 14, 0x508DC5E6,
                    velocity.x, velocity.y + .008, velocity.z, 5);
            mist.setName("ice_spear_cold_wake");
            mist.emmit(effect, toVector(tail), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
