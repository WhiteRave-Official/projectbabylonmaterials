package com.rave.projectbabylonmaterials.recipe;

import com.google.gson.JsonArray;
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
import net.minecraftforge.common.util.RecipeMatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class CharovarRecipe implements Recipe<Container> {
    public static final int MAX_INGREDIENTS = 8;
    private static final int MAX_STIRS = 64;
    private static final int DEFAULT_INGREDIENT_COLOR = 0xA97E51;

    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final List<Predicate<ItemStack>> partialTests;
    private final int[] ingredientColors;
    private final int stirs;
    private final boolean upgradedOnly;
    private final ItemStack result;

    private CharovarRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, int[] ingredientColors,
                           int stirs, ItemStack result, boolean upgradedOnly) {
        this.id = id;
        this.ingredients = ingredients;
        this.partialTests = ingredients.stream()
                .<Predicate<ItemStack>>map(ingredient -> stack -> stack.isEmpty() || ingredient.test(stack))
                .toList();
        this.ingredientColors = ingredientColors;
        this.stirs = stirs;
        this.result = result;
        this.upgradedOnly = upgradedOnly;
    }

    public int getLiquidColorWith(List<ItemStack> contents, ItemStack candidate) {
        if (contents.size() >= ingredients.size() || ingredients.stream().noneMatch(ingredient -> ingredient.test(candidate))) {
            return -1;
        }
        List<ItemStack> inputs = new ArrayList<>(ingredients.size());
        inputs.addAll(contents);
        inputs.add(candidate);
        while (inputs.size() < ingredients.size()) {
            inputs.add(ItemStack.EMPTY);
        }
        int[] matches = RecipeMatcher.findMatches(inputs, partialTests);
        if (matches == null) {
            return -1;
        }
        int count = contents.size() + 1;
        int red = 0;
        int green = 0;
        int blue = 0;
        for (int i = 0; i < count; i++) {
            int color = ingredientColors[matches[i]];
            red += (color >> 16) & 0xFF;
            green += (color >> 8) & 0xFF;
            blue += color & 0xFF;
        }
        return ((red / count) << 16) | ((green / count) << 8) | (blue / count);
    }

    @Override
    public boolean matches(Container container, Level level) {
        List<ItemStack> inputs = new ArrayList<>(ingredients.size());
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }
        return RecipeMatcher.findMatches(inputs, ingredients) != null;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return PBMRecipes.CHAROVAR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return PBMRecipes.CHAROVAR_TYPE.get();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public boolean isAvailable(boolean upgraded) {
        return !upgradedOnly || upgraded;
    }

    public int getStirs() {
        return stirs;
    }

    int getIngredientColor(int slot) {
        return ingredientColors[slot];
    }

    public static final class Serializer implements RecipeSerializer<CharovarRecipe> {
        @Override
        public CharovarRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray input = GsonHelper.getAsJsonArray(json, "ingredients");
            if (input.isEmpty() || input.size() > MAX_INGREDIENTS) {
                throw new JsonSyntaxException("Expected 1 to " + MAX_INGREDIENTS + " charovar ingredients");
            }
            NonNullList<Ingredient> ingredients = NonNullList.create();
            int[] colors = new int[input.size()];
            for (int i = 0; i < input.size(); i++) {
                var element = input.get(i);
                ingredients.add(Ingredient.fromJson(element, false));
                colors[i] = DEFAULT_INGREDIENT_COLOR;
                if (element.isJsonObject() && element.getAsJsonObject().has("liquid_color")) {
                    String color = GsonHelper.getAsString(element.getAsJsonObject(), "liquid_color");
                    if (!color.matches("#[0-9a-fA-F]{6}")) {
                        throw new JsonSyntaxException("Expected charovar liquid_color in #RRGGBB format");
                    }
                    colors[i] = Integer.parseInt(color.substring(1), 16);
                }
            }
            int stirs = GsonHelper.getAsInt(json, "stirs");
            if (stirs < 1 || stirs > MAX_STIRS) {
                throw new JsonSyntaxException("Expected 1 to " + MAX_STIRS + " charovar stirs");
            }
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            if (result.isEmpty()) {
                throw new JsonSyntaxException("Expected a non-empty charovar result");
            }
            return new CharovarRecipe(id, ingredients, colors, stirs, result, GsonHelper.getAsBoolean(json, "upgraded_only", false));
        }

        @Override
        public CharovarRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 1 || count > MAX_INGREDIENTS) {
                throw new IllegalArgumentException("Invalid charovar ingredient count: " + count);
            }
            NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);
            int[] colors = new int[count];
            for (int i = 0; i < count; i++) {
                ingredients.set(i, Ingredient.fromNetwork(buffer));
                colors[i] = buffer.readUnsignedMedium();
            }
            return new CharovarRecipe(id, ingredients, colors, buffer.readVarInt(), buffer.readItem(), buffer.readBoolean());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CharovarRecipe recipe) {
            buffer.writeVarInt(recipe.ingredients.size());
            for (int i = 0; i < recipe.ingredients.size(); i++) {
                recipe.ingredients.get(i).toNetwork(buffer);
                buffer.writeMedium(recipe.ingredientColors[i]);
            }
            buffer.writeVarInt(recipe.stirs);
            buffer.writeItem(recipe.result);
            buffer.writeBoolean(recipe.upgradedOnly);
        }
    }
}
