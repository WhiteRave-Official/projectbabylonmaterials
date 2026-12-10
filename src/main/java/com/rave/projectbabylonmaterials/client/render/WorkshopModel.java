package com.rave.projectbabylonmaterials.client.render;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.custom.WorkshopBlock;
import com.rave.projectbabylonmaterials.block.entity.WorkshopBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class WorkshopModel extends GeoModel<WorkshopBlockEntity> {
    private static final ResourceLocation CAULDRON = id("geo/cauldron.geo.json");
    private static final ResourceLocation UPGRADED_CAULDRON = id("geo/upgraded_cauldron.geo.json");
    private static final ResourceLocation VALVE_OFF = id("geo/valve_off.geo.json");
    private static final ResourceLocation VALVE_ON = id("geo/valve_on.geo.json");
    private static final ResourceLocation CAULDRON_TEXTURE = id("textures/block/cauldron.png");
    private static final ResourceLocation UPGRADED_CAULDRON_TEXTURE = id("textures/block/upgraded_cauldron.png");
    private static final ResourceLocation VALVE_TEXTURE = id("textures/block/valve.png");
    private static final ResourceLocation ANIMATIONS = id("animations/cauldron.animation.json");

    @Override
    public ResourceLocation getModelResource(WorkshopBlockEntity workshop) {
        return workshop.getBlockState().getOptionalValue(WorkshopBlock.Valve.ACTIVE)
                .map(active -> active ? VALVE_ON : VALVE_OFF)
                .orElse(workshop.getBlockState().is(PBMBlocks.UPGRADED_CHAROVAR.get()) ? UPGRADED_CAULDRON : CAULDRON);
    }

    @Override
    public ResourceLocation getTextureResource(WorkshopBlockEntity workshop) {
        if (workshop.getBlockState().is(PBMBlocks.UPGRADED_CHAROVAR.get())) {
            return UPGRADED_CAULDRON_TEXTURE;
        }
        return workshop.getBlockState().hasProperty(WorkshopBlock.Valve.ACTIVE) ? VALVE_TEXTURE : CAULDRON_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(WorkshopBlockEntity workshop) {
        return ANIMATIONS;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, path);
    }
}
