package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.compat.DecoctionMana;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;

public final class ManaDecoctionItem extends DecoctionItem {
    public ManaDecoctionItem() {
        super(PBMEffects.DECOCTION_MANA, 10);
    }

    @Override
    protected void applyDose(LivingEntity consumer, int percentage) {
        if (ModList.get().isLoaded("irons_spellbooks")) {
            DecoctionMana.restore(consumer, percentage / 100.0F);
            super.applyDose(consumer, percentage);
        }
    }
}
