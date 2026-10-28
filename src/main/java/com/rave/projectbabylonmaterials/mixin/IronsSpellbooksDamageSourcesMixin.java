package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.MagicArmorCalculationHelper;
import com.rave.projectbabylonmaterials.combat.IssSpellCombat;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.damage.DamageSources", remap = false)
public class IronsSpellbooksDamageSourcesMixin {
    @Redirect(method = "applyDamage", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/damage/DamageSources;getResist(Lnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/SchoolType;)F", remap = false), remap = false)
    private static float pbm$deferResistance(LivingEntity entity, SchoolType school, Entity target, float amount, DamageSource source) {
        return IssSpellCombat.school(source) == null ? DamageSources.getResist(entity, school) : 1;
    }

    @Redirect(method = "postHitEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/world/entity/ai/attributes/Attribute;)D", remap = true), remap = false)
    private static double pbm$summonPower(LivingEntity owner, Attribute attribute, LivingHurtEvent event) {
        return attribute == AttributeRegistry.SUMMON_DAMAGE.get() && IssSpellCombat.school(event.getSource()) != null
                ? 1 : owner.getAttributeValue(attribute);
    }

    @Inject(method = "getResist", at = @At("HEAD"), cancellable = true, remap = false)
    private static void pbm(LivingEntity target, SchoolType schoolType, CallbackInfoReturnable<Float> cir) {
        float spellResist = (float) target.getAttributeValue(AttributeRegistry.SPELL_RESIST.get());
        float schoolResist = schoolType == null ? 1.0F : (float) schoolType.getResistanceFor(target);
        cir.setReturnValue(MagicArmorCalculationHelper.applyAdjustedSpellResist(spellResist, schoolResist));
    }
}
