package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.evocation.ArrowVolleySpell", remap = false)
public abstract class IssArrowVolleyMixin {
    @Inject(method = "getRows", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$rows(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(IssSpellBalance.VOLLEY_ROWS);
    }

    @Inject(method = "getArrowsPerRow", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$arrows(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(IssSpellBalance.VOLLEY_ARROWS_PER_ROW);
    }
}
