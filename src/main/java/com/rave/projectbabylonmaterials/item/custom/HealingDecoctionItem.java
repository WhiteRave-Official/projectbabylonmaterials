package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.entity.LivingEntity;

public final class HealingDecoctionItem extends DecoctionItem {
    public HealingDecoctionItem() {
        super(PBMEffects.DECOCTION_HEALING, 10, 1, Dilution.DURATION);
    }

    @Override
    protected void applyDose(LivingEntity consumer, int percentage) {
        consumer.heal(consumer.getMaxHealth() * 0.0025F * percentage);
        super.applyDose(consumer, percentage);
    }
}
