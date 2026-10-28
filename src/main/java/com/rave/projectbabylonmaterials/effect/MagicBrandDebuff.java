package com.rave.projectbabylonmaterials.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class MagicBrandDebuff extends MobEffect {
    public MagicBrandDebuff() {
        super(MobEffectCategory.HARMFUL, 0x5C84D6);
        EffectAttributeCompat.addOptionalAttributeModifier(this, "irons_spellbooks:spell_resist",
                "2d4b577d-e709-4d94-a984-b53b054c531a", -.08, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
