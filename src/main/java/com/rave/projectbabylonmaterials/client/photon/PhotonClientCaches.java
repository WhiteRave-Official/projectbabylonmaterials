package com.rave.projectbabylonmaterials.client.photon;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhotonClientCaches {
    private PhotonClientCaches() { }

    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> {
            PhotonBatchRenderTypes.clear();
            PhotonRenderPolicy.clearVisibilityCache();
        });
    }
}
