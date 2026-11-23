package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.debug.PBMHttpProfiler;
import java.net.http.HttpClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "yesman.epicfight.client.online.EpicFightServerConnectionHelper", remap = false)
public abstract class EpicFightHttpProfileMixin {
    @Shadow public static HttpClient HTTP_CLIENT;

    @Inject(method = "init", at = @At("RETURN"), require = 0, remap = false)
    private static void pbm$registerHttpClient(CallbackInfoReturnable<Boolean> cir) {
        PBMHttpProfiler.registerClient("epicfight:online", HTTP_CLIENT);
    }
}
