package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import com.rave.projectbabylonmaterials.combat.IssSpellCombat;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.api.spells.AbstractSpell", remap = false)
public abstract class IssAbstractSpellBalanceMixin {
    @Shadow protected int baseSpellPower;
    @Shadow protected int spellPowerPerLevel;

    @Inject(method = "getManaCost", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$icicleMana(int level, CallbackInfoReturnable<Integer> cir) {
        if (((AbstractSpell)(Object)this).getSpellResource().toString().equals("irons_spellbooks:icicle")) cir.setReturnValue(30);
    }

    @Inject(method = "getSpellCooldown", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$icicleCooldown(CallbackInfoReturnable<Integer> cir) {
        if (((AbstractSpell)(Object)this).getSpellResource().toString().equals("irons_spellbooks:icicle")) cir.setReturnValue(140);
    }

    @Inject(method = "getSpellPower", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$basePower(int level, Entity source, CallbackInfoReturnable<Float> cir) {
        AbstractSpell spell = (AbstractSpell)(Object)this;
        if (!IssSpellCombat.nativeSpell(spell)) return;
        int bounded = IssSpellBalance.level(level, spell.getMaxLevel());
        cir.setReturnValue(spell.getSpellName().equals("lightning_lance")
                ? IssSpellBalance.damage("lightning_lance", bounded, spell.getMaxLevel())
                : (float)(baseSpellPower + spellPowerPerLevel * (bounded - 1)));
    }

    @Inject(method = "getEntityPowerMultiplier", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$fixedParameters(LivingEntity entity, CallbackInfoReturnable<Float> cir) {
        if (IssSpellCombat.nativeSpell((AbstractSpell)(Object)this)) cir.setReturnValue(1.0F);
    }

    @Inject(method = "getLevelFor", at = @At("RETURN"), cancellable = true, remap = false)
    private void pbm$level(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        AbstractSpell spell = (AbstractSpell)(Object)this;
        if (IssSpellCombat.nativeSpell(spell)) cir.setReturnValue(IssSpellBalance.level(cir.getReturnValueI(), spell.getMaxLevel()));
    }

    @Inject(method = "getCastTime", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$starfallTime(int level, CallbackInfoReturnable<Integer> cir) {
        if (((AbstractSpell)(Object)this).getSpellResource().toString().equals("irons_spellbooks:starfall"))
            cir.setReturnValue(IssSpellBalance.STARFALL_TICKS);
    }

    @Inject(method = "getEffectiveCastTime", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$channelTime(int level, LivingEntity caster, CallbackInfoReturnable<Integer> cir) {
        AbstractSpell spell = (AbstractSpell)(Object)this;
        if (IssSpellCombat.nativeSpell(spell) && spell.getCastType() == CastType.CONTINUOUS)
            cir.setReturnValue(spell.getCastTime(IssSpellBalance.level(level, spell.getMaxLevel())));
    }
}
