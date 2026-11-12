package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.effect.NatureCurseDebuff;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class NatureCurseItemMixin {
    @Inject(method = "completeUsingItem", at = @At("HEAD"), cancellable = true)
    private void projectBabylonMaterials$curse(CallbackInfo ci) {
        var living = (LivingEntity)(Object)this;
        if (living.hasEffect(PBMEffects.NATURE_CURSE.get()) && NatureCurseDebuff.consumable(living.getUseItem())) {
            living.stopUsingItem();
            ci.cancel();
        }
    }
}
