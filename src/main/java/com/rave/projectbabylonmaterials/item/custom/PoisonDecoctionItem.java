package com.rave.projectbabylonmaterials.item.custom;

import net.minecraft.world.entity.LivingEntity;

public final class PoisonDecoctionItem extends DecoctionItem {
    public PoisonDecoctionItem() {
        super(0, LivingEntity::kill);
    }
}
