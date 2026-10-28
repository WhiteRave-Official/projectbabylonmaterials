package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.blood.AcupunctureSpell", remap = false)
public abstract class IssAcupunctureCountMixin {
    @Inject(method = "getCount", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$count(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(IssSpellBalance.ACUPUNCTURE_COUNT);
    }
}
