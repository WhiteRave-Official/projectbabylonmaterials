package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.entity.ConcentrateFlask;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMEntities {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ProjectBabylonMaterials.MODID);
    public static final RegistryObject<EntityType<ConcentrateFlask>> CONCENTRATE_FLASK = TYPES.register("concentrate_flask",
            () -> EntityType.Builder.<ConcentrateFlask>of(ConcentrateFlask::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(5)
                    .build(ProjectBabylonMaterials.MODID + ":concentrate_flask"));

    private PBMEntities() {
    }
}
