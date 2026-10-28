package com.rave.projectbabylonmaterials.client.photon;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class FireStormPhotonEffects {
    private FireStormPhotonEffects() { }
    static void seal(Entity entity, Vec3 center, Vec3 direction, float scale) {
        if (!(entity.level() instanceof ClientLevel level) || scale <= 0 || scale > 1 || !Float.isFinite(scale)
                || entity.tickCount % 3 != 0 || !shouldRenderPointEffect(level, center)) return;
        Vec3 tangent = direction.cross(new Vec3(0, 1, 0));
        if (tangent.lengthSqr() < .001) tangent = new Vec3(1, 0, 0);
        tangent = tangent.normalize();
        Vec3 up = tangent.cross(direction).normalize();
        int count = photonCount(4);
        var effect = new StaticLevelEffect(level);
        for (int i = 0; i < count; i++) {
            double angle = entity.tickCount * .18 + Math.PI * 2 * i / count;
            Vec3 radial = tangent.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 from = center.add(radial.scale(.8 * scale));
            Vec3 velocity = direction.scale(.035).add(radial.scale(-.015));
            var emitter = createTrailEmitterNoBloom((i & 1) == 0 ? fireParticle(i + entity.tickCount) : LIGHT_SMALL_TEXTURE,
                    (i & 1) == 0 ? .18F : .075F, 9, (i & 1) == 0 ? 0xDFFF8428 : 0xFFFFD86B,
                    velocity.x, velocity.y, velocity.z, 12);
            emitter.setName("fire_storm_seal_embers");
            emitter.emmit(effect, toVector(from), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
