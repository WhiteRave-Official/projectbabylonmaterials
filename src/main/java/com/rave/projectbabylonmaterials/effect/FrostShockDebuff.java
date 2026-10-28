package com.rave.projectbabylonmaterials.effect;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class FrostShockDebuff extends MobEffect {
    public FrostShockDebuff() { super(MobEffectCategory.HARMFUL, 0x73BCE5); }

    public static double reduceResistance(LivingEntity target, double resistance) {
        var effect = target.getEffect(PBMEffects.FROST_SHOCK.get());
        return effect == null ? resistance : Math.max(0, resistance - .1 * Math.min(3, effect.getAmplifier() + 1));
    }
}
