package com.rave.projectbabylonmaterials.effect;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class HealingDecoctionEffect extends DecoctionEffect {
    public HealingDecoctionEffect() {
        super(0xDB6D53);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return MobEffects.REGENERATION.isDurationEffectTick(duration, amplifier);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        var regeneration = entity.getEffect(MobEffects.REGENERATION);
        if (regeneration == null || regeneration.getAmplifier() < amplifier) {
            MobEffects.REGENERATION.applyEffectTick(entity, amplifier);
        }
    }
}
