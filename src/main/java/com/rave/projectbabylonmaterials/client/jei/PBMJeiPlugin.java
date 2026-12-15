package com.rave.projectbabylonmaterials.client.jei;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.client.gui.screen.CobaltFurnaceScreen;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.recipe.MagicalInfuserRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.List;

@JeiPlugin
public class PBMJeiPlugin implements IModPlugin {
    public static final ResourceLocation PLUGIN_UID =
            new ResourceLocation(ProjectBabylonMaterials.MODID, "jei_plugin");
    public static final RecipeType<MagicalInfuserRecipe> MAGICAL_INFUSER_RECIPE_TYPE =
            RecipeType.create(ProjectBabylonMaterials.MODID, "magical_infusing", MagicalInfuserRecipe.class);
    public static final RecipeType<HammerPlatingJeiRecipe> HAMMER_PLATING_RECIPE_TYPE =
            RecipeType.create(ProjectBabylonMaterials.MODID, "hammer_plating", HammerPlatingJeiRecipe.class);

    public static final RecipeType<CobaltFurnaceJeiRecipe> COBALT_FURNACE_RECIPE_TYPE =
            RecipeType.create(ProjectBabylonMaterials.MODID, "cobalt_furnace", CobaltFurnaceJeiRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new MagicalInfuserRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new HammerPlatingRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new CobaltFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MAGICAL_INFUSER_RECIPE_TYPE, getMagicalInfuserRecipes());
        registration.addRecipes(HAMMER_PLATING_RECIPE_TYPE, HammerPlatingRecipeCategory.createRecipes());
        var level = Minecraft.getInstance().level;
        if (level != null) registration.addRecipes(COBALT_FURNACE_RECIPE_TYPE, CobaltFurnaceJeiRecipe.recipes(level));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(PBMBlocks.MAGICAL_INFUSER_BLOCK.get()), MAGICAL_INFUSER_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMBlocks.COBALT_FURNACE.get()), COBALT_FURNACE_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMItems.IRON_SMITHHAMMER.get()), HAMMER_PLATING_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMItems.GOLDEN_SMITHHAMMER.get()), HAMMER_PLATING_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMItems.DIAMOND_SMITHHAMMER.get()), HAMMER_PLATING_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMItems.NETHERITE_SMITHHAMMER.get()), HAMMER_PLATING_RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(PBMItems.BOWL_AND_MORTAR.get()), RecipeTypes.CRAFTING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        for (int lane = 0; lane < 2; lane++) {
            registration.addRecipeClickArea(CobaltFurnaceScreen.class,
                    CobaltFurnaceScreen.PROGRESS_X + lane * CobaltFurnaceScreen.LANE_SPACING,
                    CobaltFurnaceScreen.PROGRESS_Y, CobaltFurnaceScreen.PROGRESS_WIDTH, CobaltFurnaceScreen.PROGRESS_HEIGHT,
                    COBALT_FURNACE_RECIPE_TYPE);
        }
    }

    private static List<MagicalInfuserRecipe> getMagicalInfuserRecipes() {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return Collections.emptyList();
        }

        return level.getRecipeManager().getAllRecipesFor(PBMRecipes.MAGICAL_INFUSING_TYPE.get());
    }
}
