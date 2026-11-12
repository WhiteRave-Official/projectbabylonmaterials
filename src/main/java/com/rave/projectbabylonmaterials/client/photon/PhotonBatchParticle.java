package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.gameobject.emitter.IParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.PhotonParticleRenderType;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.util.RandomSource;

class PhotonBatchParticle extends TileParticle {
    private final PhotonParticleRenderType renderType;

    PhotonBatchParticle(IParticleEmitter emitter, ParticleConfig config, RandomSource random,
                        PhotonParticleRenderType renderType) {
        super(emitter, config, random);
        this.renderType = renderType;
    }

    @Override
    public PhotonParticleRenderType getRenderType() {
        return renderType;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        if (PhotonParticleRenderType.getFRUSTUM() != null) {
            var scale = getSpaceScale();
            double padding = Math.max(Math.max(Math.abs(scale.x), Math.abs(scale.y)), Math.abs(scale.z))
                    * Math.max(Math.max(Math.abs(sizeX), Math.abs(sizeY)), Math.abs(sizeZ));
            if (!PhotonParticleRenderType.checkFrustum(getRealBoundingBox(partialTicks).inflate(padding))) return;
        }
        super.render(buffer, camera, partialTicks);
    }
}
