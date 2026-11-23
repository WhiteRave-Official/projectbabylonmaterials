package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.client.shadow.OutlineOnlyBufferSource;
import com.rave.projectbabylonmaterials.client.shadow.ShadowFormClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(value = PatchedItemInHandLayer.class, remap = false)
public abstract class PatchedItemInHandLayerMixin<E extends LivingEntity, T extends LivingEntityPatch<E>, M extends EntityModel<E>> {
    @ModifyVariable(method = "renderLayer", at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource projectBabylonMaterials$selectHeldItemBuffer(MultiBufferSource original, T patch) {
        if (!ShadowFormClientState.isConcealed(patch.getOriginal())) return original;

        OutlineBufferSource outlineBuffer = Minecraft.getInstance().renderBuffers().outlineBufferSource();
        outlineBuffer.setColor(255, 255, 255, 255);
        return new OutlineOnlyBufferSource(outlineBuffer);
    }
}
