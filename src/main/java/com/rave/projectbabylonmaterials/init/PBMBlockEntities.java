package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.entity.CobaltFurnaceBlockEntity;
import com.rave.projectbabylonmaterials.block.entity.JarBlockEntity;
import com.rave.projectbabylonmaterials.block.entity.MagicalInfuserBlockEntity;
import com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity;
import com.rave.projectbabylonmaterials.block.entity.WorkshopBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<BlockEntityType<MagicalInfuserBlockEntity>> MAGICAL_INFUSER_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("magical_infuser", () ->
                    BlockEntityType.Builder.of(MagicalInfuserBlockEntity::new, PBMBlocks.MAGICAL_INFUSER_BLOCK.get(), PBMBlocks.ALCHEMY_MIXER.get()).build(null));

    public static final RegistryObject<BlockEntityType<CobaltFurnaceBlockEntity>> COBALT_FURNACE =
            BLOCK_ENTITY_TYPES.register("cobalt_furnace", () ->
                    BlockEntityType.Builder.of(CobaltFurnaceBlockEntity::new, PBMBlocks.COBALT_FURNACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<WorkshopBlockEntity>> WORKSHOP =
            BLOCK_ENTITY_TYPES.register("workshop", () -> BlockEntityType.Builder.of(WorkshopBlockEntity::create,
                    PBMBlocks.CHAROVAR.get(), PBMBlocks.UPGRADED_CHAROVAR.get(), PBMBlocks.VALVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<PlantIncubatorBlockEntity>> PLANT_INCUBATOR =
            BLOCK_ENTITY_TYPES.register("plant_incubator", () ->
                    BlockEntityType.Builder.of(PlantIncubatorBlockEntity::new,
                            PBMBlocks.PLANT_INCUBATOR.get(), PBMBlocks.UPGRADED_PLANT_INCUBATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<JarBlockEntity>> JAR =
            BLOCK_ENTITY_TYPES.register("jar", () -> BlockEntityType.Builder.of(JarBlockEntity::new, PBMBlocks.JAR.get()).build(null));

    private PBMBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
