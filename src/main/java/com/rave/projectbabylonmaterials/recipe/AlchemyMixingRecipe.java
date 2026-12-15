package com.rave.projectbabylonmaterials.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public record AlchemyMixingRecipe(ResourceLocation id, Ingredient first, Ingredient second, Ingredient reagent,
                                  ItemStack result, int ticks) implements Recipe<Container> {
    @Override
    public boolean matches(Container inputs, Level level) {
        ItemStack a = inputs.getItem(0);
        ItemStack b = inputs.getItem(1);
        return reagent.test(inputs.getItem(2)) && (first.test(a) && second.test(b) || first.test(b) && second.test(a));
    }

    @Override
    public ItemStack assemble(Container inputs, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, first, second, reagent);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return PBMRecipes.ALCHEMY_MIXING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return PBMRecipes.ALCHEMY_MIXING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<AlchemyMixingRecipe> {
        @Override
        public AlchemyMixingRecipe fromJson(ResourceLocation id, JsonObject json) {
            int ticks = GsonHelper.getAsInt(json, "mixing_time", 100);
            if (ticks < 1 || ticks > Short.MAX_VALUE) {
                throw new JsonSyntaxException("mixing_time must be between 1 and " + Short.MAX_VALUE);
            }
            return new AlchemyMixingRecipe(id, Ingredient.fromJson(json.get("first")), Ingredient.fromJson(json.get("second")),
                    Ingredient.fromJson(json.get("reagent")), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")), ticks);
        }

        @Override
        public AlchemyMixingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new AlchemyMixingRecipe(id, Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer),
                    Ingredient.fromNetwork(buffer), buffer.readItem(), buffer.readVarInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, AlchemyMixingRecipe recipe) {
            recipe.first.toNetwork(buffer);
            recipe.second.toNetwork(buffer);
            recipe.reagent.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.ticks);
        }
    }
}
