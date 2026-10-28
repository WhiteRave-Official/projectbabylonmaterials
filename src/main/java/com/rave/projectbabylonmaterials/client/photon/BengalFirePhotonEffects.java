package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class BengalFirePhotonEffects {
    private BengalFirePhotonEffects() { }
    static void flight(Entity entity, float scale) {
        if (!(entity.level() instanceof ClientLevel level) || !Float.isFinite(scale) || scale <= 0 || scale > 1
                || !shouldRenderTransientEffect(entity, entity.tickCount) || entity.tickCount % 2 != 0) return;
        var effect = new StaticLevelEffect(level);
        Vec3 movement = entity.getDeltaMovement();
        for (int layer = 0; layer < 2; layer++) {
            Vec3 velocity = movement.scale(-.04).add(0, .012, 0);
            var emitter = createTrailEmitterNoBloom(layer == 0 ? fireParticle(layer + entity.tickCount) : LIGHT_SMALL_TEXTURE,
                    scale * (layer == 0 ? .4F : .12F), layer == 0 ? 10 : 14,
                    layer == 0 ? 0xE0FF862E : 0xFFFFD76A, velocity.x, velocity.y, velocity.z, layer == 0 ? 12 : -10);
            emitter.setName("bengal_fire_trail");
            emitter.emmit(effect, toVector(entity.position().subtract(movement.scale(.25)).add(0, entity.getBbHeight() * .5, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
    static void impact(ClientLevel level, Vec3 center, float radius) {
        if (!shouldRenderPointEffect(level, center)) return;
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 2; layer++) {
            int totalCount = photonCount(Math.max(5, Math.min(16, (int)(radius * 5))));
            for (int variant = 0; variant < (layer == 1 ? 1 : 3); variant++) {
                int count = layer == 1 ? totalCount : paletteCount(totalCount, variant);
                if (count == 0) continue;
                var emitter = createTrailEmitterNoBloom(layer == 0 ? fireParticle(variant * 3) : LIGHT_SMALL_TEXTURE,
                        layer == 0 ? .3F : .1F, layer == 0 ? 10 : 14,
                        layer == 0 ? 0xFFFF7528 : 0xFFFFD56A, 0, .012, 0, layer == 0 ? 16 : -16);
                emitter.setName("bengal_fire_explosion");
                emitter.config.setMaxParticles(count);
                emitter.config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
                var shape = new Cone();
                shape.setRadius(.08F);
                shape.setAngle(85);
                shape.setArc(360);
                emitter.config.shape.setShape(shape);
                emitter.config.setStartSpeed(NumberFunction.constant(radius * 4));
                emitter.emmit(effect, toVector(center), IDENTITY_ROTATION, UNIT_SCALE);
            }
        }
    }
}
