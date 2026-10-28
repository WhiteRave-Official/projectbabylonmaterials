package com.rave.projectbabylonmaterials.effect;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class FragilityDebuff extends MobEffect {
    public FragilityDebuff() { super(MobEffectCategory.HARMFUL, 0xB7EFFF); }

    public static boolean ice(DamageSource source) {
        return source instanceof SpellDamageSource spell && spell.spell().getSchoolType().getId().toString().equals("irons_spellbooks:ice")
                || IronSpellbooksEffectCompat.isDamageSource(source, "irons_spellbooks:ice_magic");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || event.isCanceled() || !(event.getAmount() > 0) || !ice(event.getSource())) return;
        var effect = event.getEntity().getEffect(PBMEffects.FRAGILITY.get());
        if (effect != null) event.setAmount(event.getAmount() * (1 + .05F * Math.min(3, effect.getAmplifier() + 1)));
    }
}
