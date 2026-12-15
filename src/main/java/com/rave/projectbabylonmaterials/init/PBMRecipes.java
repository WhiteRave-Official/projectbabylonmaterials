package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.recipe.AlchemyMixingRecipe;
import com.rave.projectbabylonmaterials.recipe.AlchemyTransmutationRecipe;
import com.rave.projectbabylonmaterials.recipe.CharovarRecipe;
import com.rave.projectbabylonmaterials.recipe.CobaltSmeltingRecipe;
import com.rave.projectbabylonmaterials.recipe.HammerPlatingRecipe;
import com.rave.projectbabylonmaterials.recipe.MagicalInfuserRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class PBMRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ProjectBabylonMaterials.MODID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<RecipeSerializer<MagicalInfuserRecipe>> MAGICAL_INFUSING_SERIALIZER =
            SERIALIZERS.register("magical_infusing", () -> MagicalInfuserRecipe.Serializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<HammerPlatingRecipe>> HAMMER_PLATING_SERIALIZER =
            SERIALIZERS.register("hammer_plating", () -> new SimpleCraftingRecipeSerializer<>(HammerPlatingRecipe::new));

    public static final RegistryObject<RecipeType<MagicalInfuserRecipe>> MAGICAL_INFUSING_TYPE =
            RECIPE_TYPES.register("magical_infusing", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ProjectBabylonMaterials.MODID + ":magical_infusing";
                }
            });

    public static final RegistryObject<RecipeSerializer<CobaltSmeltingRecipe>> COBALT_SMELTING_SERIALIZER =
            SERIALIZERS.register("cobalt_smelting", CobaltSmeltingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CobaltSmeltingRecipe>> COBALT_SMELTING_TYPE =
            RECIPE_TYPES.register("cobalt_smelting", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ProjectBabylonMaterials.MODID + ":cobalt_smelting";
                }
            });

    public static final RegistryObject<RecipeSerializer<CharovarRecipe>> CHAROVAR_SERIALIZER =
            SERIALIZERS.register("charovar", CharovarRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CharovarRecipe>> CHAROVAR_TYPE =
            RECIPE_TYPES.register("charovar", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ProjectBabylonMaterials.MODID + ":charovar";
                }
            });

    public static final RegistryObject<RecipeSerializer<AlchemyMixingRecipe>> ALCHEMY_MIXING_SERIALIZER =
            SERIALIZERS.register("alchemy_mixing", AlchemyMixingRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<AlchemyMixingRecipe>> ALCHEMY_MIXING_TYPE =
            RECIPE_TYPES.register("alchemy_mixing", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ProjectBabylonMaterials.MODID + ":alchemy_mixing";
                }
            });

    public static final RegistryObject<RecipeSerializer<AlchemyTransmutationRecipe>> ALCHEMY_TRANSMUTATION_SERIALIZER =
            SERIALIZERS.register("alchemy_transmutation", AlchemyTransmutationRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<AlchemyTransmutationRecipe>> ALCHEMY_TRANSMUTATION_TYPE =
            RECIPE_TYPES.register("alchemy_transmutation", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ProjectBabylonMaterials.MODID + ":alchemy_transmutation";
                }
            });

    private PBMRecipes() {
    }

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
    }
}
