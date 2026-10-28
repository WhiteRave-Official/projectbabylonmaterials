package com.rave.projectbabylonmaterials.client.photon;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class HeavyStepPhotonEffects {
    private HeavyStepPhotonEffects() { }

    static void spawn(Entity owner) {
        if (!(owner.level() instanceof ClientLevel level) || !shouldRenderTransientEffect(owner, owner.tickCount)) return;
        StaticLevelEffect effect = new StaticLevelEffect(level);
        int count = photonCount(32);
        var origin = toVector(owner.position().add(0, .08, 0));
        for (int index = 0; index < count; index++) {
            double angle = index * Math.PI * 2 / count;
            createTrailEmitterNoBloom(LIGHT_SMALL_TEXTURE, .12F, 10, 0xFFD8B978,
                    Math.cos(angle) * .25, 0, Math.sin(angle) * .25, 0)
                    .emmit(effect, origin, IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
