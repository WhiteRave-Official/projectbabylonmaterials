package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.damagesource.StunType;

@Mixin(value = LivingEntityPatch.class, remap = false)
public abstract class EpicFightElixirStunMixin {
    @Inject(method = "applyStun", at = @At("HEAD"), cancellable = true)
    private void pbm$preventStun(StunType type, float duration, CallbackInfoReturnable<Boolean> callback) {
        var entity = ((LivingEntityPatch<?>) (Object) this).getOriginal();
        if (entity != null && entity.hasEffect(PBMEffects.ELIXIR_UNSTOPPABLE.get())) {
            callback.setReturnValue(false);
        }
    }
}
