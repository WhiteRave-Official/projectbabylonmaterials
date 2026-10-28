package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.VelocityOverLifetimeSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class ManaStepPhotonEffects {
    private ManaStepPhotonEffects() { }

    static void spawn(ClientLevel level, Vec3 from, Vec3 to) {
        spawn(level, from, to, LIGHT_BIG_TEXTURE, LIGHT_BIG_TEXTURE, PHANTOM_TEXTURE, 0xFF428CFF, 0xFF72B6FF, 0xFF438FFF);
    }

    static void spawn(ClientLevel level, Vec3 from, Vec3 to, ResourceLocation baseTexture, ResourceLocation glowTexture, ResourceLocation wispTexture,
                      int baseColor, int glowColor, int wispColor) {
        spawn(level, from, to, baseTexture, glowTexture, wispTexture, baseColor, glowColor, wispColor, 60, false);
    }

    static void spawn(ClientLevel level, Vec3 from, Vec3 to, ResourceLocation baseTexture, ResourceLocation glowTexture, ResourceLocation wispTexture,
                      int baseColor, int glowColor, int wispColor, int lifetime) {
        spawn(level, from, to, baseTexture, glowTexture, wispTexture, baseColor, glowColor, wispColor, lifetime, true);
    }

    private static void spawn(ClientLevel level, Vec3 from, Vec3 to, ResourceLocation baseTexture, ResourceLocation glowTexture, ResourceLocation wispTexture,
                              int baseColor, int glowColor, int wispColor, int lifetime, boolean sustained) {
        if (!shouldRenderPointEffect(level, to) || from.distanceToSqr(to) > 16) return;
        var effect = new StaticLevelEffect(level);
        Vec3 movement = to.subtract(from);
        double length = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
        var rotation = new Quaternionf().rotateY((float)-Math.atan2(movement.z, movement.x));
        for (int layer = 0; layer < 3; layer++) {
            int count = photonCount(layer == 2 ? 4 : 6);
            int particleLifetime = sustained ? Math.min(12, Math.max(1, lifetime)) : 60;
            float size = layer == 0 ? .22F : layer == 1 ? .30F : .24F;
            int color = layer == 0 ? baseColor : layer == 1 ? glowColor : wispColor;
            var emitter = createTrailEmitterNoBloom(layer == 0 ? baseTexture : layer == 1 ? glowTexture : wispTexture,
                    size, particleLifetime, color, 0, layer == 0 ? .003 : layer == 1 ? .016 : .01, 0, layer == 2 ? -12 : 10);
            emitter.setName("mana_step_trail");
            var config = emitter.config;
            config.setMaxParticles(count);
            config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
            if (sustained) {
                config.setDuration(Math.max(1, lifetime - particleLifetime));
                config.emission.getBursts().get(0).setCount(NumberFunction.constant(Math.max(1, count / 2)));
                config.emission.setEmissionRate(NumberFunction.constant(count / (float)particleLifetime));
            }
            config.shape.setShape(new Box());
            config.shape.setScale(new NumberFunction3(Math.max(.2, length), .08, layer == 0 ? .5 : .35));
            config.velocityOverLifetime.setOrbitalMode(VelocityOverLifetimeSetting.OrbitalMode.AngularVelocity);
            config.velocityOverLifetime.setOrbital(new NumberFunction3(0, layer == 2 ? -1 : layer == 1 ? 1.4 : .8, 0));
            config.sizeOverLifetime.setEnable(true);
            int fade = Math.min(2, particleLifetime / 3);
            var sizeCurve = sustained ? LightBreachPhotonTimeline.size(fade, particleLifetime - fade * 2, fade, .15F)
                    : LightBreachPhotonTimeline.size(6, 34, 20, .15F);
            config.sizeOverLifetime.setSize(new NumberFunction3(
                    sizeCurve, sizeCurve, sizeCurve));
            config.colorOverLifetime.setColor(sustained ? LightBreachPhotonTimeline.opacity(fade, particleLifetime - fade * 2, fade)
                    : LightBreachPhotonTimeline.opacity(4, 36, 20));
            config.lights.setEnable(true);
            config.lights.setSkyLight(NumberFunction.constant(15));
            config.lights.setBlockLight(NumberFunction.constant(15));
            Vec3 center = from.lerp(to, .5).add(0, .2 + layer * .1, 0);
            emitter.emmit(effect, toVector(center), rotation, UNIT_SCALE);
        }
    }
}
