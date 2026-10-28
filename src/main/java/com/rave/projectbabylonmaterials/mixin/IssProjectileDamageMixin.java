package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
        "io.redspace.ironsspellbooks.spells.fire.FireboltSpell",
        "io.redspace.ironsspellbooks.spells.ice.IcicleSpell",
        "io.redspace.ironsspellbooks.spells.ender.MagicMissileSpell",
        "io.redspace.ironsspellbooks.spells.fire.FireballSpell",
        "io.redspace.ironsspellbooks.spells.ice.RayOfFrostSpell",
        "io.redspace.ironsspellbooks.spells.blood.AcupunctureSpell",
        "io.redspace.ironsspellbooks.spells.blood.BloodNeedlesSpell",
        "io.redspace.ironsspellbooks.spells.fire.FlamingBarrageSpell",
        "io.redspace.ironsspellbooks.spells.evocation.ArrowVolleySpell",
        "io.redspace.ironsspellbooks.spells.ender.StarfallSpell",
        "io.redspace.ironsspellbooks.spells.lightning.BallLightningSpell"
}, remap = false)
public abstract class IssProjectileDamageMixin {
    @Inject(method = "getDamage(ILnet/minecraft/world/entity/LivingEntity;)F", at = @At("HEAD"), cancellable = true, remap = false)
    private void pbm$damage(int level, LivingEntity caster, CallbackInfoReturnable<Float> cir) {
        AbstractSpell spell = (AbstractSpell)(Object)this;
        cir.setReturnValue(IssSpellBalance.damage(spell.getSpellName(), level, spell.getMaxLevel()));
    }
}
