package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.lightning.ThunderstormSpell", remap = false)
public abstract class IssThunderstormSpellMixin {
    @Inject(method = "getDurationTicks", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$duration(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(IssSpellBalance.THUNDERSTORM_TICKS);
    }

    @ModifyConstant(method = "getUniqueInfo", constant = @Constant(intValue = 20), remap = false)
    private int pbm$tooltipRadius(int original) {
        return IssSpellBalance.THUNDERSTORM_RADIUS;
    }
}
