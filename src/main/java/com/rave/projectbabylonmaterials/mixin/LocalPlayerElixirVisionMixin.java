package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerElixirVisionMixin {
    @Inject(method = "getWaterVision", at = @At("RETURN"), cancellable = true)
    private void pbm$blackSeaVision(CallbackInfoReturnable<Float> callback) {
        var player = (LocalPlayer) (Object) this;
        if (player.isUnderWater() && player.hasEffect(PBMEffects.ELIXIR_BLACK_SEA.get())) {
            callback.setReturnValue(1.0F);
        }
    }
}
