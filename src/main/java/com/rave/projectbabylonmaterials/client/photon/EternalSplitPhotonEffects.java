package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.VelocityOverLifetimeSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class EternalSplitPhotonEffects {
    private EternalSplitPhotonEffects() { }
    static void spawn(Entity owner, boolean burst) {
        if (!(owner.level() instanceof ClientLevel level) || !shouldRenderTransientEffect(owner, owner.tickCount)) return;
        StaticLevelEffect effect = new StaticLevelEffect(level);
        int count = photonCount(burst ? 24 : 12);
        int lifetime = photonLifetime(burst ? 16 : 18);
        var origin = toVector(owner.position());
        for (int index = 0; index < count; index++) {
            double lane = index / (double) count;
            double height = .15 + lane * (burst ? 1.6 : 2.2);
            double radius = burst ? .7 + lane * 2.1 : 2.8 - lane * .8;
            double angle = (index % 3) * Math.PI * 2 / 3 + height * 1.4 - owner.tickCount * .3;
            double x = Math.cos(angle), z = Math.sin(angle);
            boolean snowflake = (index & 1) == 0;
            var emitter = createTrailEmitterNoBloom(snowflake ? snowflakeParticle(index + owner.tickCount) : snowParticle(index + owner.tickCount),
                    snowflake ? .16F : .11F, lifetime, snowflake ? 0xFFF1FBFF : 0xFFB9E9FF,
                    0, burst ? .07 : .045, 0, snowflake ? 12 : -8, (float) Math.toDegrees(angle));
            emitter.config.shape.setPosition(new NumberFunction3(x * radius, height, z * radius));
            emitter.config.velocityOverLifetime.setOrbitalMode(VelocityOverLifetimeSetting.OrbitalMode.AngularVelocity);
            emitter.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, burst ? 8 : 6, 0));
            emitter.emmit(effect, origin, IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
