package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBAttributes;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ToolEfficiencyHandler {
    private ToolEfficiencyHandler() {
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.isCanceled() || event.getNewSpeed() <= 0.0F) {
            return;
        }

        double toolEfficiency = event.getEntity().getAttributeValue(PBAttributes.TOOL_EFFICIENCY.get());
        float digger = DecoctionEffect.potency(event.getEntity(), PBMEffects.DECOCTION_DIGGER.get());
        event.setNewSpeed((float) (event.getNewSpeed() * (1.0D + Math.max(0.0D, toolEfficiency)) * (1.0D + 0.25D * digger)));
    }
}
