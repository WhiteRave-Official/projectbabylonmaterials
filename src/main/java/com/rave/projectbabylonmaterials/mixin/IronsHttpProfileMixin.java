package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.debug.PBMHttpProfiler;
import java.net.http.HttpClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "io.redspace.ironslib.patreon.PatreonHandler", remap = false)
public abstract class IronsHttpProfileMixin {
    @Shadow @Final private HttpClient httpClient;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0, remap = false)
    private void pbm$registerHttpClient(CallbackInfo ci) {
        PBMHttpProfiler.registerClient("irons_lib:patreon", httpClient);
    }
}
