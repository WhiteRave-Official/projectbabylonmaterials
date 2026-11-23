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
@Mixin(targets = "com.teamresourceful.resourcefulconfig.web.utils.WebVerifier", remap = false)
public abstract class ResourcefulHttpProfileMixin {
    @Shadow @Final private static HttpClient CLIENT;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 0, remap = false)
    private static void pbm$registerHttpClient(CallbackInfo ci) {
        PBMHttpProfiler.registerClient("resourcefulconfig:web", CLIENT);
    }
}
