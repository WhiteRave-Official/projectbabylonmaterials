package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.handler.ElixirHealing;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityElixirMixin {
    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance pbm$shortenHarmfulEffect(MobEffectInstance effect) {
        var entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide() || !entity.hasEffect(PBMEffects.ELIXIR_PURIFICATION.get())
                || effect.isInfiniteDuration() || effect.getEffect().getCategory() != MobEffectCategory.HARMFUL
                || effect.getDuration() <= 1) {
            return effect;
        }
        int duration = Math.max(1, Math.round(effect.getDuration() * 0.60F));
        return new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(), effect.isAmbient(),
                effect.isVisible(), effect.showIcon());
    }

    @Inject(method = "heal", at = @At("HEAD"))
    private void pbm$beginElixirHealing(float amount, CallbackInfo callback) {
        var entity = (LivingEntity) (Object) this;
        if (!entity.level().isClientSide()) {
            ElixirHealing.begin(entity);
        }
    }

    @Inject(method = "heal", at = @At("RETURN"))
    private void pbm$finishElixirHealing(float amount, CallbackInfo callback) {
        var entity = (LivingEntity) (Object) this;
        if (!entity.level().isClientSide()) {
            ElixirHealing.finish(entity);
        }
    }
}
