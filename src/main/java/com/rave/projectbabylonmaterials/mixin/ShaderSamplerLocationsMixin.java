package com.rave.projectbabylonmaterials.mixin;

import com.mojang.blaze3d.shaders.Uniform;
import java.util.List;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShaderInstance.class)
public abstract class ShaderSamplerLocationsMixin {
    @Shadow @Final private List<String> samplerNames;
    @Shadow @Final private List<Integer> samplerLocations;

    @Redirect(method = "apply", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/shaders/Uniform;glGetUniformLocation(ILjava/lang/CharSequence;)I"))
    private int pbm$cachedSamplerLocation(int program, CharSequence name) {
        int index = samplerNames.indexOf(name.toString());
        if (index >= 0 && index < samplerLocations.size()) return samplerLocations.get(index);
        return Uniform.glGetUniformLocation(program, name);
    }
}
