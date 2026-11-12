package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.PhotonParticleRenderType;
import com.lowdragmc.photon.client.gameobject.emitter.data.RendererSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.BlendMode;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.TextureMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

final class PhotonBatchRenderTypes {
    private static final Map<Key, PhotonParticleRenderType> TYPES = new HashMap<>();

    private record Key(ResourceLocation texture, float discard, boolean cull, boolean depthTest,
                       boolean depthMask, boolean blend, GlStateManager.SourceFactor srcColor,
                       GlStateManager.DestFactor dstColor, GlStateManager.SourceFactor srcAlpha,
                       GlStateManager.DestFactor dstAlpha, BlendMode.BlendFuc equation,
                       RendererSetting.Layer layer, boolean bloom, int bloomColor) { }

    private PhotonBatchRenderTypes() { }

    static PhotonParticleRenderType get(ParticleConfig config, ResourceLocation override) {
        if (!(config.material.getMaterial() instanceof TextureMaterial material)) return config.particleRenderType;
        var blend = config.material.getBlendMode();
        var key = new Key(override == null ? material.texture : override, material.discardThreshold,
                config.material.isCull(), config.material.isDepthTest(), config.material.isDepthMask(),
                blend.isEnableBlend(), blend.getSrcColorFactor(), blend.getDstColorFactor(),
                blend.getSrcAlphaFactor(), blend.getDstAlphaFactor(), blend.getBlendFunc(),
                config.renderer.getLayer(), config.renderer.isBloomEffect(), config.renderer.getBloomColor());
        var type = TYPES.get(key);
        if (type != null) return type;
        if (TYPES.size() >= 256) return config.particleRenderType;
        var shared = new ParticleConfig();
        var texture = new TextureMaterial(key.texture());
        texture.discardThreshold = key.discard();
        shared.material.setMaterial(texture);
        shared.material.setCull(key.cull());
        shared.material.setDepthTest(key.depthTest());
        shared.material.setDepthMask(key.depthMask());
        var targetBlend = shared.material.getBlendMode();
        targetBlend.setEnableBlend(key.blend());
        targetBlend.setSrcColorFactor(key.srcColor());
        targetBlend.setDstColorFactor(key.dstColor());
        targetBlend.setSrcAlphaFactor(key.srcAlpha());
        targetBlend.setDstAlphaFactor(key.dstAlpha());
        targetBlend.setBlendFunc(key.equation());
        shared.renderer.setLayer(key.layer());
        shared.renderer.setBloomEffect(key.bloom());
        shared.renderer.setBloomColor(key.bloomColor());
        type = shared.particleRenderType;
        TYPES.put(key, type);
        return type;
    }

    static void clear() {
        TYPES.clear();
    }
}
