package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import static com.rave.projectbabylonmaterials.client.photon.PhotonEmitterFactory.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonMath.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonRenderPolicy.*;
import static com.rave.projectbabylonmaterials.client.photon.PhotonTextures.*;

final class SchoolNaturePhotonEffects {
    private SchoolNaturePhotonEffects() { }
    static void spawn(Entity entity, int kind, float radius, int lifetime) {
        if (!(entity.level() instanceof ClientLevel level) || entity.isRemoved() || lifetime <= 0 || !shouldRenderPointEffect(level, entity.position())) return;
        if (kind == 3) {
            ManaStepPhotonEffects.spawn(level, entity.position().subtract(entity.getDeltaMovement()), entity.position(),
                    HEAL_SMALL_TEXTURE, LIGHT_SMALL_TEXTURE, LEAF_TEXTURE, 0xFF66BD65, 0xFFB9F195, 0xFF3F9962, 8);
            return;
        }
        var effect = new StaticLevelEffect(level);
        for (int layer = 0; layer < 3; layer++) {
            int life = kind == 0 ? 20 : Math.max(1, Math.min(lifetime, kind == 2 ? 16 : 12));
            int count = photonCount(kind == 0 ? layer == 0 ? 24 : 12 : kind == 2 ? 32 : layer == 0 ? 36 : 18);
            var texture = layer == 0 ? HEAL_MEDIUM_TEXTURE : layer == 1 ? LEAF_TEXTURE : LIGHT_SMALL_TEXTURE;
            var emitter = createTrailEmitterNoBloom(texture, layer == 2 ? .07F : layer == 0 ? .19F : .12F,
                    life, layer == 0 ? 0xFF75D785 : layer == 1 ? 0xFF4C9750 : 0xFFD4F5AB,
                    0, layer == 0 ? .008 : layer == 1 ? .022 : .035, 0, layer == 1 ? -18 : 12);
            emitter.setName(kind == 0 ? "school_nature_spores" : kind == 1 ? "school_nature_tree" : "school_nature_wave");
            var config = emitter.config;
            config.setMaxParticles(count);
            config.setDuration(1);
            config.emission.getBursts().get(0).setCount(NumberFunction.constant(count));
            var cone = new Cone();
            cone.setRadius(kind == 2 ? .15F : layer == 0 ? radius : Math.max(.1F, radius - .25F));
            cone.setRadiusThickness(layer == 0 ? .025F : 1);
            cone.setAngle(kind == 2 ? 90 : 0); cone.setArc(360);
            config.shape.setShape(cone);
            config.setStartSpeed(NumberFunction.constant(kind == 2 ? radius * 1.6 : 0));
            config.sizeOverLifetime.setEnable(true);
            int fade = kind == 0 ? 6 : Math.min(3, life / 2);
            var size = LightBreachPhotonTimeline.size(fade, Math.max(0, life - fade * 2), fade, 0);
            config.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
            config.colorOverLifetime.setEnable(true);
            config.colorOverLifetime.setColor(LightBreachPhotonTimeline.opacity(fade, Math.max(0, life - fade * 2), fade));
            emitter.emmit(effect, toVector(entity.position().add(0, kind == 1 ? .15 : .08, 0)), IDENTITY_ROTATION, UNIT_SCALE);
        }
    }
}
