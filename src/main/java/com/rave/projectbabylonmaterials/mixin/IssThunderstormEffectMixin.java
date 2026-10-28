package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.effect.ThunderstormEffect", remap = false)
public abstract class IssThunderstormEffectMixin {
    @Inject(method = "getDamageFromAmplifier", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pbm$damage(int amplifier, LivingEntity caster, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(IssSpellBalance.damage("thunderstorm", amplifier - 7, SpellRegistry.THUNDERSTORM_SPELL.get().getMaxLevel()));
    }

    @ModifyConstant(method = {"applyEffectTick", "m_6742_"}, constant = @Constant(intValue = 400), remap = false)
    private int pbm$radiusSquared(int original) {
        return IssSpellBalance.THUNDERSTORM_RADIUS * IssSpellBalance.THUNDERSTORM_RADIUS;
    }

    @ModifyConstant(method = {"applyEffectTick", "m_6742_"}, constant = {@Constant(doubleValue = 20), @Constant(doubleValue = 12)}, remap = false)
    private double pbm$box(double original) {
        return IssSpellBalance.THUNDERSTORM_RADIUS;
    }
}
