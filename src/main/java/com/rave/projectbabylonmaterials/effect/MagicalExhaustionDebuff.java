package com.rave.projectbabylonmaterials.effect;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class MagicalExhaustionDebuff extends MobEffect {
    public MagicalExhaustionDebuff() { super(MobEffectCategory.HARMFUL, 0x7270B8); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void applicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().isBeneficial()
                && event.getEntity().hasEffect(PBMEffects.MAGICAL_EXHAUSTION.get())) event.setResult(Event.Result.DENY);
    }
}
