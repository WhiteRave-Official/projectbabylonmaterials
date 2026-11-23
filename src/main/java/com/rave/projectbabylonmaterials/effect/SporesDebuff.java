package com.rave.projectbabylonmaterials.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SporesDebuff extends MobEffect {
    public SporesDebuff() {
        super(MobEffectCategory.HARMFUL, 0x7BA64B);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "5ad174f6-cbfe-44f3-89a2-3113f7432d95", -.2,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
