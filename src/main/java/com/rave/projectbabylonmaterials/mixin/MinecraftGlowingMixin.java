package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.client.shadow.ShadowFormClientState;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftGlowingMixin {
    @Inject(method = "shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true)
    private void pbm$forceShadowFormOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        var player = Minecraft.getInstance().player;
        if (ShadowFormClientState.isConcealed(entity)
                || (player != null && entity instanceof LivingEntity living && entity instanceof Enemy && living.isAlive()
                && player.hasEffect(PBMEffects.DECOCTION_INTUITION.get()) && !player.isAlliedTo(entity)
                && player.distanceToSqr(entity) <= 144.0D)) {
            cir.setReturnValue(true);
        }
    }
}