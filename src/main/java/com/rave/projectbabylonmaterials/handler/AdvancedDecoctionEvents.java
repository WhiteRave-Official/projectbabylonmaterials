package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.combat.EnchantmentRebalanceHelper;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class AdvancedDecoctionEvents {
    private AdvancedDecoctionEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide && event.getSource().is(DamageTypeTags.IS_FIRE)
                && target.hasEffect(PBMEffects.DECOCTION_FIRE_HEART.get())) {
            target.clearFire();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        float amount = event.getAmount();
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.0F + 0.10F * DecoctionEffect.potency(attacker, PBMEffects.DECOCTION_FIRE_HEART.get());
        }
        if (EnchantmentRebalanceHelper.isMagicDamage(event.getSource())) {
            amount *= 1.0F + 0.10F * DecoctionEffect.potency(attacker, PBMEffects.DECOCTION_SORCERY.get());
        }
        if (amount != event.getAmount()) {
            event.setAmount(amount);
        }
    }
}
