package com.rave.projectbabylonmaterials.recipe;

import com.google.gson.JsonObject;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class CobaltSmeltingRecipe extends AbstractCookingRecipe {
    public CobaltSmeltingRecipe(ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient,
                               ItemStack result, float experience, int cookingTime) {
        super(PBMRecipes.COBALT_SMELTING_TYPE.get(), id, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return PBMRecipes.COBALT_SMELTING_SERIALIZER.get();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(PBMBlocks.COBALT_FURNACE.get());
    }

    public static final class Serializer implements RecipeSerializer<CobaltSmeltingRecipe> {
        @Override
        public CobaltSmeltingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return wrap(RecipeSerializer.BLASTING_RECIPE.fromJson(id, json));
        }

        @Override
        public CobaltSmeltingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return wrap(RecipeSerializer.BLASTING_RECIPE.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CobaltSmeltingRecipe recipe) {
            RecipeSerializer.BLASTING_RECIPE.toNetwork(buffer, new BlastingRecipe(recipe.getId(), recipe.getGroup(), recipe.category(),
                    recipe.ingredient, recipe.result, recipe.getExperience(), recipe.getCookingTime()));
        }

        private static CobaltSmeltingRecipe wrap(BlastingRecipe recipe) {
            return new CobaltSmeltingRecipe(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getIngredients().get(0),
                    recipe.getResultItem(RegistryAccess.EMPTY), recipe.getExperience(), recipe.getCookingTime());
        }
    }
}
