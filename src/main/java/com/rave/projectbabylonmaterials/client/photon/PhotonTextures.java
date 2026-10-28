package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.fx.IEffect;
import com.lowdragmc.lowdraglib.utils.GradientColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.photon.client.gameobject.emitter.data.VelocityOverLifetimeSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.TextureMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Dot;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.client.shadow.ShadowFormClientState;
import com.rave.projectbabylonmaterials.config.PBMClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;

final class PhotonTextures {
    static final ResourceLocation PORTAL_TEXTURE = texture("dragon_descend_spell.png");
    static final ResourceLocation LIGHT_SMALL_TEXTURE = texture("light_particle_small.png");
    static final ResourceLocation LIGHT_MEDIUM_TEXTURE = texture("light_particle_medium.png");
    static final ResourceLocation LIGHT_BIG_TEXTURE = texture("light_particle_big.png");
    static final ResourceLocation PHANTOM_TEXTURE = texture("phantom_particle.png");
    static final ResourceLocation ABSORPTION_TEXTURE = texture("absorption_particle.png");
    static final ResourceLocation MAGICAL_VEIL_TEXTURE = texture("magical_veil_particle.png");
    static final ResourceLocation SPECTRAL_TEXTURE_1 = texture("spectral_particle_1.png");
    static final ResourceLocation SPECTRAL_TEXTURE_2 = texture("spectral_particle_2.png");
    static final ResourceLocation LEAF_TEXTURE = texture("leaf_particle.png");
    static final ResourceLocation FIRE_SMALL_TEXTURE_1 = texture("fire_particle_1_small.png");
    static final ResourceLocation FIRE_SMALL_TEXTURE_2 = texture("fire_particle_2_small.png");

    static final ResourceLocation HOLY_BIG_TEXTURE = texture("holy_particle_big.png");
    static final ResourceLocation HOLY_MEDIUM_TEXTURE = texture("holy_particle_medium.png");
    static final ResourceLocation HOLY_SMALL_TEXTURE = texture("holy_particle_small.png");
    static final ResourceLocation HEAL_BIG_TEXTURE = texture("heal_particle_big.png");
    static final ResourceLocation HEAL_MEDIUM_TEXTURE = texture("heal_particle_medium.png");
    static final ResourceLocation HEAL_SMALL_TEXTURE = texture("heal_particle_small.png");
    static final ResourceLocation SNOWFLAKE_BIG_TEXTURE = texture("snowflake_particle_big.png");
    static final ResourceLocation SNOWFLAKE_MEDIUM_TEXTURE = texture("snowflake_particle_medium.png");
    static final ResourceLocation SNOWFLAKE_SMALL_TEXTURE = texture("snowflake_particle_small.png");
    static final ResourceLocation SNOW_BIG_TEXTURE = texture("snow_particle_big.png");
    static final ResourceLocation SNOW_MEDIUM_TEXTURE = texture("snow_particle_medium.png");
    static final ResourceLocation SNOW_SMALL_TEXTURE = texture("snow_particle_small.png");
    static final ResourceLocation GOLDEN_BIG_TEXTURE = texture("golden_particle_big.png");
    static final ResourceLocation GOLDEN_MEDIUM_TEXTURE = texture("golden_particle_medium.png");
    static final ResourceLocation GOLDEN_SMALL_TEXTURE = texture("golden_particle_small.png");
    static final ResourceLocation DIAMOND_BIG_TEXTURE = texture("diamond_particle_big.png");
    static final ResourceLocation DIAMOND_MEDIUM_TEXTURE = texture("diamond_particle_medium.png");
    static final ResourceLocation DIAMOND_SMALL_TEXTURE = texture("diamond_particle_small.png");
    static final ResourceLocation FIRE_BIG_TEXTURE = texture("fire_particle_big.png");
    static final ResourceLocation FIRE_MEDIUM_TEXTURE = texture("fire_particle_medium.png");
    static final ResourceLocation SMOKE_BIG_TEXTURE = texture("smoke_particle_big.png");
    static final ResourceLocation SMOKE_MEDIUM_TEXTURE = texture("smoke_particle_medium.png");
    static final ResourceLocation SMOKE_SMALL_TEXTURE = texture("smoke_particle_small.png");

    private static int paletteVariant(int sample) {
        int phase = Math.floorMod(sample, 7);
        return phase == 0 ? 0 : phase <= 3 ? 1 : 2;
    }

    static int paletteCount(int total, int variant) {
        int big = (total + 6) / 7;
        int medium = (total - big + 1) / 2;
        return variant == 0 ? big : variant == 1 ? medium : total - big - medium;
    }

    static ParticleEmitter mixedEmitter(ParticleEmitter source, IntFunction<ResourceLocation> palette) {
        var variants = new ParticleConfig[3];
        var settings = source.config.serializeNBT();
        for (int variant = 0; variant < variants.length; variant++) {
            var config = new ParticleConfig();
            config.deserializeNBT(settings);
            PhotonEmitterFactory.applySharedMaterial(config, palette.apply(variant * 3), 0);
            variants[variant] = config;
        }
        var emitter = new ParticleEmitter(source.config) {
            private int emitted;

            @Override
            protected TileParticle createNewParticle() {
                return new TileParticle(this, variants[paletteVariant(emitted++)], getThreadSafeRandomSource());
            }
        };
        emitter.setName(source.getName());
        return emitter;
    }

    static ResourceLocation holyParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> HOLY_BIG_TEXTURE;
            case 1 -> HOLY_MEDIUM_TEXTURE;
            default -> HOLY_SMALL_TEXTURE;
        };
    }

    static ResourceLocation healParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> HEAL_BIG_TEXTURE;
            case 1 -> HEAL_MEDIUM_TEXTURE;
            default -> HEAL_SMALL_TEXTURE;
        };
    }

    static ResourceLocation snowflakeParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> SNOWFLAKE_BIG_TEXTURE;
            case 1 -> SNOWFLAKE_MEDIUM_TEXTURE;
            default -> SNOWFLAKE_SMALL_TEXTURE;
        };
    }

    static ResourceLocation snowParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> SNOW_BIG_TEXTURE;
            case 1 -> SNOW_MEDIUM_TEXTURE;
            default -> SNOW_SMALL_TEXTURE;
        };
    }

    static ResourceLocation goldenParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> GOLDEN_BIG_TEXTURE;
            case 1 -> GOLDEN_MEDIUM_TEXTURE;
            default -> GOLDEN_SMALL_TEXTURE;
        };
    }

    static ResourceLocation diamondParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> DIAMOND_BIG_TEXTURE;
            case 1 -> DIAMOND_MEDIUM_TEXTURE;
            default -> DIAMOND_SMALL_TEXTURE;
        };
    }

    static ResourceLocation fireParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> FIRE_BIG_TEXTURE;
            case 1 -> FIRE_MEDIUM_TEXTURE;
            default -> (sample & 1) == 0 ? FIRE_SMALL_TEXTURE_1 : FIRE_SMALL_TEXTURE_2;
        };
    }

    static ResourceLocation smokeParticle(int sample) {
        return switch (paletteVariant(sample)) {
            case 0 -> SMOKE_BIG_TEXTURE;
            case 1 -> SMOKE_MEDIUM_TEXTURE;
            default -> SMOKE_SMALL_TEXTURE;
        };
    }

    static ResourceLocation texture(String fileName) {
        return ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/particles/" + fileName);
    }
}
