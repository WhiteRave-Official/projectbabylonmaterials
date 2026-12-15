package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.handler.ElixirHealing;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEffect.class)
public abstract class InstantElixirHealingMixin {
    @Inject(method = "applyInstantenousEffect", at = @At("HEAD"))
    private void pbm$creditPotionHealing(Entity direct, Entity source, LivingEntity target, int amplifier, double potency,
                                         CallbackInfo callback) {
        if ((Object) this == MobEffects.HEAL && !target.isInvertedHealAndHarm() && source instanceof LivingEntity caster) {
            ElixirHealing.credit(caster, target);
        }
    }
}
