package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.menu.AlchemyMixingMenu;
import com.rave.projectbabylonmaterials.menu.CobaltFurnaceMenu;
import com.rave.projectbabylonmaterials.menu.MagicalInfuserMenu;
import com.rave.projectbabylonmaterials.menu.PlantIncubatorMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<MenuType<MagicalInfuserMenu>> MAGICAL_INFUSER_MENU =
            MENUS.register("magical_infuser", () -> IForgeMenuType.create(MagicalInfuserMenu::new));

    public static final RegistryObject<MenuType<CobaltFurnaceMenu>> COBALT_FURNACE =
            MENUS.register("cobalt_furnace", () -> IForgeMenuType.create((id, inventory, buffer) -> new CobaltFurnaceMenu(id, inventory)));

    public static final RegistryObject<MenuType<AlchemyMixingMenu>> ALCHEMY_MIXING =
            MENUS.register("alchemy_mixing", () -> IForgeMenuType.create(AlchemyMixingMenu::new));

    public static final RegistryObject<MenuType<PlantIncubatorMenu>> PLANT_INCUBATOR =
            MENUS.register("plant_incubator", () -> IForgeMenuType.create((id, inventory, buffer) -> new PlantIncubatorMenu(id, inventory)));

    private PBMMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
