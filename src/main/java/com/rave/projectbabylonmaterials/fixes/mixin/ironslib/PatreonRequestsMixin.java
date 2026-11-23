package com.rave.projectbabylonmaterials.fixes.mixin.ironslib;

import com.rave.projectbabylonmaterials.fixes.PBMFixesConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "io.redspace.ironslib.patreon.PatreonHandler", remap = false)
public abstract class PatreonRequestsMixin {
    @Inject(method = "scheduleNext(J)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$preventPatreonPolling(long delaySeconds, CallbackInfo ci) {
        if (PBMFixesConfig.disableIronsLibPatreonRequests()) {
            ci.cancel();
        }
    }

    @Inject(method = "doDataFetch()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$preventPatreonRequest(CallbackInfo ci) {
        if (PBMFixesConfig.disableIronsLibPatreonRequests()) {
            ci.cancel();
        }
    }
}
