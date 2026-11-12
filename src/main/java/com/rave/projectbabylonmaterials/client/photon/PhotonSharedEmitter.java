package com.rave.projectbabylonmaterials.client.photon;

import com.lowdragmc.photon.client.fx.IEffect;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.Constant;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import net.minecraft.core.BlockPos;
import org.joml.Quaternionf;
import org.joml.Vector3f;

class PhotonSharedEmitter extends ParticleEmitter {
    private boolean batched;
    private boolean canceled;
    private TileParticle batchedParticle;
    PhotonSharedEmitter() { }

    PhotonSharedEmitter(ParticleConfig config) {
        super(config);
    }

    @Override
    public String name() {
        return "particle";
    }

    @Override
    protected TileParticle createNewParticle() {
        return new PhotonBatchParticle(this, config, getThreadSafeRandomSource(),
                PhotonBatchRenderTypes.get(config, null));
    }

    boolean canBatch(IEffect effect) {
        if (!(effect instanceof PhotonMath.StaticLevelEffect) || config.isLooping()
                || config.getDuration() != 1 || config.getMaxParticles() != 1 || getDelay() != 0
                || config.renderer.getLayer() != com.lowdragmc.photon.client.gameobject.emitter.data.RendererSetting.Layer.Translucent
                || config.subEmitters.isEnable() || config.trails.isEnable() || config.inheritVelocity.isEnable()
                || !(config.emission.getEmissionRate() instanceof Constant)
                || config.emission.getEmissionRate().get(getRandomSource(), 0).floatValue() != 0
                || config.emission.getBursts().size() != 1) return false;
        var burst = config.emission.getBursts().get(0);
        return burst.time == 0 && burst.cycles == 1 && burst.interval == 1 && burst.probability == 1
                && burst.getCount() instanceof Constant
                && burst.getCount().get(getRandomSource(), 0).intValue() == 1;
    }

    void markBatched() {
        batched = true;
    }

    TileParticle createBatchedParticle() {
        if (canceled) return null;
        batchedParticle = createNewParticle();
        return batchedParticle;
    }

    @Override
    public boolean isAlive() {
        if (batched) return !canceled && (batchedParticle == null || batchedParticle.isAlive());
        return super.isAlive();
    }

    @Override
    public void remove(boolean force) {
        super.remove(force);
        if (force && batched) {
            canceled = true;
            if (batchedParticle != null) batchedParticle.setRemoved(true);
        }
    }

    @Override
    public void emmit(IEffect effect, Vector3f position, Quaternionf rotation, Vector3f scale) {
        if (canBatch(effect) && PhotonParticleBatches.add(this, effect, position, rotation, scale)) return;
        super.emmit(effect, position, rotation, scale);
    }

    @Override
    public int getLightColor(BlockPos position) {
        return PhotonParticleBatches.light(getLevel(), position);
    }

    @Override
    public void update() {
        int maximum = config.getMaxParticles();
        boolean suspended = config.isLooping() && !isVisible();
        if (suspended) config.setMaxParticles(0);
        try {
            super.update();
        } finally {
            if (suspended) config.setMaxParticles(maximum);
        }
    }
}
