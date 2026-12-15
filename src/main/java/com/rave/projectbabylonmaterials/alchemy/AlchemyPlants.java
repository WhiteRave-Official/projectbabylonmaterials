package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.init.PBMItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AlchemyPlants {
    public static final List<Item> FLOWERS = items(PBMItems.CRIMSON_ORCHID, PBMItems.COPPER_STARFLOWER,
            PBMItems.DUSK_CORNFLOWER, PBMItems.SUNBLOOM, PBMItems.PINK_HEATHER, PBMItems.CREAM_PRIMROSE,
            PBMItems.FROSTBLOOM, PBMItems.AZURE_PRIMROSE, PBMItems.SCARLET_POPPY, PBMItems.CORAL_ROSE,
            PBMItems.SNOWBELL, PBMItems.MOON_VIOLET, PBMItems.AMBER_CHAMOMILE, PBMItems.MINT_LAMIUM,
            PBMItems.DAWN_LILYPAD, PBMItems.AMETHYST_THISTLE, PBMItems.FIRE_LILY);
    public static final List<Item> HERBS = items(PBMItems.LEAF_01, PBMItems.STAR_GRASS, PBMItems.LEAF_03,
            PBMItems.GOLDLEAF, PBMItems.MEADOWCURL, PBMItems.SICKLELEAF, PBMItems.COMB_FERN, PBMItems.RAYLEAF);
    private static final Set<Item> PLANTS = Stream.concat(FLOWERS.stream(), HERBS.stream()).collect(Collectors.toUnmodifiableSet());

    private AlchemyPlants() {
    }

    public static boolean contains(Item item) {
        return PLANTS.contains(item);
    }

    @SafeVarargs
    private static List<Item> items(RegistryObject<Item>... entries) {
        return Stream.of(entries).map(RegistryObject::get).toList();
    }
}
