package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.entity.eventlistener.DealDamageEvent;

@Pseudo
@Mixin(targets = "yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch", remap = false)
public abstract class EpicFightDecoctionWeaponGainMixin {
    @Redirect(method = "lambda$onJoinWorld$0", at = @At(value = "INVOKE",
            target = "Lyesman/epicfight/world/entity/eventlistener/DealDamageEvent$Damage;getAttackDamage()F"))
    private float pbm$increaseWeaponEnergy(DealDamageEvent.Damage event) {
        float gain = event.getAttackDamage();
        var player = ((ServerPlayerPatch)(Object)this).getOriginal();
        return gain * (1.0F + 0.10F * DecoctionEffect.potency(player, PBMEffects.DECOCTION_BATTLE_RHYTHM.get()));
    }
}
