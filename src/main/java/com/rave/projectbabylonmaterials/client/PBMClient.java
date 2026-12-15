package com.rave.projectbabylonmaterials.client;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.entity.JarBlockEntity;
import com.rave.projectbabylonmaterials.client.gui.screen.AlchemyMixingScreen;
import com.rave.projectbabylonmaterials.client.gui.screen.CobaltFurnaceScreen;
import com.rave.projectbabylonmaterials.client.gui.screen.MagicalInfuserScreen;
import com.rave.projectbabylonmaterials.client.gui.screen.PlantIncubatorScreen;
import com.rave.projectbabylonmaterials.client.overlay.CombatStatsOverlay;
import com.rave.projectbabylonmaterials.client.render.AlchemistsMonocleRenderer;
import com.rave.projectbabylonmaterials.client.render.PlantIncubatorRenderer;
import com.rave.projectbabylonmaterials.client.render.WorkshopRenderer;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import com.rave.projectbabylonmaterials.init.PBMEntities;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.init.PBMMenus;
import com.rave.projectbabylonmaterials.item.custom.AlchemistsMonocleItem;
import com.rave.projectbabylonmaterials.item.custom.MixedDecoctionItem;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PBMClient {
    private static final ResourceLocation PULL_PROPERTY = ResourceLocation.withDefaultNamespace("pull");
    private static final ResourceLocation PULLING_PROPERTY = ResourceLocation.withDefaultNamespace("pulling");
    private static final ResourceLocation JAR_FILL = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "jar_fill");

    private PBMClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(PBMMenus.MAGICAL_INFUSER_MENU.get(), MagicalInfuserScreen::new);
            MenuScreens.register(PBMMenus.ALCHEMY_MIXING.get(), AlchemyMixingScreen::new);
            MenuScreens.register(PBMMenus.COBALT_FURNACE.get(), CobaltFurnaceScreen::new);
            MenuScreens.register(PBMMenus.PLANT_INCUBATOR.get(), PlantIncubatorScreen::new);
            ItemProperties.register(PBMItems.JAR.get(), JAR_FILL, (stack, level, entity, seed) ->
                    JarBlockEntity.modelLevel(JarBlockEntity.storedPortions(stack)) / 4.0F);
            registerRangedDrawSpeedProperties();
            if (AlchemistsMonocleItem.hasCurios()) {
                AlchemistsMonocleRenderer.register();
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        if (AlchemistsMonocleItem.hasCurios()) {
            event.register(AlchemistsMonocleRenderer.MODEL);
        }
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("combat_stats", CombatStatsOverlay.HUD);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PBMBlockEntities.WORKSHOP.get(), context -> new WorkshopRenderer());
        event.registerBlockEntityRenderer(PBMBlockEntities.PLANT_INCUBATOR.get(), PlantIncubatorRenderer::new);
        event.registerEntityRenderer(PBMEntities.CONCENTRATE_FLASK.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) ->
                index == 0 && level != null && pos != null && level.getBlockEntity(pos) instanceof JarBlockEntity jar
                        ? jar.liquidColor() : -1, PBMBlocks.JAR.get());
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> index == 0 ? MixedDecoctionItem.color(stack) : -1, PBMItems.MIXED_DECOCTION.get());
        event.register((stack, index) -> index == 0 ? JarBlockEntity.colorOf(JarBlockEntity.storedContents(stack)) : -1, PBMItems.JAR.get());
    }

    private static void registerRangedDrawSpeedProperties() {
        ItemProperties.register(Items.BOW, PULL_PROPERTY, (stack, level, entity, seed) ->
                entity == null ? 0.0F : RangedDrawSpeedClientProperties.getBowPull(stack, entity));
        ItemProperties.register(Items.BOW, PULLING_PROPERTY, (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);

        ItemProperties.register(Items.CROSSBOW, PULL_PROPERTY, (stack, level, entity, seed) ->
                entity == null ? 0.0F : RangedDrawSpeedClientProperties.getCrossbowPull(stack, entity));
        ItemProperties.register(Items.CROSSBOW, PULLING_PROPERTY, (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
    }
}
