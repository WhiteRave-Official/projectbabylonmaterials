package com.rave.projectbabylonmaterials.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class AbyssSuspensionDebuff extends MobEffect {
    public AbyssSuspensionDebuff() {
        super(MobEffectCategory.HARMFUL, 0xB78AE8);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "c88c4044-78dc-4a96-aaf4-bb4b8e132eb1", -1, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
    @Override public boolean isDurationEffectTick(int duration, int amplifier) { return true; }
    @Override public void applyEffectTick(LivingEntity target, int amplifier) {
        var motion = target.getDeltaMovement();
        target.setDeltaMovement(0, Math.max(.04, Math.min(.08, motion.y + .01)), 0);
        target.fallDistance = 0;
    }
}
