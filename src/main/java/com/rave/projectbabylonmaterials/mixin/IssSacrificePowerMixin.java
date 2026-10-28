package com.rave.projectbabylonmaterials.mixin;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.blood.SacrificeSpell", remap = false)
public abstract class IssSacrificePowerMixin {
    @Redirect(method = "getDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/world/entity/ai/attributes/Attribute;)D", remap = true), remap = false)
    private double pbm$summonPower(LivingEntity caster, Attribute attribute) {
        return attribute == AttributeRegistry.SUMMON_DAMAGE.get() ? 1 : caster.getAttributeValue(attribute);
    }
}
