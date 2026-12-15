package com.rave.projectbabylonmaterials.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation.Mode;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.item.custom.PhilosopherStoneItem;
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

public record AlchemyTransmutationRecipe(ResourceLocation id, Mode mode, Ingredient input, int inputCount,
                                         int dustCost, int chargeCost, ItemStack result) implements Recipe<Container> {
    @Override
    public boolean matches(Container inputs, Level level) {
        ItemStack stack = inputs.getItem(0);
        return stack.getCount() >= inputCount && input.test(stack);
    }

    @Override
    public ItemStack assemble(Container inputs, RegistryAccess access) {
        return mode == Mode.DUPLICATE ? new ItemStack(inputs.getItem(0).getItem(), 2) : getResultItem(access);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return PBMRecipes.ALCHEMY_TRANSMUTATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return PBMRecipes.ALCHEMY_TRANSMUTATION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<AlchemyTransmutationRecipe> {
        @Override
        public AlchemyTransmutationRecipe fromJson(ResourceLocation id, JsonObject json) {
            Mode mode = switch (GsonHelper.getAsString(json, "operation", "convert")) {
                case "convert" -> Mode.CONVERT;
                case "duplicate" -> Mode.DUPLICATE;
                default -> throw new JsonSyntaxException("operation must be convert or duplicate");
            };
            int count = GsonHelper.getAsInt(json, "input_count", 1);
            int cost = GsonHelper.getAsInt(json, "dust_cost", mode == Mode.DUPLICATE ? 4 : 1);
            int chargeCost = GsonHelper.getAsInt(json, "charge_cost", 1);
            if (count < 1 || count > 64 || cost < 1 || cost > 4) {
                throw new JsonSyntaxException("input_count must be between 1 and 64; dust_cost must be between 1 and 4");
            }
            if (chargeCost < 1 || chargeCost > PhilosopherStoneItem.MAX_CHARGES) {
                throw new JsonSyntaxException("charge_cost must be between 1 and " + PhilosopherStoneItem.MAX_CHARGES);
            }
            if (mode == Mode.DUPLICATE && (count != 1 || json.has("result"))) {
                throw new JsonSyntaxException("Duplication only accepts one item and produces two copies");
            }
            ItemStack result = mode == Mode.DUPLICATE ? ItemStack.EMPTY
                    : ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            if (mode == Mode.CONVERT && (result.isEmpty() || result.getCount() > result.getMaxStackSize())) {
                throw new JsonSyntaxException("Invalid transmutation result stack");
            }
            return new AlchemyTransmutationRecipe(id, mode, Ingredient.fromJson(json.get("input"), false), count, cost,
                    chargeCost, result);
        }

        @Override
        public AlchemyTransmutationRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new AlchemyTransmutationRecipe(id, buffer.readEnum(Mode.class), Ingredient.fromNetwork(buffer),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, AlchemyTransmutationRecipe recipe) {
            buffer.writeEnum(recipe.mode);
            recipe.input.toNetwork(buffer);
            buffer.writeVarInt(recipe.inputCount);
            buffer.writeVarInt(recipe.dustCost);
            buffer.writeVarInt(recipe.chargeCost);
            buffer.writeItem(recipe.result);
        }
    }
}
