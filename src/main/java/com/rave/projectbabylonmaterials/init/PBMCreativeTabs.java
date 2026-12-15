package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class PBMCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<CreativeModeTab> MATERIALS_TAB = CREATIVE_MODE_TABS.register("materials_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.project_babylon_materials.materials_tab"))
                    .icon(() -> PBMItems.DRAGONSTEEL_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(PBMItems.DRAGONSTEEL_INGOT.get());
                        output.accept(PBMItems.DRAGONSTEEL_PLATE.get());
                        output.accept(PBMItems.DRAGONSTEEL_NUGGET.get());
                        output.accept(PBMItems.ETHEREAL_INGOT.get());
                        output.accept(PBMItems.ETHEREAL_PLATE.get());
                        output.accept(PBMItems.ETHEREAL_NUGGET.get());
                        output.accept(PBMItems.EVERFROST_INGOT.get());
                        output.accept(PBMItems.EVERFROST_PLATE.get());
                        output.accept(PBMItems.EVERFROST_NUGGET.get());
                        output.accept(PBMItems.INFUSED_GOLDEN_INGOT.get());
                        output.accept(PBMItems.INFUSED_GOLDEN_PLATE.get());
                        output.accept(PBMItems.INFUSED_GOLDEN_NUGGET.get());
                        output.accept(PBMItems.DIAMOND_INGOT.get());
                        output.accept(PBMItems.DIAMOND_PLATE.get());
                        output.accept(PBMItems.DIAMOND_INGOT_NUGGET.get());
                        output.accept(PBMItems.STEEL_INGOT.get());
                        output.accept(PBMItems.STEEL_PLATE.get());
                        output.accept(PBMItems.STEEL_NUGGET.get());
                        output.accept(PBMItems.IRON_PLATE.get());
                        output.accept(PBMItems.NETHERITE_PLATE.get());
                        output.accept(PBMItems.NETHERITE_NUGGET.get());
                        output.accept(PBMItems.DIAMOND_SMITHHAMMER.get());
                        output.accept(PBMItems.GOLDEN_SMITHHAMMER.get());
                        output.accept(PBMItems.IRON_SMITHHAMMER.get());
                        output.accept(PBMItems.NETHERITE_SMITHHAMMER.get());
                        output.accept(PBMItems.DRAGONSTEEL_BLOCK_ITEM.get());
                        output.accept(PBMItems.ETHEREAL_BLOCK_ITEM.get());
                        output.accept(PBMItems.EVERFROST_BLOCK_ITEM.get());
                        output.accept(PBMItems.INFUSED_GOLD_BLOCK_ITEM.get());
                        output.accept(PBMItems.DIAMOND_INGOT_BLOCK_ITEM.get());
                        output.accept(PBMItems.MAGICAL_ICE_DEEPSLATE_ORE_ITEM.get());
                        output.accept(PBMItems.STEEL_BLOCK_ITEM.get());
                        output.accept(PBMItems.MAGICAL_INFUSER_BLOCK_ITEM.get());
                        output.accept(PBMItems.ALCHEMY_MIXER.get());
                        output.accept(PBMItems.PLANT_INCUBATOR.get());
                        output.accept(PBMItems.UPGRADED_PLANT_INCUBATOR.get());
                        output.accept(PBMItems.MAGICAL_ICE_SHARD.get());
                        output.accept(PBMItems.MAGIC_DUST.get());
                        output.accept(PBMItems.GEM_DUST.get());
                        output.accept(PBMItems.AMETHYST_DUST.get());
                        output.accept(PBMItems.QUARTZ_DUST.get());
                        output.accept(PBMItems.DIAMOND_DUST.get());
                        output.accept(PBMItems.RUBY.get());
                        output.accept(PBMItems.RUBY_DUST.get());
                        output.accept(PBMItems.CLOTH.get());
                        output.accept(PBMItems.DIAMOND_CLOTH.get());
                        output.accept(PBMItems.GOLDEN_CLOTH.get());
                        output.accept(PBMItems.ICE_CLOTH.get());
                        output.accept(PBMItems.NETHERITE_CLOTH.get());
                        output.accept(PBMItems.ETHEREAL_CLOTH.get());
                        output.accept(PBMItems.DRAGONSTEEL_CLOTH.get());
                        output.accept(PBMItems.BOWL_AND_MORTAR.get());
                        output.accept(PBMItems.HANDLE.get());
                        output.accept(PBMItems.SHAFT.get());
                        output.accept(PBMItems.REINFORCED_HANDLE.get());
                        output.accept(PBMItems.REINFORCED_SHAFT.get());
                        output.accept(PBMItems.RUBY_BLOCK_ITEM.get());
                        output.accept(PBMItems.RUBY_ORE_ITEM.get());
                        output.accept(PBMItems.RUBY_DEEPSLATE_ORE_ITEM.get());
                        output.accept(PBMItems.CHAROVAR.get());
                        output.accept(PBMItems.UPGRADED_CHAROVAR.get());
                        output.accept(PBMItems.VALVE.get());
                        output.accept(PBMItems.JAR.get());
                        output.accept(PBMItems.COBALT_FURNACE.get());
                        output.accept(PBMItems.COBALT_BLOCK_ITEM.get());
                        output.accept(PBMItems.COBALT_ORE_ITEM.get());
                        output.accept(PBMItems.DEEPSLATE_COBALT_ORE_ITEM.get());
                        output.accept(PBMItems.RAW_COBALT_ORE.get());
                        output.accept(PBMItems.COBALT_NUGGET.get());
                        output.accept(PBMItems.COBALT_INGOT.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> POTIONERY_TAB = CREATIVE_MODE_TABS.register("potionery_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.project_babylon_materials.potionery_tab"))
                    .icon(() -> PBMItems.DECOCTION_1.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(PBMItems.ALCHEMISTS_MONOCLE.get());
                        output.accept(PBMItems.ALCHEMY_BOOK.get());
                        output.accept(PBMItems.ALCHEMY_DUST.get());
                        output.accept(PBMItems.PHILOSOPHER_STONE.get());
                        output.accept(PBMItems.DECOCTION_1.get());
                        output.accept(PBMItems.DECOCTION_2.get());
                        output.accept(PBMItems.DECOCTION_3.get());
                        output.accept(PBMItems.DECOCTION_4.get());
                        output.accept(PBMItems.DECOCTION_5.get());
                        output.accept(PBMItems.DECOCTION_9.get());
                        output.accept(PBMItems.DECOCTION_15.get());
                        output.accept(PBMItems.DECOCTION_21.get());
                        output.accept(PBMItems.DECOCTION_22.get());
                        output.accept(PBMItems.DECOCTION_23.get());
                        output.accept(PBMItems.DECOCTION_24.get());
                        output.accept(PBMItems.DECOCTION_25.get());
                        output.accept(PBMItems.DECOCTION_26.get());

                        output.accept(PBMItems.DECOCTION_6.get());
                        output.accept(PBMItems.DECOCTION_7.get());
                        output.accept(PBMItems.DECOCTION_8.get());
                        output.accept(PBMItems.DECOCTION_10.get());
                        output.accept(PBMItems.DECOCTION_11.get());
                        output.accept(PBMItems.DECOCTION_12.get());
                        output.accept(PBMItems.DECOCTION_13.get());
                        output.accept(PBMItems.DECOCTION_14.get());
                        output.accept(PBMItems.DECOCTION_16.get());
                        output.accept(PBMItems.DECOCTION_17.get());
                        output.accept(PBMItems.DECOCTION_18.get());
                        output.accept(PBMItems.DECOCTION_19.get());
                        output.accept(PBMItems.DECOCTION_20.get());

                        output.accept(PBMItems.ELIXIR_1.get());
                        output.accept(PBMItems.ELIXIR_2.get());
                        output.accept(PBMItems.ELIXIR_3.get());
                        output.accept(PBMItems.ELIXIR_4.get());
                        output.accept(PBMItems.ELIXIR_5.get());
                        output.accept(PBMItems.ELIXIR_6.get());
                        output.accept(PBMItems.ELIXIR_7.get());
                        output.accept(PBMItems.ELIXIR_8.get());
                        output.accept(PBMItems.ELIXIR_9.get());
                        output.accept(PBMItems.ELIXIR_10.get());
                        output.accept(PBMItems.ELIXIR_11.get());
                        output.accept(PBMItems.ELIXIR_12.get());
                        output.accept(PBMItems.ELIXIR_13.get());
                        output.accept(PBMItems.ELIXIR_14.get());
                        output.accept(PBMItems.ELIXIR_15.get());
                        output.accept(PBMItems.ELIXIR_16.get());
                        output.accept(PBMItems.ELIXIR_17.get());
                        output.accept(PBMItems.ELIXIR_18.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> FLOWERS_TAB = CREATIVE_MODE_TABS.register("flowers_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.project_babylon_materials.flowers_tab"))
                    .icon(() -> PBMItems.CRIMSON_ORCHID.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(PBMItems.CRIMSON_ORCHID.get());
                        output.accept(PBMItems.COPPER_STARFLOWER.get());
                        output.accept(PBMItems.DUSK_CORNFLOWER.get());
                        output.accept(PBMItems.SUNBLOOM.get());
                        output.accept(PBMItems.PINK_HEATHER.get());
                        output.accept(PBMItems.CREAM_PRIMROSE.get());
                        output.accept(PBMItems.FROSTBLOOM.get());
                        output.accept(PBMItems.AZURE_PRIMROSE.get());
                        output.accept(PBMItems.SCARLET_POPPY.get());
                        output.accept(PBMItems.CORAL_ROSE.get());
                        output.accept(PBMItems.SNOWBELL.get());
                        output.accept(PBMItems.MOON_VIOLET.get());
                        output.accept(PBMItems.AMBER_CHAMOMILE.get());
                        output.accept(PBMItems.MINT_LAMIUM.get());
                        output.accept(PBMItems.DAWN_LILYPAD.get());
                        output.accept(PBMItems.AMETHYST_THISTLE.get());
                        output.accept(PBMItems.FIRE_LILY.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> HERBS_TAB = CREATIVE_MODE_TABS.register("herbs_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.project_babylon_materials.herbs_tab"))
                    .icon(() -> PBMItems.STAR_GRASS.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(PBMItems.LEAF_01.get());
                        output.accept(PBMItems.STAR_GRASS.get());
                        output.accept(PBMItems.LEAF_03.get());
                        output.accept(PBMItems.GOLDLEAF.get());
                        output.accept(PBMItems.MEADOWCURL.get());
                        output.accept(PBMItems.SICKLELEAF.get());
                        output.accept(PBMItems.COMB_FERN.get());
                        output.accept(PBMItems.RAYLEAF.get());
                    })
                    .build());

    private PBMCreativeTabs() {
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
