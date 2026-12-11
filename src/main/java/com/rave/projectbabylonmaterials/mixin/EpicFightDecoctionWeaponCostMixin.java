package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

@Pseudo
@Mixin(targets = "yesman.epicfight.skill.Skill$Resource", remap = false)
public abstract class EpicFightDecoctionWeaponCostMixin {
    @Inject(method = "lambda$static$3", at = @At("RETURN"))
    private static void pbm$returnWeaponEnergy(SkillContainer container, ServerPlayerPatch player, float amount, CallbackInfo ci) {
        Skill skill = container.getSkill();
        float cost = container.getMaxResource();
        if (skill == null || skill.getCategory() != SkillCategories.WEAPON_INNATE || amount <= 0.0F || cost <= 0.0F
                || !Float.isFinite(cost)) {
            return;
        }
        float potency = DecoctionEffect.potency(player.getOriginal(), PBMEffects.DECOCTION_BATTLE_RHYTHM.get());
        if (potency == 0.0F) {
            return;
        }
        float progress = container.getResource() + cost * 0.10F * potency;
        if (progress >= cost && !container.isFull()) {
            Skill.setSkillConsumptionSynchronize(container, cost);
            progress -= cost;
        }
        if (progress > 0.0F && !container.isFull()) {
            Skill.setSkillConsumptionSynchronize(container, progress);
        }
    }
}
